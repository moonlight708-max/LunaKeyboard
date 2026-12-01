package com.example.ime.gif

import android.content.Context
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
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
)

@Immutable
data class AnimeGifCategory(
    val id: String,
    val label: String,
    val icon: String,
    val tags: List<String>,
)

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

    fun tagDisplayName(tag: String): String = tag.replaceFirstChar { it.uppercase() }
}

object AnimeGifRepository {
    private val memoryCache = ConcurrentHashMap<String, List<AnimeGifItem>>()

    suspend fun fetchCategoryGifs(
        category: AnimeGifCategory,
        selectedTag: String? = null,
        forceRefresh: Boolean = false,
    ): Result<List<AnimeGifItem>> = withContext(Dispatchers.IO) {
        val targetTags = if (selectedTag != null) listOf(selectedTag) else category.tags
        val cacheKey = "${category.id}:${selectedTag ?: "all"}"
        if (!forceRefresh) {
            memoryCache[cacheKey]?.takeIf { it.isNotEmpty() }?.let { cached ->
                return@withContext Result.success(cached)
            }
        }

        val collected = mutableListOf<AnimeGifItem>()
        val perTagAmount = if (targetTags.size == 1) 16 else 5
        var lastError: Throwable? = null

        for (tag in targetTags) {
            val result = fetchFromNekosBest(tag, perTagAmount)
                .recoverCatching { fetchFromWaifuPics(tag).getOrThrow() }
            result.onSuccess { items ->
                collected.addAll(items)
            }.onFailure { err ->
                lastError = err
            }
        }

        val deduped = collected.distinctBy { it.url }
        if (deduped.isNotEmpty()) {
            val ordered = if (targetTags.size > 1) deduped.shuffled() else deduped
            memoryCache[cacheKey] = ordered
            Result.success(ordered)
        } else {
            Result.failure(lastError ?: IllegalStateException("No Anime GIFs available"))
        }
    }

    suspend fun downloadGifToShareCache(
        context: Context,
        gifUrl: String,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "shared_gifs").apply { mkdirs() }
            trimOldGifCache(dir)
            val hash = sha256Hex(gifUrl).take(20)
            val targetFile = File(dir, "luna_anime_$hash.gif")
            if (targetFile.exists() && targetFile.length() > 1024L) {
                return@runCatching targetFile
            }

            val conn = (URL(gifUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 9000
                readTimeout = 12000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "LunaKeyboard/1.1.0 Android")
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

    private fun fetchFromNekosBest(tag: String, amount: Int): Result<List<AnimeGifItem>> = runCatching {
        val url = URL("https://api.nekos.best/api/v2/$tag?amount=${amount.coerceIn(1, 20)}")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 7000
            readTimeout = 8000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "LunaKeyboard/1.1.0 Android")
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

    private fun fetchFromWaifuPics(tag: String): Result<List<AnimeGifItem>> = runCatching {
        val mapped = when (tag) {
            "laugh", "think", "shrug", "baka", "sleep", "angry" -> "smile"
            else -> tag
        }
        val url = URL("https://api.waifu.pics/many/sfw/$mapped")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 7000
            readTimeout = 8000
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "LunaKeyboard/1.1.0 Android")
        }
        try {
            conn.outputStream.use { it.write("{}".toByteArray()) }
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode}")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val files = JSONObject(body).optJSONArray("files") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until minOf(files.length(), 14)) {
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
