package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class SavedBackgroundMedia(
    val filePath: String,
    val type: CustomBackgroundType,
)

object KeyboardMediaStorage {
    private const val DIR_NAME = "keyboard_bg"
    private const val MAX_IMAGE_DIM_PX = 1280
    private const val MAX_VIDEO_BYTES = 120L * 1024L * 1024L

    suspend fun savePickedMedia(
        context: Context,
        uri: Uri,
    ): Result<SavedBackgroundMedia> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri)?.lowercase().orEmpty()
            val isVideo = mime.startsWith("video/") || uri.toString().lowercase().let {
                it.endsWith(".mp4") || it.endsWith(".webm") || it.endsWith(".mkv") || it.endsWith(".mov")
            }

            val bgDir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val timestamp = System.currentTimeMillis()

            val savedFile: File
            val mediaType: CustomBackgroundType

            if (isVideo) {
                val target = File(bgDir, "bg_video_$timestamp.mp4")
                resolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            total += read
                            if (total > MAX_VIDEO_BYTES) {
                                error("Video exceeds 120 MB limit")
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                } ?: error("Unable to read selected video")
                if (target.length() <= 0L) {
                    target.delete()
                    error("Selected video is empty")
                }
                savedFile = target
                mediaType = CustomBackgroundType.VIDEO
            } else {
                val target = File(bgDir, "bg_image_$timestamp.jpg")
                val bitmap = decodeScaledBitmap(context, uri) ?: error("Unable to decode selected image")
                try {
                    target.outputStream().use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    }
                } finally {
                    bitmap.recycle()
                }
                savedFile = target
                mediaType = CustomBackgroundType.IMAGE
            }

            // Clean up previous background files after the new one is safely written
            bgDir.listFiles()?.forEach { existing ->
                if (existing.absolutePath != savedFile.absolutePath) {
                    runCatching { existing.delete() }
                }
            }

            SavedBackgroundMedia(
                filePath = savedFile.absolutePath,
                type = mediaType,
            )
        }
    }

    suspend fun clearAllMedia(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            val bgDir = File(context.filesDir, DIR_NAME)
            if (bgDir.exists()) {
                bgDir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    suspend fun clearTempMediaCache(context: Context): Long = withContext(Dispatchers.IO) {
        var freedBytes = 0L
        runCatching {
            val sharedGifsDir = File(context.cacheDir, "shared_gifs")
            if (sharedGifsDir.exists()) {
                sharedGifsDir.listFiles()?.forEach { file ->
                    val len = file.length()
                    if (file.delete()) freedBytes += len
                }
            }
            val vaultDir = File(context.filesDir, "wallpaper_vault")
            if (vaultDir.exists()) {
                vaultDir.listFiles()?.forEach { file ->
                    if (file.name.endsWith(".tmp")) {
                        val len = file.length()
                        if (file.delete()) freedBytes += len
                    }
                }
            }
            context.cacheDir.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".tmp") || file.name.endsWith(".gif"))) {
                    val len = file.length()
                    if (file.delete()) freedBytes += len
                }
            }
        }
        freedBytes
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val maxSide = maxOf(info.size.width, info.size.height)
                if (maxSide > MAX_IMAGE_DIM_PX) {
                    val ratio = MAX_IMAGE_DIM_PX.toFloat() / maxSide.toFloat()
                    decoder.setTargetSize(
                        (info.size.width * ratio).toInt().coerceAtLeast(1),
                        (info.size.height * ratio).toInt().coerceAtLeast(1),
                    )
                }
            }
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        var sampleSize = 1
        while (maxSide / sampleSize > MAX_IMAGE_DIM_PX) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }
}
