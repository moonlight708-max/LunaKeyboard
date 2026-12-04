package com.example.data

import android.content.Context
import android.media.MediaMetadataRetriever
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

enum class VideoOrientation(val label: String) {
    LANDSCAPE("Landscape"),
    PORTRAIT("Portrait"),
    SQUARE("Square"),
    UNKNOWN("Auto"),
}

@Immutable
data class VideoFramingPreset(
    val scale: Float,
    val offsetX: Float,
    val offsetY: Float,
    val fitMode: CustomVideoFitMode,
)

@Immutable
data class VaultVideoItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String,
    val isUserAdded: Boolean = false,
)

@Immutable
data class VaultVideoMetadata(
    val width: Int = 0,
    val height: Int = 0,
    val durationMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val orientation: VideoOrientation = VideoOrientation.UNKNOWN,
    val localPath: String? = null,
) {
    val isCached: Boolean
        get() = !localPath.isNullOrBlank() && File(localPath).exists()

    val aspectRatioLabel: String
        get() = when {
            width > 0 && height > 0 -> "${width}×${height}"
            else -> orientation.label
        }

    val durationLabel: String
        get() = if (durationMs > 0L) {
            val sec = (durationMs / 1000L).coerceAtLeast(1L)
            "${sec}s"
        } else {
            "Loop"
        }
}

object WallpaperVaultCatalog {
    val builtInVideos: List<VaultVideoItem> = listOf(
        VaultVideoItem(
            id = "vault_gozahy",
            title = "Luna Motion #1",
            subtitle = "Catbox HD clip • gozahy.mp4",
            url = "https://files.catbox.moe/gozahy.mp4",
        ),
        VaultVideoItem(
            id = "vault_f9hxp8",
            title = "Luna Motion #2",
            subtitle = "Catbox HD clip • f9hxp8.mp4",
            url = "https://files.catbox.moe/f9hxp8.mp4",
        ),
        VaultVideoItem(
            id = "vault_saogax",
            title = "Luna Motion #3",
            subtitle = "Catbox HD clip • saogax.mp4",
            url = "https://files.catbox.moe/saogax.mp4",
        ),
        VaultVideoItem(
            id = "vault_16wlrl",
            title = "Luna Motion #4",
            subtitle = "Catbox HD clip • 16wlrl.mp4",
            url = "https://files.catbox.moe/16wlrl.mp4",
        ),
        VaultVideoItem(
            id = "vault_uya28e",
            title = "Luna Motion #5",
            subtitle = "Catbox HD clip • uya28e.mp4",
            url = "https://files.catbox.moe/uya28e.mp4",
        ),
    )

    fun classifyOrientation(width: Int, height: Int): VideoOrientation {
        if (width <= 0 || height <= 0) return VideoOrientation.UNKNOWN
        val ratio = width.toFloat() / height.toFloat()
        return when {
            ratio > 1.06f -> VideoOrientation.LANDSCAPE
            ratio < 0.94f -> VideoOrientation.PORTRAIT
            else -> VideoOrientation.SQUARE
        }
    }

    fun recommendedFraming(orientation: VideoOrientation): VideoFramingPreset {
        return when (orientation) {
            VideoOrientation.PORTRAIT -> VideoFramingPreset(
                scale = 1.0f,
                offsetX = 0f,
                offsetY = -0.22f,
                fitMode = CustomVideoFitMode.SMART_CROP,
            )
            VideoOrientation.LANDSCAPE -> VideoFramingPreset(
                scale = 1.0f,
                offsetX = 0f,
                offsetY = 0f,
                fitMode = CustomVideoFitMode.SMART_CROP,
            )
            VideoOrientation.SQUARE -> VideoFramingPreset(
                scale = 1.0f,
                offsetX = 0f,
                offsetY = -0.08f,
                fitMode = CustomVideoFitMode.SMART_CROP,
            )
            VideoOrientation.UNKNOWN -> VideoFramingPreset(
                scale = 1.0f,
                offsetX = 0f,
                offsetY = 0f,
                fitMode = CustomVideoFitMode.SMART_CROP,
            )
        }
    }

    fun validateCustomVideoUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.startsWith("http://", ignoreCase = true)
        ) {
            return null
        }
        return trimmed
    }

    fun stableIdForUrl(url: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(url.toByteArray())
        val hex = digest.take(6).joinToString("") { "%02x".format(it) }
        return "custom_$hex"
    }
}

object WallpaperVaultRepository {
    private const val VAULT_DIR = "wallpaper_vault"
    private const val MAX_VAULT_VIDEO_BYTES = 120L * 1024L * 1024L

    fun vaultFileFor(context: Context, id: String): File {
        val dir = File(context.filesDir, VAULT_DIR).apply { mkdirs() }
        val safeId = id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(dir, "$safeId.mp4")
    }

    fun findVaultIdForPath(context: Context, path: String): String? {
        if (path.isBlank()) return null
        val vaultDirPath = File(context.filesDir, VAULT_DIR).absolutePath
        if (!path.startsWith(vaultDirPath)) return null
        val name = File(path).name
        return if (name.endsWith(".mp4")) name.removeSuffix(".mp4") else null
    }

    suspend fun loadCachedMetadata(
        context: Context,
        items: List<VaultVideoItem>,
    ): Map<String, VaultVideoMetadata> = withContext(Dispatchers.IO) {
        buildMap {
            items.forEach { item ->
                val file = vaultFileFor(context, item.id)
                if (file.exists() && file.length() > 1024L) {
                    put(item.id, probeLocalFile(file))
                }
            }
        }
    }

    suspend fun probeRemoteOrientation(url: String): VideoOrientation = withContext(Dispatchers.IO) {
        runCatching {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(url, emptyMap())
                val rawW = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                val rawH = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                val rot = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                val (w, h) = if (rot == 90 || rot == 270) rawH to rawW else rawW to rawH
                WallpaperVaultCatalog.classifyOrientation(w, h)
            } finally {
                runCatching { retriever.release() }
            }
        }.getOrDefault(VideoOrientation.UNKNOWN)
    }

    suspend fun downloadAndCacheVideo(
        context: Context,
        item: VaultVideoItem,
        onProgress: (Int) -> Unit = {},
    ): Result<VaultVideoMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val target = vaultFileFor(context, item.id)
            if (target.exists() && target.length() > 4096L) {
                onProgress(100)
                return@runCatching probeLocalFile(target)
            }

            val tempFile = File(target.parentFile, "${item.id}.tmp")
            var connection: HttpURLConnection? = null
            try {
                var currentUrl = item.url
                var redirects = 0
                while (redirects < 4) {
                    val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 15_000
                        readTimeout = 30_000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "LunaKeyboard/2.1 Android")
                        setRequestProperty("Accept", "video/mp4,video/*,*/*")
                    }
                    conn.connect()
                    val code = conn.responseCode
                    if (code in 300..399) {
                        val loc = conn.getHeaderField("Location")
                        conn.disconnect()
                        if (loc.isNullOrBlank()) error("Redirect failed")
                        currentUrl = loc
                        redirects++
                        continue
                    }
                    connection = conn
                    break
                }

                val conn = connection ?: error("Could not connect")
                val status = conn.responseCode
                if (status !in 200..299) {
                    error("Server returned HTTP $status")
                }

                val totalBytes = conn.contentLengthLong
                conn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = 0L
                        var lastReportedPct = -1
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            downloaded += read
                            if (downloaded > MAX_VAULT_VIDEO_BYTES) {
                                error("Video exceeds 120 MB limit")
                            }
                            output.write(buffer, 0, read)
                            if (totalBytes > 0L) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                if (pct != lastReportedPct) {
                                    lastReportedPct = pct
                                    onProgress(pct)
                                }
                            }
                        }
                    }
                }

                if (tempFile.length() <= 1024L) {
                    tempFile.delete()
                    error("Downloaded file is empty")
                }
                if (target.exists()) target.delete()
                if (!tempFile.renameTo(target)) {
                    tempFile.copyTo(target, overwrite = true)
                    tempFile.delete()
                }
                onProgress(100)
                probeLocalFile(target)
            } finally {
                runCatching { connection?.disconnect() }
                if (tempFile.exists()) runCatching { tempFile.delete() }
            }
        }
    }

    suspend fun deleteCachedVideo(context: Context, id: String) = withContext(Dispatchers.IO) {
        runCatching {
            val file = vaultFileFor(context, id)
            if (file.exists()) file.delete()
        }
    }

    fun probeLocalFile(file: File): VaultVideoMetadata {
        if (!file.exists()) return VaultVideoMetadata()
        var w = 0
        var h = 0
        var duration = 0L
        val retriever = MediaMetadataRetriever()
        runCatching {
            retriever.setDataSource(file.absolutePath)
            val rawW = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            val rawH = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val rot = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            val oriented = if (rot == 90 || rot == 270) rawH to rawW else rawW to rawH
            w = oriented.first
            h = oriented.second
            duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        }
        runCatching { retriever.release() }
        return VaultVideoMetadata(
            width = w,
            height = h,
            durationMs = duration,
            fileSizeBytes = file.length(),
            orientation = WallpaperVaultCatalog.classifyOrientation(w, h),
            localPath = file.absolutePath,
        )
    }
}
