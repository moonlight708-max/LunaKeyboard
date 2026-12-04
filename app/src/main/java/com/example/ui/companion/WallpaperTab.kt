package com.example.ui.companion

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomBackgroundType
import com.example.data.CustomVideoFitMode
import com.example.data.KeyboardPreferences
import com.example.data.OneHandedMode
import com.example.data.VaultVideoItem
import com.example.data.VaultVideoMetadata
import com.example.data.VideoOrientation
import com.example.data.WallpaperVaultCatalog
import com.example.ui.theme.CustomMediaBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

private enum class VaultFilter(val label: String) {
    ALL("All"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
    CACHED("Cached"),
}

private enum class EditorControlTab(val label: String) {
    POSITION("Position"),
    LOOK("Keycaps & Dim"),
    SCREEN("Keyboard Size"),
}

@Composable
fun WallpaperTab(
    preferences: KeyboardPreferences,
    vaultVideos: List<VaultVideoItem> = WallpaperVaultCatalog.builtInVideos,
    vaultMetadata: Map<String, VaultVideoMetadata> = emptyMap(),
    vaultThumbnails: Map<String, String> = emptyMap(),
    previewingVaultVideo: VaultVideoItem? = null,
    downloadProgress: Map<String, Int> = emptyMap(),
    vaultErrors: Map<String, String> = emptyMap(),
    isProbingOrientations: Boolean = false,
    onPreviewVaultVideo: (VaultVideoItem?) -> Unit = {},
    onApplyVaultVideo: (VaultVideoItem) -> Unit = {},
    onDownloadAllVaultVideos: () -> Unit = {},
    onProbeOrientations: () -> Unit = {},
    onDeleteCachedVaultVideo: (VaultVideoItem) -> Unit = {},
    onClearCustomBackground: () -> Unit = {},
    onCustomBackgroundScaleChange: (Float) -> Unit = {},
    onCustomBackgroundOffsetXChange: (Float) -> Unit = {},
    onCustomBackgroundOffsetYChange: (Float) -> Unit = {},
    onCustomVideoFitModeChange: (CustomVideoFitMode) -> Unit = {},
    onApplyFramingPreset: (Float, Float, Float, CustomVideoFitMode) -> Unit = { _, _, _, _ -> },
    onCustomBackgroundDimChange: (Float) -> Unit = {},
    onCustomKeyAlphaChange: (Float) -> Unit = {},
    onCustomTextAlphaChange: (Float) -> Unit = {},
    onKeyBorderGlowChange: (Boolean) -> Unit = {},
    onCustomVideoAudioEnabledChange: (Boolean) -> Unit = {},
    onCustomVideoVolumeChange: (Float) -> Unit = {},
    onCustomVideoPlaybackSpeedChange: (Float) -> Unit = {},
    onCustomVideoVignetteChange: (Float) -> Unit = {},
    onKeyboardHeightScaleChange: (Float) -> Unit = {},
    onKeyboardBottomPaddingChange: (Int) -> Unit = {},
    onOneHandedModeChange: (OneHandedMode) -> Unit = {},
    onShowNumberRowChange: (Boolean) -> Unit = {},
    onOpenStudio: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var selectedFilter by remember { mutableStateOf(VaultFilter.ALL) }
    var editorTab by remember { mutableStateOf(EditorControlTab.POSITION) }
    var playingCardId by remember { mutableStateOf<String?>(null) }
    var isGestureAdjusting by remember { mutableStateOf(false) }

    LaunchedEffect(isGestureAdjusting) {
        if (isGestureAdjusting) {
            delay(900L)
            isGestureAdjusting = false
        }
    }

    val previewingMeta = previewingVaultVideo?.let { vaultMetadata[it.id] }
    val activeMediaPath = when {
        previewingVaultVideo != null -> {
            val cached = previewingMeta?.localPath
            if (!cached.isNullOrBlank() && File(cached).exists()) cached else previewingVaultVideo.url
        }
        preferences.customBackgroundType != CustomBackgroundType.NONE &&
            preferences.customBackgroundPath.isNotBlank() -> preferences.customBackgroundPath
        else -> ""
    }
    val activeMediaType = when {
        previewingVaultVideo != null -> CustomBackgroundType.VIDEO
        activeMediaPath.isNotBlank() -> preferences.customBackgroundType
        else -> CustomBackgroundType.NONE
    }
    val hasActivePreview = activeMediaType != CustomBackgroundType.NONE && activeMediaPath.isNotBlank()
    val activePosterPath = when {
        previewingVaultVideo != null -> vaultThumbnails[previewingVaultVideo.id]
        activeMediaPath.isNotBlank() -> {
            val matchedId = vaultMetadata.entries.firstOrNull { it.value.localPath == activeMediaPath }?.key
            matchedId?.let { vaultThumbnails[it] }
        }
        else -> null
    }

    val filteredVideos = remember(vaultVideos, vaultMetadata, selectedFilter) {
        vaultVideos.filter { item ->
            val meta = vaultMetadata[item.id]
            when (selectedFilter) {
                VaultFilter.ALL -> true
                VaultFilter.PORTRAIT -> meta?.orientation == VideoOrientation.PORTRAIT
                VaultFilter.LANDSCAPE -> meta?.orientation == VideoOrientation.LANDSCAPE
                VaultFilter.CACHED -> meta?.isCached == true
            }
        }
    }

    val cachedCount = remember(vaultVideos, vaultMetadata) {
        vaultVideos.count { vaultMetadata[it.id]?.isCached == true }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Interactive Keyboard Screen & Framing Studio Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CropFree,
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Keyboard Screen & Framing Editor",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = when {
                                    previewingVaultVideo != null -> "Previewing ${previewingVaultVideo.title} • Pinch or drag to align"
                                    hasActivePreview -> "Drag or pinch preview • Tune keys & screen below"
                                    else -> "Watch & preview any video below to customize keyboard fit"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (previewingVaultVideo != null) {
                        IconButton(
                            onClick = { onPreviewVaultVideo(null) },
                            modifier = Modifier.testTag("wallpaper_exit_preview_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close preview",
                                tint = colorScheme.onSurfaceVariant,
                            )
                        }
                    } else if (hasActivePreview) {
                        IconButton(
                            onClick = onClearCustomBackground,
                            modifier = Modifier.testTag("wallpaper_clear_active_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Remove wallpaper",
                                tint = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Live Interactive Keyboard Screen Preview (Pinch + Drag + Realistic Keyboard Overlay)
                val latestScale by rememberUpdatedState(preferences.customBackgroundScale)
                val latestOffsetX by rememberUpdatedState(preferences.customBackgroundOffsetX)
                val latestOffsetY by rememberUpdatedState(preferences.customBackgroundOffsetY)

                val previewBaseHeight = remember(preferences.keyboardHeightScale, preferences.keyboardBottomPaddingDp, preferences.showNumberRow) {
                    val base = if (preferences.showNumberRow) 232f else 208f
                    val scaled = base * (0.86f + (preferences.keyboardHeightScale - 0.8f) * 0.45f)
                    (scaled + preferences.keyboardBottomPaddingDp * 0.55f).dp
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(previewBaseHeight)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF111827))
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (hasActivePreview) colorScheme.primary.copy(alpha = 0.65f) else colorScheme.outline.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(18.dp),
                        )
                        .pointerInput(activeMediaPath, hasActivePreview) {
                            if (!hasActivePreview) return@pointerInput
                            detectTransformGestures { _, pan, zoom, _ ->
                                isGestureAdjusting = true
                                val w = size.width.coerceAtLeast(1)
                                val h = size.height.coerceAtLeast(1)
                                val nextScale = (latestScale * zoom).coerceIn(1.0f, 2.2f)
                                val nextX = (latestOffsetX - (pan.x / (w * 0.42f))).coerceIn(-1f, 1f)
                                val nextY = (latestOffsetY - (pan.y / (h * 0.42f))).coerceIn(-1f, 1f)
                                if (zoom != 1f) {
                                    onCustomBackgroundScaleChange(nextScale)
                                }
                                if (pan.x != 0f) {
                                    onCustomBackgroundOffsetXChange(nextX)
                                }
                                if (pan.y != 0f) {
                                    onCustomBackgroundOffsetYChange(nextY)
                                }
                            }
                        }
                        .testTag("wallpaper_framing_preview"),
                ) {
                    if (hasActivePreview) {
                        CustomMediaBackdrop(
                            mediaPath = activeMediaPath,
                            mediaType = activeMediaType,
                            dimAlpha = preferences.customBackgroundDim,
                            videoVolume = if (preferences.customVideoAudioEnabled) preferences.customVideoVolume else 0f,
                            playbackSpeed = preferences.customVideoPlaybackSpeed,
                            vignetteAlpha = preferences.customVideoVignette,
                            scale = latestScale,
                            offsetX = latestOffsetX,
                            offsetY = latestOffsetY,
                            videoFitMode = preferences.customVideoFitMode,
                            posterPath = activePosterPath,
                            onPlaybackError = {
                                val previewItem = previewingVaultVideo
                                if (previewItem != null &&
                                    previewingMeta?.isCached != true &&
                                    !downloadProgress.containsKey(previewItem.id)
                                ) {
                                    onApplyVaultVideo(previewItem)
                                }
                            },
                            modifier = Modifier.matchParentSize(),
                        )
                    }

                    // Alignment Grid Guides shown while panning/zooming
                    if (isGestureAdjusting && hasActivePreview) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val guideColor = Color.White.copy(alpha = 0.34f)
                            drawLine(guideColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), strokeWidth = 1.2f)
                            drawLine(guideColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), strokeWidth = 1.2f)
                            drawLine(guideColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.2f)
                        }
                    }

                    // Realistic Interactive-Proportion Luna Keyboard Screen Overlay
                    KeyboardScreenMockupOverlay(
                        preferences = preferences,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxSize(),
                    )

                    // Top Badges: Framing Telemetry + Audio Toggle
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xB2080E1C))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            val zStr = "${((preferences.customBackgroundScale * 10f).roundToInt() / 10f)}×"
                            val xPct = (preferences.customBackgroundOffsetX * 100f).roundToInt()
                            val yPct = (preferences.customBackgroundOffsetY * 100f).roundToInt()
                            Text(
                                text = if (hasActivePreview) {
                                    "Pinch & Drag • $zStr • X $xPct% • Y $yPct%"
                                } else {
                                    "Live Keyboard Screen Preview"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                        }

                        if (activeMediaType == CustomBackgroundType.VIDEO) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xB2080E1C))
                                    .clickable {
                                        onCustomVideoAudioEnabledChange(!preferences.customVideoAudioEnabled)
                                    }
                                    .testTag("wallpaper_preview_audio_toggle"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (preferences.customVideoAudioEnabled) {
                                        Icons.Filled.VolumeUp
                                    } else {
                                        Icons.Filled.VolumeOff
                                    },
                                    contentDescription = "Toggle preview sound",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                // Quick Save Banner when previewing an unapplied Vault video on keyboard
                if (previewingVaultVideo != null) {
                    val isBusy = downloadProgress.containsKey(previewingVaultVideo.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.primaryContainer.copy(alpha = 0.72f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Previewing ${previewingVaultVideo.title}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = if (previewingMeta?.isCached == true) "Cached offline • Tap Apply to lock in" else "Streaming live • Download to set as keyboard wallpaper",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            )
                        }
                        Button(
                            onClick = { onApplyVaultVideo(previewingVaultVideo) },
                            enabled = !isBusy,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("apply_previewed_video_button"),
                        ) {
                            Text(
                                text = if (isBusy) "${downloadProgress[previewingVaultVideo.id]}%" else "Download & Apply",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                // Editor Sub-Tabs: Position | Keycaps & Dim | Keyboard Size
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    EditorControlTab.entries.forEach { tab ->
                        val selected = editorTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) colorScheme.primary else Color.Transparent)
                                .clickable { editorTab = tab }
                                .padding(horizontal = 8.dp, vertical = 7.dp)
                                .testTag("editor_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                when (editorTab) {
                    EditorControlTab.POSITION -> {
                        // Fit Mode Toggle: Smart Fill vs Full Frame
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                Triple(CustomVideoFitMode.SMART_CROP, "Smart Fill (Edge-to-Edge)", Icons.Filled.AspectRatio),
                                Triple(CustomVideoFitMode.FIT_BLUR, "Full Frame (Uncropped)", Icons.Filled.FitScreen),
                            ).forEach { (mode, label, icon) ->
                                val selected = preferences.customVideoFitMode == mode
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable { onCustomVideoFitModeChange(mode) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("fit_mode_${mode.name.lowercase()}"),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        // Quick Position Presets for Portrait & Landscape Videos
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val autoOrientation = previewingMeta?.orientation
                                ?: vaultMetadata.entries.firstOrNull {
                                    it.value.localPath == preferences.customBackgroundPath
                                }?.value?.orientation
                                ?: VideoOrientation.PORTRAIT
                            val autoFraming = WallpaperVaultCatalog.recommendedFraming(autoOrientation)
                            listOf(
                                "Auto-Frame" to {
                                    onApplyFramingPreset(
                                        autoFraming.scale,
                                        autoFraming.offsetX,
                                        autoFraming.offsetY,
                                        autoFraming.fitMode,
                                    )
                                },
                                "Top" to { onCustomBackgroundOffsetYChange(-0.85f) },
                                "Upper (Portrait)" to { onCustomBackgroundOffsetYChange(-0.30f) },
                                "Center" to { onApplyFramingPreset(1.0f, 0f, 0f, preferences.customVideoFitMode) },
                                "Lower" to { onCustomBackgroundOffsetYChange(0.40f) },
                                "Bottom" to { onCustomBackgroundOffsetYChange(0.85f) },
                                "Left" to { onCustomBackgroundOffsetXChange(-0.70f) },
                                "Right" to { onCustomBackgroundOffsetXChange(0.70f) },
                            ).forEach { (label, action) ->
                                val isAutoChip = label == "Auto-Frame"
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isAutoChip) colorScheme.primaryContainer else colorScheme.surfaceVariant)
                                        .border(
                                            1.dp,
                                            if (isAutoChip) colorScheme.primary.copy(alpha = 0.55f) else colorScheme.outline.copy(alpha = 0.3f),
                                            RoundedCornerShape(10.dp),
                                        )
                                        .clickable(onClick = action)
                                        .padding(horizontal = 11.dp, vertical = 7.dp)
                                        .testTag("framing_preset_${label.lowercase().replace(" ", "_").replace("-", "_").replace("(", "").replace(")", "")}"),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isAutoChip) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isAutoChip) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }

                        FramingSliderRow(
                            label = "Zoom",
                            valueText = "${((preferences.customBackgroundScale * 10f).roundToInt() / 10f)}×",
                            value = preferences.customBackgroundScale,
                            valueRange = 1.0f..2.2f,
                            defaultValue = 1.0f,
                            onValueChange = onCustomBackgroundScaleChange,
                            testTag = "slider_bg_zoom",
                        )
                        FramingSliderRow(
                            label = "Horizontal Position (X)",
                            valueText = "${(preferences.customBackgroundOffsetX * 100f).roundToInt()}%",
                            value = preferences.customBackgroundOffsetX,
                            valueRange = -1.0f..1.0f,
                            defaultValue = 0f,
                            onValueChange = onCustomBackgroundOffsetXChange,
                            testTag = "slider_bg_offset_x",
                        )
                        FramingSliderRow(
                            label = "Vertical Position (Y)",
                            valueText = "${(preferences.customBackgroundOffsetY * 100f).roundToInt()}%",
                            value = preferences.customBackgroundOffsetY,
                            valueRange = -1.0f..1.0f,
                            defaultValue = 0f,
                            onValueChange = onCustomBackgroundOffsetYChange,
                            testTag = "slider_bg_offset_y",
                        )
                    }

                    EditorControlTab.LOOK -> {
                        val contrastScore = preferences.customBackgroundDim + preferences.customKeyAlpha * 0.7f
                        val (contrastLabel, contrastBg, contrastFg) = when {
                            contrastScore >= 0.65f -> Triple("Contrast Guard: High Legibility", Color(0x2222C55E), Color(0xFF22C55E))
                            contrastScore >= 0.40f -> Triple("Contrast Guard: Balanced", colorScheme.primaryContainer, colorScheme.onPrimaryContainer)
                            else -> Triple("Contrast Guard: Subtle (Raise Dim for Readability)", Color(0x22F59E0B), Color(0xFFF59E0B))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(contrastBg)
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("wallpaper_contrast_guard_pill"),
                        ) {
                            Text(
                                text = contrastLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = contrastFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        FramingSliderRow(
                            label = "Backdrop Dim",
                            valueText = "${(preferences.customBackgroundDim * 100f).roundToInt()}%",
                            value = preferences.customBackgroundDim,
                            valueRange = 0.0f..0.85f,
                            defaultValue = 0.35f,
                            onValueChange = onCustomBackgroundDimChange,
                            testTag = "slider_wallpaper_dim",
                        )
                        FramingSliderRow(
                            label = "Edge Vignette Shadow",
                            valueText = "${(preferences.customVideoVignette * 100f).roundToInt()}%",
                            value = preferences.customVideoVignette,
                            valueRange = 0.0f..0.75f,
                            defaultValue = 0.25f,
                            onValueChange = onCustomVideoVignetteChange,
                            testTag = "slider_wallpaper_vignette",
                        )
                        FramingSliderRow(
                            label = "Key Box Opacity",
                            valueText = "${(preferences.customKeyAlpha * 100f).roundToInt()}%",
                            value = preferences.customKeyAlpha,
                            valueRange = 0.0f..0.95f,
                            defaultValue = 0.48f,
                            onValueChange = onCustomKeyAlphaChange,
                            testTag = "slider_wallpaper_key_alpha",
                        )
                        FramingSliderRow(
                            label = "Text & Icon Opacity",
                            valueText = "${(preferences.customTextAlpha * 100f).roundToInt()}%",
                            value = preferences.customTextAlpha,
                            valueRange = 0.30f..1.0f,
                            defaultValue = 1.0f,
                            onValueChange = onCustomTextAlphaChange,
                            testTag = "slider_wallpaper_text_alpha",
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onKeyBorderGlowChange(!preferences.keyBorderGlowEnabled) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Keycap Prism Edge Glow",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurface,
                                )
                            }
                            Switch(
                                checked = preferences.keyBorderGlowEnabled,
                                onCheckedChange = onKeyBorderGlowChange,
                                modifier = Modifier.testTag("switch_wallpaper_key_glow"),
                            )
                        }

                        if (activeMediaType == CustomBackgroundType.VIDEO) {
                            val speedRounded = ((preferences.customVideoPlaybackSpeed * 100f).roundToInt() / 100f)
                            FramingSliderRow(
                                label = "Video Playback Speed",
                                valueText = "${speedRounded}×",
                                value = preferences.customVideoPlaybackSpeed,
                                valueRange = 0.5f..1.5f,
                                defaultValue = 1.0f,
                                onValueChange = { raw ->
                                    val snapped = ((raw * 4f).roundToInt() / 4f).coerceIn(0.5f, 1.5f)
                                    onCustomVideoPlaybackSpeedChange(snapped)
                                },
                                testTag = "slider_wallpaper_video_speed",
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onCustomVideoAudioEnabledChange(!preferences.customVideoAudioEnabled) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Video Sound",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorScheme.onSurface,
                                    )
                                }
                                Switch(
                                    checked = preferences.customVideoAudioEnabled,
                                    onCheckedChange = onCustomVideoAudioEnabledChange,
                                    modifier = Modifier.testTag("switch_wallpaper_video_audio"),
                                )
                            }

                            AnimatedVisibility(visible = preferences.customVideoAudioEnabled) {
                                FramingSliderRow(
                                    label = "Video Volume",
                                    valueText = "${(preferences.customVideoVolume * 100f).roundToInt()}%",
                                    value = preferences.customVideoVolume,
                                    valueRange = 0.0f..1.0f,
                                    defaultValue = 0.70f,
                                    onValueChange = onCustomVideoVolumeChange,
                                    testTag = "slider_wallpaper_video_volume",
                                )
                            }
                        }
                    }

                    EditorControlTab.SCREEN -> {
                        val heightPct = (preferences.keyboardHeightScale * 100f).roundToInt()
                        FramingSliderRow(
                            label = "Keyboard Height",
                            valueText = "$heightPct%",
                            value = preferences.keyboardHeightScale,
                            valueRange = 0.80f..1.25f,
                            defaultValue = 1.0f,
                            onValueChange = { raw ->
                                val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.80f, 1.25f)
                                onKeyboardHeightScaleChange(snapped)
                            },
                            testTag = "slider_wallpaper_kb_height",
                        )
                        FramingSliderRow(
                            label = "Bottom Gesture Lift",
                            valueText = "${preferences.keyboardBottomPaddingDp} dp",
                            value = preferences.keyboardBottomPaddingDp.toFloat(),
                            valueRange = 0f..36f,
                            defaultValue = 0f,
                            onValueChange = { raw ->
                                val snapped = ((raw / 2f).roundToInt() * 2).coerceIn(0, 36)
                                onKeyboardBottomPaddingChange(snapped)
                            },
                            testTag = "slider_wallpaper_kb_bottom_pad",
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                Triple(OneHandedMode.OFF, "Full Width", "wallpaper_one_handed_off"),
                                Triple(OneHandedMode.LEFT, "Left Hand", "wallpaper_one_handed_left"),
                                Triple(OneHandedMode.RIGHT, "Right Hand", "wallpaper_one_handed_right"),
                            ).forEach { (mode, label, tag) ->
                                val selected = preferences.oneHandedMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable { onOneHandedModeChange(mode) }
                                        .testTag(tag),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onShowNumberRowChange(!preferences.showNumberRow) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Keyboard,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Top Number Row (1–0)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurface,
                                )
                            }
                            Switch(
                                checked = preferences.showNumberRow,
                                onCheckedChange = onShowNumberRowChange,
                                modifier = Modifier.testTag("switch_wallpaper_number_row"),
                            )
                        }
                    }
                }
            }
        }

        // Video Vault Card (5 Catbox Videos with Live Visual Video Previews)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .testTag("wallpaper_vault_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Wallpaper,
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Wallpaper Video Gallery",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = "${vaultVideos.size} videos • $cachedCount cached offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    IconButton(
                        onClick = onProbeOrientations,
                        enabled = !isProbingOrientations,
                        modifier = Modifier.testTag("probe_orientations_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh video previews",
                            tint = colorScheme.primary,
                        )
                    }
                }

                // Filter Chips (All / Portrait / Landscape / Cached) + Cache All button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VaultFilter.entries.forEach { filter ->
                        val selected = selectedFilter == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { selectedFilter = filter }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("vault_filter_${filter.name.lowercase()}"),
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (cachedCount < vaultVideos.size) {
                        TextButton(
                            onClick = onDownloadAllVaultVideos,
                            modifier = Modifier.testTag("download_all_vault_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cache All")
                        }
                    }
                }

                if (filteredVideos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No videos match this filter yet. Tap Refresh or wait for previews to load.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        filteredVideos.forEach { item ->
                            val meta = vaultMetadata[item.id]
                            val thumbPath = vaultThumbnails[item.id]
                            val progress = downloadProgress[item.id]
                            val errorMsg = vaultErrors[item.id]
                            val isActive = meta?.localPath != null &&
                                preferences.customBackgroundPath == meta.localPath &&
                                preferences.customBackgroundType == CustomBackgroundType.VIDEO
                            val isPreviewingOnKb = previewingVaultVideo?.id == item.id
                            val isPlayingInline = playingCardId == item.id

                            VaultVideoPreviewCard(
                                item = item,
                                metadata = meta,
                                thumbnailPath = thumbPath,
                                progressPct = progress,
                                errorMessage = errorMsg,
                                isActive = isActive,
                                isPreviewingOnKeyboard = isPreviewingOnKb,
                                isPlayingInline = isPlayingInline,
                                isLoadingThumbs = isProbingOrientations && thumbPath == null,
                                onToggleInlinePlay = {
                                    playingCardId = if (playingCardId == item.id) null else item.id
                                },
                                onInlinePlaybackError = {
                                    if (playingCardId == item.id) {
                                        playingCardId = null
                                    }
                                    if (meta?.isCached != true && !downloadProgress.containsKey(item.id)) {
                                        onApplyVaultVideo(item)
                                    }
                                },
                                onPreviewOnKeyboard = {
                                    playingCardId = null
                                    onPreviewVaultVideo(if (isPreviewingOnKb) null else item)
                                },
                                onApply = {
                                    playingCardId = null
                                    onApplyVaultVideo(item)
                                },
                                onDeleteCache = {
                                    if (playingCardId == item.id) playingCardId = null
                                    onDeleteCachedVaultVideo(item)
                                },
                            )
                        }
                    }
                }

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                OutlinedButton(
                    onClick = onOpenStudio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("wallpaper_open_studio_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Studio Themes & Tap Effects")
                }
            }
        }
    }
}

@Composable
private fun KeyboardScreenMockupOverlay(
    preferences: KeyboardPreferences,
    modifier: Modifier = Modifier,
) {
    val widthFraction = if (preferences.oneHandedMode == OneHandedMode.OFF) 1.0f else 0.84f
    val horizontalAlignment = when (preferences.oneHandedMode) {
        OneHandedMode.LEFT -> Alignment.Start
        OneHandedMode.RIGHT -> Alignment.End
        OneHandedMode.OFF -> Alignment.CenterHorizontally
    }
    val keyAlpha = preferences.customKeyAlpha.coerceIn(0.05f, 0.92f)
    val textAlpha = preferences.customTextAlpha.coerceIn(0.30f, 1.0f)
    val keyCorner = (preferences.keyShapeStyle.cornerDp * 0.72f).coerceIn(4f, 14f).dp
    val rowHeight = (21f * preferences.keyboardHeightScale.coerceIn(0.8f, 1.25f)).dp
    val rimColor = if (preferences.keyBorderGlowEnabled) {
        Color(0xFF93C5FD).copy(alpha = 0.45f)
    } else {
        Color.White.copy(alpha = 0.16f)
    }
    val bottomLiftDp = (preferences.keyboardBottomPaddingDp * 0.55f).dp

    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = horizontalAlignment,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(widthFraction)
                .padding(bottom = bottomLiftDp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (preferences.showNumberRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").forEach { digit ->
                        MockupKeycap(
                            label = digit,
                            keyAlpha = keyAlpha * 0.85f,
                            textAlpha = textAlpha * 0.85f,
                            corner = keyCorner,
                            rimColor = rimColor,
                            modifier = Modifier
                                .weight(1f)
                                .height(16.dp),
                        )
                    }
                }
            }

            // Row 1: Q W E R T Y U I O P
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P").forEach { letter ->
                    MockupKeycap(
                        label = letter,
                        keyAlpha = keyAlpha,
                        textAlpha = textAlpha,
                        corner = keyCorner,
                        rimColor = rimColor,
                        modifier = Modifier
                            .weight(1f)
                            .height(rowHeight),
                    )
                }
            }

            // Row 2: A S D F G H J K L
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").forEach { letter ->
                    MockupKeycap(
                        label = letter,
                        keyAlpha = keyAlpha,
                        textAlpha = textAlpha,
                        corner = keyCorner,
                        rimColor = rimColor,
                        modifier = Modifier
                            .weight(1f)
                            .height(rowHeight),
                    )
                }
            }

            // Row 3: Shift + Z X C V B N M + Backspace
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                MockupKeycap(
                    label = "⇧",
                    keyAlpha = (keyAlpha + 0.1f).coerceAtMost(0.95f),
                    textAlpha = textAlpha,
                    corner = keyCorner,
                    rimColor = rimColor,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(rowHeight),
                )
                listOf("Z", "X", "C", "V", "B", "N", "M").forEach { letter ->
                    MockupKeycap(
                        label = letter,
                        keyAlpha = keyAlpha,
                        textAlpha = textAlpha,
                        corner = keyCorner,
                        rimColor = rimColor,
                        modifier = Modifier
                            .weight(1f)
                            .height(rowHeight),
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .height(rowHeight)
                        .clip(RoundedCornerShape(keyCorner))
                        .background(Color(0xFF0F172A).copy(alpha = (keyAlpha + 0.1f).coerceAtMost(0.95f)))
                        .border(0.7.dp, rimColor, RoundedCornerShape(keyCorner)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = textAlpha),
                        modifier = Modifier.size(11.dp),
                    )
                }
            }

            // Row 4: ?123 , Space . Enter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                MockupKeycap(
                    label = "?123",
                    keyAlpha = (keyAlpha + 0.1f).coerceAtMost(0.95f),
                    textAlpha = textAlpha,
                    corner = keyCorner,
                    rimColor = rimColor,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(rowHeight),
                )
                MockupKeycap(
                    label = ",",
                    keyAlpha = keyAlpha,
                    textAlpha = textAlpha,
                    corner = keyCorner,
                    rimColor = rimColor,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(rowHeight),
                )
                MockupKeycap(
                    label = "English (US)",
                    keyAlpha = keyAlpha,
                    textAlpha = textAlpha * 0.78f,
                    corner = keyCorner,
                    rimColor = rimColor,
                    modifier = Modifier
                        .weight(3.8f)
                        .height(rowHeight),
                )
                MockupKeycap(
                    label = ".",
                    keyAlpha = keyAlpha,
                    textAlpha = textAlpha,
                    corner = keyCorner,
                    rimColor = rimColor,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(rowHeight),
                )
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .height(rowHeight)
                        .clip(RoundedCornerShape(keyCorner))
                        .background(Color(0xFF38BDF8).copy(alpha = (keyAlpha + 0.25f).coerceAtMost(0.95f)))
                        .border(0.7.dp, rimColor, RoundedCornerShape(keyCorner)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardReturn,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = textAlpha),
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MockupKeycap(
    label: String,
    keyAlpha: Float,
    textAlpha: Float,
    corner: androidx.compose.ui.unit.Dp,
    rimColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(Color(0xFF0F172A).copy(alpha = keyAlpha))
            .border(0.7.dp, rimColor, RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = if (label.length > 2) 8.5.sp else 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = textAlpha),
            maxLines = 1,
        )
    }
}

@Composable
private fun VaultVideoPreviewCard(
    item: VaultVideoItem,
    metadata: VaultVideoMetadata?,
    thumbnailPath: String?,
    progressPct: Int?,
    errorMessage: String?,
    isActive: Boolean,
    isPreviewingOnKeyboard: Boolean,
    isPlayingInline: Boolean,
    isLoadingThumbs: Boolean,
    onToggleInlinePlay: () -> Unit,
    onInlinePlaybackError: () -> Unit,
    onPreviewOnKeyboard: () -> Unit,
    onApply: () -> Unit,
    onDeleteCache: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val orientation = metadata?.orientation ?: VideoOrientation.UNKNOWN
    val orientationIcon = when (orientation) {
        VideoOrientation.PORTRAIT -> Icons.Filled.StayCurrentPortrait
        VideoOrientation.LANDSCAPE -> Icons.Filled.StayCurrentLandscape
        else -> Icons.Filled.VideoLibrary
    }

    val thumbBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = thumbnailPath) {
        value = if (thumbnailPath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(thumbnailPath)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
                }.getOrNull()
            }
        }
    }

    val videoPlaySource = metadata?.localPath?.takeIf { File(it).exists() } ?: item.url

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                when {
                    isActive -> colorScheme.primaryContainer.copy(alpha = 0.70f)
                    isPreviewingOnKeyboard -> colorScheme.secondaryContainer.copy(alpha = 0.60f)
                    else -> colorScheme.surfaceVariant.copy(alpha = 0.78f)
                }
            )
            .border(
                width = if (isActive || isPreviewingOnKeyboard) 1.6.dp else 1.dp,
                color = if (isActive || isPreviewingOnKeyboard) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp),
            )
            .padding(12.dp)
            .testTag("vault_card_${item.id}"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Real Video Thumbnail / Inline Live Stream Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                    )
                )
                .clickable(onClick = onToggleInlinePlay)
                .testTag("vault_video_stage_${item.id}"),
        ) {
            if (isPlayingInline) {
                CustomMediaBackdrop(
                    mediaPath = videoPlaySource,
                    mediaType = CustomBackgroundType.VIDEO,
                    dimAlpha = 0.08f,
                    videoVolume = 0.5f,
                    scale = 1.0f,
                    offsetX = 0f,
                    offsetY = if (orientation == VideoOrientation.PORTRAIT) -0.18f else 0f,
                    videoFitMode = CustomVideoFitMode.SMART_CROP,
                    posterPath = thumbnailPath,
                    onPlaybackError = onInlinePlaybackError,
                    modifier = Modifier.matchParentSize(),
                )
            } else if (thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap!!,
                    contentDescription = "${item.title} preview",
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0f, -0.25f),
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isLoadingThumbs) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                    } else {
                        Icon(
                            imageVector = orientationIcon,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Text(
                        text = if (isLoadingThumbs) "Loading preview…" else "Tap to Watch Video",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
            }

            // Orientation + Resolution Badge (top-left)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (orientation != VideoOrientation.UNKNOWN) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xB8080E1C))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = orientationIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = orientation.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
                if (metadata != null && metadata.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xB8080E1C))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = metadata.durationLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }

            // Play / Pause Floating Button (bottom-right of thumbnail)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC0A1124))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .clickable(onClick = onToggleInlinePlay)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("vault_play_${item.id}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (isPlayingInline) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlayingInline) "Pause video" else "Watch video",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (isPlayingInline) "Pause" else "Watch",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }

        // Video Title + Active Badge + Delete Cache Icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isActive) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colorScheme.primary.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Active",
                                tint = colorScheme.primary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "Active",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
                Text(
                    text = when {
                        metadata?.isCached == true -> "${metadata.aspectRatioLabel} • Offline cached"
                        metadata != null && metadata.width > 0 -> "${metadata.aspectRatioLabel} • ${orientation.label} clip"
                        else -> item.subtitle
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (metadata?.isCached == true) {
                IconButton(
                    onClick = onDeleteCache,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("vault_delete_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove cached video",
                        tint = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.error,
            )
        }

        // Action Row: Clean 2-button horizontal layout (never wraps letters vertically)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onPreviewOnKeyboard,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 46.dp)
                    .testTag("vault_preview_keyboard_${item.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPreviewingOnKeyboard) "Stop" else "Try Fit",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (progressPct != null) {
                FilledTonalButton(
                    onClick = {},
                    enabled = false,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .testTag("vault_downloading_${item.id}"),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$progressPct%",
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            } else if (isActive) {
                FilledTonalButton(
                    onClick = onApply,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .testTag("vault_apply_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CenterFocusStrong,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Auto Frame",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else if (metadata?.isCached == true) {
                Button(
                    onClick = onApply,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .testTag("vault_apply_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DownloadDone,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Apply",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Button(
                    onClick = onApply,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .testTag("vault_apply_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (errorMessage != null) "Retry" else "Download & Apply",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun FramingSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    defaultValue: Float,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isModified = kotlin.math.abs(value - defaultValue) > 0.02f
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary,
                )
                if (isModified) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = "Reset $label",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .clickable { onValueChange(defaultValue) },
                    )
                }
            }
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}
