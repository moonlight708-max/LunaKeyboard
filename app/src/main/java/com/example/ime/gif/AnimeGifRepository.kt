package com.example.ime.gif

import android.content.Context
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

@Immutable
data class AnimeGifItem(
    val url: String,
    val title: String,
    val tag: String,
)

@Immutable
data class AnimeGifCategory(
    val id: String,
    val label: String,
    val icon: String,
    val tags: List<String>,
)

@Immutable
data class AnimeGifFetchResult(
    val items: List<AnimeGifItem>,
    val errorMessage: String? = null,
)

object AnimeGifCatalog {
    val categories: List<AnimeGifCategory> = listOf(
        AnimeGifCategory(
            id = "trending",
            label = "Trending",
            icon = "🔥",
            tags = listOf("happy", "dance", "wink", "smug", "laugh"),
        ),
        AnimeGifCategory(
            id = "love",
            label = "Love",
            icon = "❤️",
            tags = listOf("hug", "kiss", "cuddle", "blush"),
        ),
        AnimeGifCategory(
            id = "happy",
            label = "Happy",
            icon = "✨",
            tags = listOf("happy", "smile", "laugh", "highfive", "dance"),
        ),
        AnimeGifCategory(
            id = "cute",
            label = "Cute",
            icon = "🌸",
            tags = listOf("pat", "poke", "wave", "wink", "blush"),
        ),
        AnimeGifCategory(
            id = "mood",
            label = "Mood",
            icon = "🌙",
            tags = listOf("sleep", "cry", "angry", "baka", "shrug", "think"),
        ),
    )

    fun tagDisplayName(tag: String): String = tag.replaceFirstChar { it.uppercase() }
}

@Immutable
data class DownloadedGifMedia(
    val file: File,
    val mimeType: String,
)

enum class DetectedImageFormat(val mimeType: String, val extension: String) {
    GIF("image/gif", "gif"),
    WEBP("image/webp", "webp"),
    PNG("image/png", "png"),
    JPEG("image/jpeg", "jpg"),
}

object GifMediaMimeSupport {
    fun detectImageFormat(headerBytes: ByteArray, length: Int = headerBytes.size): DetectedImageFormat? {
        if (length < 4) return null
        // GIF87a or GIF89a
        if (length >= 6 &&
            headerBytes[0] == 'G'.code.toByte() &&
            headerBytes[1] == 'I'.code.toByte() &&
            headerBytes[2] == 'F'.code.toByte() &&
            headerBytes[3] == '8'.code.toByte() &&
            (headerBytes[4] == '7'.code.toByte() || headerBytes[4] == '9'.code.toByte()) &&
            headerBytes[5] == 'a'.code.toByte()
        ) {
            return DetectedImageFormat.GIF
        }
        // RIFF....WEBP
        if (length >= 12 &&
            headerBytes[0] == 'R'.code.toByte() &&
            headerBytes[1] == 'I'.code.toByte() &&
            headerBytes[2] == 'F'.code.toByte() &&
            headerBytes[3] == 'F'.code.toByte() &&
            headerBytes[8] == 'W'.code.toByte() &&
            headerBytes[9] == 'E'.code.toByte() &&
            headerBytes[10] == 'B'.code.toByte() &&
            headerBytes[11] == 'P'.code.toByte()
        ) {
            return DetectedImageFormat.WEBP
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (length >= 8 &&
            headerBytes[0] == 0x89.toByte() &&
            headerBytes[1] == 0x50.toByte() &&
            headerBytes[2] == 0x4E.toByte() &&
            headerBytes[3] == 0x47.toByte() &&
            headerBytes[4] == 0x0D.toByte() &&
            headerBytes[5] == 0x0A.toByte() &&
            headerBytes[6] == 0x1A.toByte() &&
            headerBytes[7] == 0x0A.toByte()
        ) {
            return DetectedImageFormat.PNG
        }
        // JPEG: FF D8 FF
        if (headerBytes[0] == 0xFF.toByte() &&
            headerBytes[1] == 0xD8.toByte() &&
            headerBytes[2] == 0xFF.toByte()
        ) {
            return DetectedImageFormat.JPEG
        }
        return null
    }

    fun detectFileImageFormat(file: File): DetectedImageFormat? {
        if (!file.exists() || file.length() < 64L) return null
        return runCatching {
            val header = ByteArray(16)
            val read = file.inputStream().use { it.read(header) }
            detectImageFormat(header, read)
        }.getOrNull()
    }

    fun normalizeMime(mime: String?): String? {
        val cleaned = mime
            ?.trim()
            ?.substringBefore(';')
            ?.trim()
            ?.lowercase(java.util.Locale.US)
            ?.takeIf { it.contains('/') }
        return cleaned
    }

    fun resolveCommitMimeType(
        acceptedMimes: Array<out String>?,
        mediaMimeType: String,
    ): String? {
        val normalizedMedia = normalizeMime(mediaMimeType) ?: return null
        val normalizedAccepted = acceptedMimes.orEmpty().mapNotNull(::normalizeMime)
        if (normalizedAccepted.isEmpty()) {
            // Some custom/RN editors omit contentMimeTypes in EditorInfo while still implementing commitContent
            return normalizedMedia
        }
        val mediaType = normalizedMedia.substringBefore('/')
        val matchesDirect = normalizedAccepted.any { accepted ->
            accepted == "*/*" ||
                accepted == normalizedMedia ||
                accepted == "$mediaType/*"
        }
        return if (matchesDirect) normalizedMedia else null
    }
}

object AnimeGifRepository {
    private val memoryCache = ConcurrentHashMap<String, List<AnimeGifItem>>()
    private val downloadSemaphore = Semaphore(4)
    private val downloadCounter = AtomicInteger(0)
    private const val APP_USER_AGENT = "LunaKeyboard/2.0 (Android)"

    suspend fun fetchCategoryGifs(
        category: AnimeGifCategory,
        selectedTag: String? = null,
        forceRefresh: Boolean = false,
        append: Boolean = false,
    ): AnimeGifFetchResult = withContext(Dispatchers.IO) {
        val targetTags = if (selectedTag != null) listOf(selectedTag) else category.tags
        val cacheKey = "${category.id}:${selectedTag ?: "all"}"
        val existing = memoryCache[cacheKey].orEmpty()

        if (!forceRefresh && !append && existing.isNotEmpty()) {
            return@withContext AnimeGifFetchResult(items = existing, errorMessage = null)
        }

        val perTagNekosAmount = if (targetTags.size == 1) 20 else 8
        val extraPerProvider = if (targetTags.size == 1) 4 else 2

        val collected = coroutineScope {
            targetTags.map { tag ->
                async {
                    fetchFromMultipleProviders(
                        tag = tag,
                        nekosAmount = perTagNekosAmount,
                        extraBatchCount = extraPerProvider,
                    )
                }
            }.awaitAll().flatten()
        }.filter { it.url.startsWith("https://") || it.url.startsWith("http://") }

        val merged = if (append && existing.isNotEmpty()) {
            (existing + collected).distinctBy { it.url }
        } else {
            val fresh = collected.distinctBy { it.url }
            if (targetTags.size > 1) fresh.shuffled() else fresh
        }

        if (merged.isNotEmpty()) {
            memoryCache[cacheKey] = merged
            AnimeGifFetchResult(items = merged, errorMessage = null)
        } else {
            AnimeGifFetchResult(
                items = emptyList(),
                errorMessage = "Could not load online anime GIFs. Check internet connection and tap Retry.",
            )
        }
    }

    fun getCachedGifMedia(
        context: Context,
        gifUrl: String,
    ): DownloadedGifMedia? {
        val dir = File(context.cacheDir, "shared_gifs")
        if (!dir.exists()) return null
        val hash = sha256Hex(gifUrl).take(20)
        for (format in DetectedImageFormat.entries) {
            val candidate = File(dir, "luna_anime_$hash.${format.extension}")
            if (candidate.exists()) {
                val detected = GifMediaMimeSupport.detectFileImageFormat(candidate)
                if (detected == format) {
                    runCatching { candidate.setLastModified(System.currentTimeMillis()) }
                    return DownloadedGifMedia(file = candidate, mimeType = detected.mimeType)
                } else {
                    // Clean up corrupted/mismatched cache file from older builds
                    runCatching { candidate.delete() }
                }
            }
        }
        return null
    }

    suspend fun downloadGifToShareCache(
        context: Context,
        gifUrl: String,
    ): Result<File> = downloadGifMediaToShareCache(context, gifUrl).map { it.file }

    suspend fun downloadGifMediaToShareCache(
        context: Context,
        gifUrl: String,
    ): Result<DownloadedGifMedia> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "shared_gifs").apply { mkdirs() }
            if (downloadCounter.getAndIncrement() % 20 == 0) {
                trimOldGifCache(dir)
            }

            getCachedGifMedia(context, gifUrl)?.let { return@runCatching it }

            val hash = sha256Hex(gifUrl).take(20)
            downloadSemaphore.withPermit {
                getCachedGifMedia(context, gifUrl)?.let { return@withPermit it }

                val conn = (URL(gifUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 9000
                    instanceFollowRedirects = true
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", APP_USER_AGENT)
                    setRequestProperty("Accept", "image/gif,image/webp,image/png,image/jpeg,image/*")
                }
                try {
                    if (conn.responseCode !in 200..299) {
                        error("GIF download HTTP ${conn.responseCode}")
                    }
                    val contentType = GifMediaMimeSupport.normalizeMime(conn.contentType)
                    if (contentType != null && !contentType.startsWith("image/")) {
                        error("Unexpected non-image Content-Type: $contentType")
                    }

                    val tempFile = File.createTempFile("tmp_$hash", ".part", dir)
                    conn.inputStream.use { input ->
                        tempFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    val detectedFormat = GifMediaMimeSupport.detectFileImageFormat(tempFile)
                    if (detectedFormat == null || tempFile.length() < 128L) {
                        tempFile.delete()
                        error("Invalid or corrupted image payload")
                    }
                    val targetFile = File(dir, "luna_anime_$hash.${detectedFormat.extension}")
                    if (targetFile.exists()) targetFile.delete()
                    if (!tempFile.renameTo(targetFile)) {
                        tempFile.copyTo(targetFile, overwrite = true)
                        tempFile.delete()
                    }
                    runCatching { targetFile.setLastModified(System.currentTimeMillis()) }
                    DownloadedGifMedia(file = targetFile, mimeType = detectedFormat.mimeType)
                } finally {
                    conn.disconnect()
                }
            }
        }
    }

    private suspend fun fetchFromMultipleProviders(
        tag: String,
        nekosAmount: Int,
        extraBatchCount: Int,
    ): List<AnimeGifItem> = coroutineScope {
        val nekosDeferred = async { fetchFromNekosBest(tag, nekosAmount).getOrDefault(emptyList()) }
        val waifuJobs = (0 until extraBatchCount.coerceAtMost(2)).map {
            async { fetchFromWaifuPics(tag).getOrNull() }
        }
        val otakuJobs = (0 until extraBatchCount).map {
            async { fetchFromOtakuGifs(tag).getOrNull() }
        }
        val kawaiiJobs = (0 until extraBatchCount).map {
            async { fetchFromKawaiiRed(tag).getOrNull() }
        }
        val purrbotDeferred = async { fetchFromPurrbot(tag).getOrNull() }
        val nekosLifeDeferred = async { fetchFromNekosLife(tag).getOrNull() }

        val combined = buildList {
            addAll(nekosDeferred.await())
            waifuJobs.forEach { it.await()?.let(::add) }
            otakuJobs.forEach { it.await()?.let(::add) }
            kawaiiJobs.forEach { it.await()?.let(::add) }
            purrbotDeferred.await()?.let(::add)
            nekosLifeDeferred.await()?.let(::add)
        }
        combined.distinctBy { it.url }
    }

    private fun fetchFromNekosBest(tag: String, amount: Int): Result<List<AnimeGifItem>> = runCatching {
        val url = URL("https://nekos.best/api/v2/$tag?amount=${amount.coerceIn(1, 20)}")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 6000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", APP_USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode}")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val results = JSONObject(body).optJSONArray("results") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val obj = results.optJSONObject(i) ?: continue
                    val gifUrl = obj.optString("url")
                    if (gifUrl.isNotBlank()) {
                        val animeName = obj.optString("anime_name").ifBlank {
                            AnimeGifCatalog.tagDisplayName(tag)
                        }
                        add(AnimeGifItem(url = gifUrl, title = animeName, tag = tag))
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchFromOtakuGifs(tag: String): Result<AnimeGifItem?> = runCatching {
        val mapped = when (tag) {
            "think" -> "huh"
            "highfive" -> "celebrate"
            "baka" -> "mad"
            else -> tag
        }
        val url = URL("https://api.otakugifs.xyz/gif?reaction=$mapped")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 5500
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", APP_USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val gifUrl = JSONObject(body).optString("url")
            if (gifUrl.isNotBlank()) {
                AnimeGifItem(
                    url = gifUrl,
                    title = AnimeGifCatalog.tagDisplayName(tag),
                    tag = tag,
                )
            } else null
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchFromKawaiiRed(tag: String): Result<AnimeGifItem?> = runCatching {
        val mapped = when (tag) {
            "smile", "wink" -> "cute"
            "think", "shrug" -> "confused"
            "sleep" -> "lonely"
            "angry" -> "mad"
            "wave" -> "happy"
            else -> tag
        }
        val url = URL("https://kawaii.red/api/gif/$mapped/token=anonymous/")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 5500
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", APP_USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val gifUrl = JSONObject(body).optString("response")
            if (gifUrl.endsWith(".gif", ignoreCase = true)) {
                AnimeGifItem(
                    url = gifUrl,
                    title = AnimeGifCatalog.tagDisplayName(tag),
                    tag = tag,
                )
            } else null
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchFromPurrbot(tag: String): Result<AnimeGifItem?> = runCatching {
        val mapped = when (tag) {
            "hug", "kiss", "cuddle", "blush", "dance", "pat", "poke", "smile", "cry" -> tag
            else -> return@runCatching null
        }
        val url = URL("https://api.purrbot.site/v2/img/sfw/$mapped/gif")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 5500
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", APP_USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val gifUrl = JSONObject(body).optString("link")
            if (gifUrl.isNotBlank()) {
                AnimeGifItem(
                    url = gifUrl,
                    title = AnimeGifCatalog.tagDisplayName(tag),
                    tag = tag,
                )
            } else null
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchFromNekosLife(tag: String): Result<AnimeGifItem?> = runCatching {
        val mapped = when (tag) {
            "hug", "kiss", "cuddle", "pat", "poke", "smug" -> tag
            else -> return@runCatching null
        }
        val url = URL("https://nekos.life/api/v2/img/$mapped")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 5500
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", APP_USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val gifUrl = JSONObject(body).optString("url")
            if (gifUrl.endsWith(".gif", ignoreCase = true)) {
                AnimeGifItem(
                    url = gifUrl,
                    title = AnimeGifCatalog.tagDisplayName(tag),
                    tag = tag,
                )
            } else null
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchFromWaifuPics(tag: String): Result<AnimeGifItem?> = runCatching {
        val mapped = when (tag) {
            "hug", "kiss", "cuddle", "blush", "smile", "wave",
            "highfive", "dance", "wink", "pat", "poke", "cry",
            "happy", "smug" -> tag
            else -> return@runCatching null
        }
        val url = URL("https://api.waifu.pics/sfw/$mapped")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 5500
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", APP_USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val gifUrl = JSONObject(body).optString("url")
            if (gifUrl.endsWith(".gif", ignoreCase = true)) {
                AnimeGifItem(
                    url = gifUrl,
                    title = AnimeGifCatalog.tagDisplayName(tag),
                    tag = tag,
                )
            } else null
        } finally {
            conn.disconnect()
        }
    }

    private fun trimOldGifCache(dir: File) {
        val files = dir.listFiles()?.toList().orEmpty()
        files.filter { it.name.endsWith(".part") && System.currentTimeMillis() - it.lastModified() > 30_000L }
            .forEach { runCatching { it.delete() } }
        val cached = files.filterNot { it.name.endsWith(".part") }
            .sortedByDescending { it.lastModified() }
        if (cached.size > 72) {
            cached.drop(72).forEach { runCatching { it.delete() } }
        }
    }

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
