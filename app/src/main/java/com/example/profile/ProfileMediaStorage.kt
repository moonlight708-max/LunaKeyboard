package com.example.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

enum class ProfileImageSlot(val fileSuffix: String, val maxDimPx: Int) {
    AVATAR("avatar.jpg", 512),
    BANNER("banner.jpg", 1280),
}

object ProfileMediaStorage {
    private const val DIR_NAME = "profile_media"

    private fun sanitizedUid(uid: String): String =
        uid.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "default" }

    fun mediaFileFor(context: Context, uid: String, slot: ProfileImageSlot): File {
        val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
        return File(dir, "${sanitizedUid(uid)}_${slot.fileSuffix}")
    }

    fun resolveLocalPath(context: Context, uid: String, slot: ProfileImageSlot): String? {
        val file = mediaFileFor(context, uid, slot)
        return if (file.exists() && file.length() > 0L) file.absolutePath else null
    }

    suspend fun saveProfileImage(
        context: Context,
        uid: String,
        slot: ProfileImageSlot,
        uri: Uri,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeScaledBitmap(context, uri, slot.maxDimPx)
                ?: error("Unable to decode selected image")
            val target = mediaFileFor(context, uid, slot)
            val tmpFile = File(target.parentFile, "${target.name}.tmp")
            try {
                tmpFile.outputStream().use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                if (target.exists()) target.delete()
                if (!tmpFile.renameTo(target)) {
                    tmpFile.copyTo(target, overwrite = true)
                    tmpFile.delete()
                }
            } finally {
                bitmap.recycle()
            }
            target.absolutePath
        }
    }

    suspend fun loadImageBitmap(path: String): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(path)
            if (!file.exists() || file.length() <= 0L) return@runCatching null
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxDimPx: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val maxSide = maxOf(info.size.width, info.size.height)
                if (maxSide > maxDimPx) {
                    val ratio = maxDimPx.toFloat() / maxSide.toFloat()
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
        while (maxSide / sampleSize > maxDimPx) {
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
