package com.example.ui.theme

import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.LruCache
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.CustomBackgroundType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private object CustomImageMemoryCache {
    private val cache = LruCache<String, ImageBitmap>(4)

    fun get(path: String): ImageBitmap? = cache.get(path)
    fun put(path: String, bitmap: ImageBitmap) {
        cache.put(path, bitmap)
    }
}

@Composable
fun CustomMediaBackdrop(
    mediaPath: String,
    mediaType: CustomBackgroundType,
    dimAlpha: Float,
    videoVolume: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val safeDim = dimAlpha.coerceIn(0.0f, 0.85f)

    Box(modifier = modifier.clipToBounds()) {
        when (mediaType) {
            CustomBackgroundType.IMAGE -> {
                var bitmap by remember(mediaPath) {
                    mutableStateOf(CustomImageMemoryCache.get(mediaPath))
                }
                LaunchedEffect(mediaPath) {
                    if (bitmap == null && mediaPath.isNotBlank()) {
                        val loaded = withContext(Dispatchers.IO) {
                            val file = File(mediaPath)
                            if (!file.exists()) return@withContext null
                            runCatching {
                                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                                BitmapFactory.decodeFile(file.absolutePath, bounds)
                                val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
                                var sample = 1
                                while (maxSide / sample > 1280) {
                                    sample *= 2
                                }
                                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                                BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
                            }.getOrNull()
                        }
                        if (loaded != null) {
                            CustomImageMemoryCache.put(mediaPath, loaded)
                            bitmap = loaded
                        }
                    }
                }
                val resolved = bitmap
                if (resolved != null) {
                    Image(
                        bitmap = resolved,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color(0xFF0A0F1A)),
                    )
                }
            }
            CustomBackgroundType.VIDEO -> {
                LoopingVideoBackdrop(
                    videoPath = mediaPath,
                    volume = videoVolume.coerceIn(0f, 1f),
                    modifier = Modifier.matchParentSize(),
                )
            }
            CustomBackgroundType.NONE -> Unit
        }

        // Protective translucent scrim so key labels stay crisp
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color(0xFF060914).copy(alpha = safeDim)),
        )
    }
}

@Composable
private fun LoopingVideoBackdrop(
    videoPath: String,
    volume: Float,
    modifier: Modifier = Modifier,
) {
    var activePlayer by remember(videoPath) { mutableStateOf<MediaPlayer?>(null) }
    val latestVolume by rememberUpdatedState(volume.coerceIn(0f, 1f))
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(activePlayer, latestVolume) {
        runCatching {
            activePlayer?.setVolume(latestVolume, latestVolume)
        }
    }

    DisposableEffect(lifecycleOwner, videoPath) {
        val observer = LifecycleEventObserver { _, event ->
            val player = activePlayer ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching {
                    player.setVolume(latestVolume, latestVolume)
                    if (!player.isPlaying) {
                        player.start()
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> runCatching {
                    if (player.isPlaying) {
                        player.pause()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(videoPath) {
        onDispose {
            runCatching {
                activePlayer?.stop()
                activePlayer?.release()
            }
            activePlayer = null
        }
    }

    AndroidView(
        factory = { context ->
            TextureView(context).apply {
                isOpaque = false
                tag = videoPath
                attachVideoListener(
                    textureView = this,
                    videoPath = videoPath,
                    volumeProvider = { latestVolume },
                    onPlayerCreated = { player ->
                        runCatching { activePlayer?.release() }
                        activePlayer = player
                    },
                )
            }
        },
        update = { textureView ->
            if (textureView.tag != videoPath) {
                textureView.tag = videoPath
                runCatching {
                    activePlayer?.stop()
                    activePlayer?.release()
                }
                activePlayer = null
                attachVideoListener(
                    textureView = textureView,
                    videoPath = videoPath,
                    volumeProvider = { latestVolume },
                    onPlayerCreated = { player ->
                        runCatching { activePlayer?.release() }
                        activePlayer = player
                    },
                )
            }
        },
        onRelease = {
            runCatching {
                activePlayer?.stop()
                activePlayer?.release()
            }
            activePlayer = null
        },
        modifier = modifier,
    )
}

private fun attachVideoListener(
    textureView: TextureView,
    videoPath: String,
    volumeProvider: () -> Float,
    onPlayerCreated: (MediaPlayer?) -> Unit,
) {
    var mediaPlayer: MediaPlayer? = null
    var activeSurface: Surface? = null
    var videoW = 0
    var videoH = 0

    fun applyCenterCropMatrix(viewW: Int, viewH: Int) {
        if (viewW <= 0 || viewH <= 0 || videoW <= 0 || videoH <= 0) return
        val viewRatio = viewW.toFloat() / viewH.toFloat()
        val videoRatio = videoW.toFloat() / videoH.toFloat()
        val scaleX: Float
        val scaleY: Float
        if (videoRatio > viewRatio) {
            scaleX = videoRatio / viewRatio
            scaleY = 1f
        } else {
            scaleX = 1f
            scaleY = viewRatio / videoRatio
        }
        val matrix = Matrix()
        matrix.setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
        textureView.setTransform(matrix)
    }

    fun startPlayback(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
        val file = File(videoPath)
        if (!file.exists()) return
        runCatching {
            val surface = Surface(surfaceTexture)
            activeSurface = surface
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                        .build()
                )
                setDataSource(file.absolutePath)
                setSurface(surface)
                isLooping = true
                val initialVol = volumeProvider().coerceIn(0f, 1f)
                setVolume(initialVol, initialVol)
                setOnVideoSizeChangedListener { _, w, h ->
                    videoW = w
                    videoH = h
                    applyCenterCropMatrix(textureView.width.takeIf { it > 0 } ?: width, textureView.height.takeIf { it > 0 } ?: height)
                }
                setOnPreparedListener { prepared ->
                    videoW = prepared.videoWidth
                    videoH = prepared.videoHeight
                    applyCenterCropMatrix(textureView.width.takeIf { it > 0 } ?: width, textureView.height.takeIf { it > 0 } ?: height)
                    val currentVol = volumeProvider().coerceIn(0f, 1f)
                    prepared.setVolume(currentVol, currentVol)
                    prepared.start()
                }
                setOnErrorListener { _, _, _ -> true }
                prepareAsync()
            }
            mediaPlayer = player
            onPlayerCreated(player)
        }
    }

    textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
        override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
            startPlayback(surface, width, height)
        }

        override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
            applyCenterCropMatrix(width, height)
        }

        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
            runCatching {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            }
            mediaPlayer = null
            onPlayerCreated(null)
            runCatching { activeSurface?.release() }
            activeSurface = null
            return true
        }

        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
    }

    if (textureView.isAvailable) {
        textureView.surfaceTexture?.let { surface ->
            startPlayback(surface, textureView.width, textureView.height)
        }
    }
}
