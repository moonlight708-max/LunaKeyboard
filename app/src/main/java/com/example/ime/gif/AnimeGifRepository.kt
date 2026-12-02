package com.example.ime.gif

import android.content.Context
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

@Immutable
data class AnimeGifItem(
    val url: String,
    val title: String,
    val tag: String,
    val isLocalAsset: Boolean = url.startsWith(ASSET_URI_PREFIX),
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
    val isOfflineFallback: Boolean,
)

const val ASSET_URI_PREFIX = "asset://"

object AnimeGifCatalog {
    val categories: List<AnimeGifCategory> = listOf(
        AnimeGifCategory(
            id = "trending",
            label = "Trending",
            icon = "🔥",
            tags = listOf("happy", "dance", "wink", "smug"),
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
            tags = listOf("happy", "smile", "laugh", "highfive"),
        ),
        AnimeGifCategory(
            id = "cute",
            label = "Cute",
            icon = "🌸",
            tags = listOf("pat", "poke", "wave", "wink"),
        ),
        AnimeGifCategory(
            id = "mood",
            label = "Mood",
            icon = "🌙",
            tags = listOf("sleep", "cry", "angry", "baka", "shrug", "think"),
        ),
    )

    val offlinePack: List<AnimeGifItem> = listOf(
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/happy.gif", "Happy Cheer ✨", "happy", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/dance.gif", "Happy Dance ♪", "dance", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/wink.gif", "Cute Wink ★", "wink", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/hug.gif", "Warm Hug ♥", "hug", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/kiss.gif", "Sweet Kiss ♡", "kiss", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/cuddle.gif", "Cozy Cuddle ✦", "cuddle", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/blush.gif", "Shy Blush 🌸", "blush", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/pat.gif", "Head Pat ✿", "pat", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/sleep.gif", "Sleepy Moon 🌙", "sleep", true),
        AnimeGifItem("${ASSET_URI_PREFIX}anime_gifs/cry.gif", "Teary Sob 💧", "cry", true),
    )

    fun offlineItemsFor(category: AnimeGifCategory, selectedTag: String?): List<AnimeGifItem> {
        if (selectedTag != null) {
            val exact = offlinePack.filter { it.tag.equals(selectedTag, ignoreCase = true) }
            if (exact.isNotEmpty()) return exact
            val mapped = mapTagToOfflineAsset(selectedTag)
            return listOf(
                AnimeGifItem(
                    url = "${ASSET_URI_PREFIX}anime_gifs/$mapped.gif",
                    title = "${tagDisplayName(selectedTag)} ✨",
                    tag = selectedTag,
                    isLocalAsset = true,
                )
            )
        }
        val tagSet = category.tags.toSet()
        val matched = offlinePack.filter { it.tag in tagSet }
        return if (matched.isNotEmpty()) {
            matched + offlinePack.filterNot { it in matched }.take(4)
        } else {
            offlinePack
        }
    }

    fun mapTagToOfflineAsset(tag: String): String = when (tag.lowercase()) {
        "hug" -> "hug"
        "kiss" -> "kiss"
        "cuddle" -> "cuddle"
        "blush" -> "blush"
        "dance" -> "dance"
        "wink", "smug", "poke" -> "wink"
        "pat", "wave" -> "pat"
        "sleep", "think", "shrug" -> "sleep"
        "cry", "angry", "baka" -> "cry"
        else -> "happy"
    }

    fun tagDisplayName(tag: String): String = tag.replaceFirstChar { it.uppercase() }
}

object AnimeGifRepository {
    private val memoryCache = ConcurrentHashMap<String, List<AnimeGifItem>>()
    private const val BROWSER_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"

    suspend fun fetchCategoryGifs(
        category: AnimeGifCategory,
        selectedTag: String? = null,
        forceRefresh: Boolean = false,
    ): AnimeGifFetchResult = withContext(Dispatchers.IO) {
        val targetTags = if (selectedTag != null) listOf(selectedTag) else category.tags
        val cacheKey = "${category.id}:${selectedTag ?: "all"}"
        if (!forceRefresh) {
            memoryCache[cacheKey]?.takeIf { it.isNotEmpty() }?.let { cached ->
                return@withContext AnimeGifFetchResult(items = cached, isOfflineFallback = false)
            }
        }

        val perTagAmount = if (targetTags.size == 1) 14 else 4
        val collected = coroutineScope {
            targetTags.map { tag ->
                async {
                    fetchFromMultipleProviders(tag, perTagAmount)
                }
            }.awaitAll().flatten()
        }

        val deduped = collected.distinctBy { it.url }
        if (deduped.isNotEmpty()) {
            val ordered = if (targetTags.size > 1) deduped.shuffled() else deduped
            memoryCache[cacheKey] = ordered
            AnimeGifFetchResult(items = ordered, isOfflineFallback = false)
        } else {
            AnimeGifFetchResult(
                items = AnimeGifCatalog.offlineItemsFor(category, selectedTag),
                isOfflineFallback = true,
            )
        }
    }

    suspend fun downloadGifToShareCache(
        context: Context,
        gifUrl: String,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "shared_gifs").apply { mkdirs() }
            trimOldGifCache(dir)

            if (gifUrl.startsWith(ASSET_URI_PREFIX)) {
                val assetPath = gifUrl.removePrefix(ASSET_URI_PREFIX)
                val safeName = assetPath.substringAfterLast('/').ifBlank { "anime.gif" }
                val targetFile = File(dir, "luna_pack_$safeName")
                if (targetFile.exists() && targetFile.length() > 128L) {
                    return@runCatching targetFile
                }
                context.assets.open(assetPath).use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                return@runCatching targetFile
            }

            val hash = sha256Hex(gifUrl).take(20)
            val targetFile = File(dir, "luna_anime_$hash.gif")
            if (targetFile.exists() && targetFile.length() > 1024L) {
                return@runCatching targetFile
            }

            val conn = (URL(gifUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 8000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("User-Agent", BROWSER_USER_AGENT)
                setRequestProperty("Accept", "image/gif,image/webp,image/*,*/*")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    error("GIF download HTTP ${conn.responseCode}")
                }
                val tempFile = File.createTempFile("tmp_$hash", ".gif", dir)
                conn.inputStream.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (tempFile.length() <= 0L) {
                    tempFile.delete()
                    error("Empty GIF stream")
                }
                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
                targetFile
            } finally {
                conn.disconnect()
            }
        }
    }

    private suspend fun fetchFromMultipleProviders(tag: String, amount: Int): List<AnimeGifItem> = coroutineScope {
        val nekosDeferred = async { fetchFromNekosBest(tag, amount).getOrDefault(emptyList()) }
        val otakuDeferred = async { fetchFromOtakuGifs(tag).getOrDefault(emptyList()) }
        val waifuDeferred = async { fetchFromWaifuPics(tag).getOrDefault(emptyList()) }

        val nekos = nekosDeferred.await()
        val otaku = otakuDeferred.await()
        val waifu = waifuDeferred.await()
        (nekos + otaku + waifu).distinctBy { it.url }
    }

    private fun fetchFromNekosBest(tag: String, amount: Int): Result<List<AnimeGifItem>> = runCatching {
        val url = URL("https://api.nekos.best/api/v2/$tag?amount=${amount.coerceIn(1, 20)}")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 5500
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", BROWSER_USER_AGENT)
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

    private fun fetchFromOtakuGifs(tag: String): Result<List<AnimeGifItem>> = runCatching {
        val mapped = when (tag) {
            "think", "shrug", "baka" -> "smug"
            else -> tag
        }
        val url = URL("https://api.otakugifs.xyz/gif?reaction=$mapped")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 5500
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", BROWSER_USER_AGENT)
        }
        try {
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode}")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val gifUrl = JSONObject(body).optString("url")
            if (gifUrl.isNotBlank()) {
                listOf(
                    AnimeGifItem(
                        url = gifUrl,
                        title = AnimeGifCatalog.tagDisplayName(tag),
                        tag = tag,
                    )
                )
            } else {
                emptyList()
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchFromWaifuPics(tag: String): Result<List<AnimeGifItem>> = runCatching {
        val mapped = when (tag) {
            "laugh", "think", "shrug", "baka", "sleep", "angry" -> "smile"
            else -> tag
        }
        val url = URL("https://api.waifu.pics/many/sfw/$mapped")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 5500
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", BROWSER_USER_AGENT)
        }
        try {
            conn.outputStream.use { it.write("""{"exclude":[]}""".toByteArray()) }
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode}")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val files = JSONObject(body).optJSONArray("files") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until minOf(files.length(), 10)) {
                    val gifUrl = files.optString(i)
                    if (gifUrl.endsWith(".gif", ignoreCase = true)) {
                        add(
                            AnimeGifItem(
                                url = gifUrl,
                                title = AnimeGifCatalog.tagDisplayName(mapped),
                                tag = mapped,
                            )
                        )
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun trimOldGifCache(dir: File) {
        val files = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        if (files.size > 48) {
            files.drop(48).forEach { runCatching { it.delete() } }
        }
    }

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
