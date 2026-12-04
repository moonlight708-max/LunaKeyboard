package com.example.ui.theme

import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.CustomBackgroundType
import com.example.data.CustomVideoFitMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

data class VideoTransformParams(
    val scaleX: Float,
    val scaleY: Float,
    val translateX: Float,
    val translateY: Float,
)

fun computeVideoTransformParams(
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int,
    zoomScale: Float = 1.0f,
    offsetX: Float = 0f,
    offsetY: Float = 0f,
    fitMode: CustomVideoFitMode = CustomVideoFitMode.SMART_CROP,
): VideoTransformParams {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) {
        return VideoTransformParams(1f, 1f, 0f, 0f)
    }
    val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()

    val baseScaleX: Float
    val baseScaleY: Float
    when (fitMode) {
        CustomVideoFitMode.SMART_CROP -> {
            if (videoRatio > viewRatio) {
                baseScaleX = videoRatio / viewRatio
                baseScaleY = 1f
            } else {
                baseScaleX = 1f
                baseScaleY = viewRatio / videoRatio
            }
        }
        CustomVideoFitMode.FIT_BLUR -> {
            if (videoRatio > viewRatio) {
                baseScaleX = 1f
                baseScaleY = viewRatio / videoRatio
            } else {
                baseScaleX = videoRatio / viewRatio
                baseScaleY = 1f
            }
        }
    }

    val clampedZoom = zoomScale.coerceIn(1.0f, 2.2f)
    val finalScaleX = baseScaleX * clampedZoom
    val finalScaleY = baseScaleY * clampedZoom

    // Rendered dimensions before translation = viewWidth * finalScaleX, viewHeight * finalScaleY.
    // Excess slack on each axis = (rendered - view) / 2, or gentle shift inside FIT_BLUR frame.
    val slackX = when (fitMode) {
        CustomVideoFitMode.SMART_CROP -> max(0f, (finalScaleX - 1f) * viewWidth * 0.5f)
        CustomVideoFitMode.FIT_BLUR -> max(viewWidth * 0.28f, kotlin.math.abs(finalScaleX - 1f) * viewWidth * 0.5f)
    }
    val slackY = when (fitMode) {
        CustomVideoFitMode.SMART_CROP -> max(0f, (finalScaleY - 1f) * viewHeight * 0.5f)
        CustomVideoFitMode.FIT_BLUR -> max(viewHeight * 0.28f, kotlin.math.abs(finalScaleY - 1f) * viewHeight * 0.5f)
    }

    val clampedX = offsetX.coerceIn(-1f, 1f)
    val clampedY = offsetY.coerceIn(-1f, 1f)

    // Positive offsetY shifts the visible window DOWN (translates video UP, negative tx/ty),
    // while negative offsetY focuses nearer the TOP of tall portrait videos (translates video DOWN).
    val translateX = -clampedX * slackX
    val translateY = -clampedY * slackY

    return VideoTransformParams(
        scaleX = finalScaleX,
        scaleY = finalScaleY,
        translateX = translateX,
        translateY = translateY,
    )
}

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
    playbackSpeed: Float = 1.0f,
    vignetteAlpha: Float = 0.22f,
    scale: Float = 1.0f,
    offsetX: Float = 0f,
    offsetY: Float = 0f,
    videoFitMode: CustomVideoFitMode = CustomVideoFitMode.SMART_CROP,
    posterPath: String? = null,
    onPlaybackError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val safeDim = dimAlpha.coerceIn(0.0f, 0.85f)
    val safeSpeed = playbackSpeed.coerceIn(0.5f, 1.5f)
    val safeVignette = vignetteAlpha.coerceIn(0.0f, 0.75f)
    val safeScale = scale.coerceIn(1.0f, 2.2f)
    val safeOffsetX = offsetX.coerceIn(-1f, 1f)
    val safeOffsetY = offsetY.coerceIn(-1f, 1f)
    val vignetteBrush = remember(safeVignette) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF040711).copy(alpha = safeVignette * 0.85f),
                Color.Transparent,
                Color.Transparent,
                Color(0xFF040711).copy(alpha = safeVignette),
            )
        )
    }

    Box(modifier = modifier.clipToBounds()) {
        // Ambient frosted layer visible behind uncropped FIT_BLUR videos or while loading
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1E293B),
                            Color(0xFF0F172A),
                            Color(0xFF050811),
                        )
                    )
                ),
        )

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
                        contentScale = if (videoFitMode == CustomVideoFitMode.FIT_BLUR) {
                            ContentScale.Fit
                        } else {
                            ContentScale.Crop
                        },
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                scaleX = safeScale
                                scaleY = safeScale
                                translationX = -safeOffsetX * size.width * 0.25f * safeScale
                                translationY = -safeOffsetY * size.height * 0.25f * safeScale
                            },
                    )
                }
            }
            CustomBackgroundType.VIDEO -> {
                LoopingVideoBackdrop(
                    videoPath = mediaPath,
                    volume = videoVolume.coerceIn(0f, 1f),
                    playbackSpeed = safeSpeed,
                    zoomScale = safeScale,
                    offsetX = safeOffsetX,
                    offsetY = safeOffsetY,
                    fitMode = videoFitMode,
                    posterPath = posterPath,
                    onPlaybackError = onPlaybackError,
                    modifier = Modifier.matchParentSize(),
                )
            }
            CustomBackgroundType.NONE -> Unit
        }

        if (safeVignette > 0.01f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(vignetteBrush),
            )
        }

        // Protective translucent scrim so key labels stay crisp
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color(0xFF060914).copy(alpha = safeDim)),
        )
    }
}

private class VideoFramingController {
    var zoomScale: Float = 1.0f
    var offsetX: Float = 0f
    var offsetY: Float = 0f
    var fitMode: CustomVideoFitMode = CustomVideoFitMode.SMART_CROP
    var videoWidth: Int = 0
    var videoHeight: Int = 0

    fun applyMatrix(textureView: TextureView, viewW: Int = textureView.width, viewH: Int = textureView.height) {
        if (viewW <= 0 || viewH <= 0 || videoWidth <= 0 || videoHeight <= 0) return
        val params = computeVideoTransformParams(
            viewWidth = viewW,
            viewHeight = viewH,
            videoWidth = videoWidth,
            videoHeight = videoHeight,
            zoomScale = zoomScale,
            offsetX = offsetX,
            offsetY = offsetY,
            fitMode = fitMode,
        )
        val matrix = Matrix()
        matrix.setScale(params.scaleX, params.scaleY, viewW / 2f, viewH / 2f)
        matrix.postTranslate(params.translateX, params.translateY)
        textureView.setTransform(matrix)
    }
}

@Composable
private fun LoopingVideoBackdrop(
    videoPath: String,
    volume: Float,
    playbackSpeed: Float = 1.0f,
    zoomScale: Float,
    offsetX: Float,
    offsetY: Float,
    fitMode: CustomVideoFitMode,
    posterPath: String? = null,
    onPlaybackError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activePlayer by remember(videoPath) { mutableStateOf<MediaPlayer?>(null) }
    var isBuffering by remember(videoPath) { mutableStateOf(true) }
    val framingController = remember(videoPath) { VideoFramingController() }
    val latestVolume by rememberUpdatedState(volume.coerceIn(0f, 1f))
    val latestPlaybackSpeed by rememberUpdatedState(playbackSpeed.coerceIn(0.5f, 1.5f))
    val latestOnPlaybackError by rememberUpdatedState(onPlaybackError)
    val lifecycleOwner = LocalLifecycleOwner.current

    val isRemoteUrl = videoPath.startsWith("http://", ignoreCase = true) ||
        videoPath.startsWith("https://", ignoreCase = true)

    LaunchedEffect(videoPath, isBuffering) {
        if (isRemoteUrl && isBuffering) {
            delay(10_000L)
            if (isBuffering) {
                isBuffering = false
                latestOnPlaybackError()
            }
        }
    }

    val posterBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = posterPath) {
        value = if (posterPath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(posterPath)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
                }.getOrNull()
            }
        }
    }

    LaunchedEffect(activePlayer, latestVolume) {
        runCatching {
            activePlayer?.setVolume(latestVolume, latestVolume)
        }
    }

    LaunchedEffect(activePlayer, latestPlaybackSpeed) {
        val player = activePlayer ?: return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                if (player.isPlaying) {
                    player.playbackParams = player.playbackParams.setSpeed(latestPlaybackSpeed)
                }
            }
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

    Box(modifier = modifier) {
        AndroidView(
            factory = { context ->
                TextureView(context).apply {
                    isOpaque = false
                    tag = videoPath
                    framingController.zoomScale = zoomScale
                    framingController.offsetX = offsetX
                    framingController.offsetY = offsetY
                    framingController.fitMode = fitMode
                    attachVideoListener(
                        textureView = this,
                        videoPath = videoPath,
                        framingController = framingController,
                        volumeProvider = { latestVolume },
                        speedProvider = { latestPlaybackSpeed },
                        onPlayerCreated = { player ->
                            runCatching { activePlayer?.release() }
                            activePlayer = player
                        },
                        onReadyStateChanged = { ready -> isBuffering = !ready },
                        onPlaybackError = { latestOnPlaybackError() },
                    )
                }
            },
            update = { textureView ->
                framingController.zoomScale = zoomScale
                framingController.offsetX = offsetX
                framingController.offsetY = offsetY
                framingController.fitMode = fitMode

                if (textureView.tag != videoPath) {
                    textureView.tag = videoPath
                    isBuffering = true
                    runCatching {
                        activePlayer?.stop()
                        activePlayer?.release()
                    }
                    activePlayer = null
                    framingController.videoWidth = 0
                    framingController.videoHeight = 0
                    attachVideoListener(
                        textureView = textureView,
                        videoPath = videoPath,
                        framingController = framingController,
                        volumeProvider = { latestVolume },
                        speedProvider = { latestPlaybackSpeed },
                        onPlayerCreated = { player ->
                            runCatching { activePlayer?.release() }
                            activePlayer = player
                        },
                        onReadyStateChanged = { ready -> isBuffering = !ready },
                        onPlaybackError = { latestOnPlaybackError() },
                    )
                } else {
                    framingController.applyMatrix(textureView)
                }
            },
            onRelease = {
                runCatching {
                    activePlayer?.stop()
                    activePlayer?.release()
                }
                activePlayer = null
            },
            modifier = Modifier.matchParentSize(),
        )

        if (isBuffering && posterBitmap != null) {
            Image(
                bitmap = posterBitmap!!,
                contentDescription = null,
                contentScale = if (fitMode == CustomVideoFitMode.FIT_BLUR) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                        translationX = -offsetX * size.width * 0.25f * zoomScale
                        translationY = -offsetY * size.height * 0.25f * zoomScale
                    },
            )
        }

        if (isBuffering) {
            CircularProgressIndicator(
                color = Color.White.copy(alpha = 0.85f),
                strokeWidth = 2.dp,
                modifier = Modifier
                    .align(Alignment.Center),
            )
        }
    }
}

private fun attachVideoListener(
    textureView: TextureView,
    videoPath: String,
    framingController: VideoFramingController,
    volumeProvider: () -> Float,
    speedProvider: () -> Float,
    onPlayerCreated: (MediaPlayer?) -> Unit,
    onReadyStateChanged: (Boolean) -> Unit,
    onPlaybackError: () -> Unit,
) {
    var mediaPlayer: MediaPlayer? = null
    var activeSurface: Surface? = null

    fun startPlayback(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
        val isRemote = videoPath.startsWith("http://", ignoreCase = true) ||
            videoPath.startsWith("https://", ignoreCase = true)
        if (!isRemote) {
            val file = File(videoPath)
            if (!file.exists()) {
                onReadyStateChanged(true)
                onPlaybackError()
                return
            }
        }
        onReadyStateChanged(false)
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
                if (isRemote) {
                    setDataSource(
                        textureView.context,
                        Uri.parse(videoPath),
                        mapOf("User-Agent" to "LunaKeyboard/2.2 Android"),
                    )
                } else {
                    setDataSource(videoPath)
                }
                setSurface(surface)
                isLooping = true
                runCatching { setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT) }
                val initialVol = volumeProvider().coerceIn(0f, 1f)
                setVolume(initialVol, initialVol)
                setOnVideoSizeChangedListener { _, w, h ->
                    framingController.videoWidth = w
                    framingController.videoHeight = h
                    framingController.applyMatrix(
                        textureView,
                        textureView.width.takeIf { it > 0 } ?: width,
                        textureView.height.takeIf { it > 0 } ?: height,
                    )
                }
                setOnInfoListener { _, what, _ ->
                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                        onReadyStateChanged(true)
                    }
                    false
                }
                setOnPreparedListener { prepared ->
                    framingController.videoWidth = prepared.videoWidth
                    framingController.videoHeight = prepared.videoHeight
                    framingController.applyMatrix(
                        textureView,
                        textureView.width.takeIf { it > 0 } ?: width,
                        textureView.height.takeIf { it > 0 } ?: height,
                    )
                    val currentVol = volumeProvider().coerceIn(0f, 1f)
                    prepared.setVolume(currentVol, currentVol)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val targetSpeed = speedProvider().coerceIn(0.5f, 1.5f)
                        if (kotlin.math.abs(targetSpeed - 1.0f) > 0.02f) {
                            runCatching {
                                prepared.playbackParams = prepared.playbackParams.setSpeed(targetSpeed)
                            }
                        }
                    }
                    prepared.start()
                    textureView.postDelayed({ onReadyStateChanged(true) }, 140L)
                }
                setOnErrorListener { _, _, _ ->
                    onReadyStateChanged(true)
                    onPlaybackError()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
            onPlayerCreated(player)
        }.onFailure {
            onReadyStateChanged(true)
            onPlaybackError()
        }
    }

    textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
        override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
            startPlayback(surface, width, height)
        }

        override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
            framingController.applyMatrix(textureView, width, height)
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

        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
            onReadyStateChanged(true)
        }
    }

    if (textureView.isAvailable) {
        textureView.surfaceTexture?.let { surface ->
            startPlayback(surface, textureView.width, textureView.height)
        }
    }
}
