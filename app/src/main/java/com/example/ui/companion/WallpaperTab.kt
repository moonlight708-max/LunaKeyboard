package com.example.ui.companion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.VideoLibrary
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomBackgroundType
import com.example.data.CustomVideoFitMode
import com.example.data.KeyboardPreferences
import com.example.data.VaultVideoItem
import com.example.data.VaultVideoMetadata
import com.example.data.VideoOrientation
import com.example.data.WallpaperVaultCatalog
import com.example.ui.theme.CustomMediaBackdrop
import kotlin.math.roundToInt

private enum class VaultFilter(val label: String) {
    ALL("All"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
    CACHED("Cached"),
}

@Composable
fun WallpaperTab(
    preferences: KeyboardPreferences,
    vaultVideos: List<VaultVideoItem> = WallpaperVaultCatalog.builtInVideos,
    vaultMetadata: Map<String, VaultVideoMetadata> = emptyMap(),
    downloadProgress: Map<String, Int> = emptyMap(),
    vaultErrors: Map<String, String> = emptyMap(),
    isProbingOrientations: Boolean = false,
    onApplyVaultVideo: (VaultVideoItem) -> Unit = {},
    onDownloadAllVaultVideos: () -> Unit = {},
    onProbeOrientations: () -> Unit = {},
    onDeleteCachedVaultVideo: (VaultVideoItem) -> Unit = {},
    onAddCustomVaultUrl: (String, String, (String) -> Unit) -> Unit = { _, _, _ -> },
    onClearCustomBackground: () -> Unit = {},
    onCustomBackgroundScaleChange: (Float) -> Unit = {},
    onCustomBackgroundOffsetXChange: (Float) -> Unit = {},
    onCustomBackgroundOffsetYChange: (Float) -> Unit = {},
    onCustomVideoFitModeChange: (CustomVideoFitMode) -> Unit = {},
    onApplyFramingPreset: (Float, Float, Float, CustomVideoFitMode) -> Unit = { _, _, _, _ -> },
    onCustomBackgroundDimChange: (Float) -> Unit = {},
    onCustomVideoAudioEnabledChange: (Boolean) -> Unit = {},
    onOpenStudio: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var selectedFilter by remember { mutableStateOf(VaultFilter.ALL) }
    var showAddUrlForm by remember { mutableStateOf(false) }
    var customUrlInput by remember { mutableStateOf("") }
    var customTitleInput by remember { mutableStateOf("") }
    var customUrlError by remember { mutableStateOf<String?>(null) }

    val hasActiveMedia = preferences.customBackgroundType != CustomBackgroundType.NONE &&
        preferences.customBackgroundPath.isNotBlank()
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
        // Live Backdrop Framing & Position Studio Card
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
                                text = "Backdrop Position & Fit",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = if (hasActiveMedia) {
                                    "Drag preview or tune sliders to frame portrait & landscape clips"
                                } else {
                                    "Apply any video below to adjust crop, zoom & X/Y position"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (hasActiveMedia) {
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

                if (hasActiveMedia) {
                    val latestScale by rememberUpdatedState(preferences.customBackgroundScale)
                    val latestOffsetX by rememberUpdatedState(preferences.customBackgroundOffsetX)
                    val latestOffsetY by rememberUpdatedState(preferences.customBackgroundOffsetY)

                    // Interactive Draggable Keyboard-Proportion Framing Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.5.dp, colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .pointerInput(preferences.customBackgroundPath) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val w = size.width.coerceAtLeast(1)
                                    val h = size.height.coerceAtLeast(1)
                                    val nextX = (latestOffsetX - (dragAmount.x / (w * 0.45f))).coerceIn(-1f, 1f)
                                    val nextY = (latestOffsetY - (dragAmount.y / (h * 0.45f))).coerceIn(-1f, 1f)
                                    onCustomBackgroundOffsetXChange(nextX)
                                    onCustomBackgroundOffsetYChange(nextY)
                                }
                            }
                            .testTag("wallpaper_framing_preview"),
                    ) {
                        CustomMediaBackdrop(
                            mediaPath = preferences.customBackgroundPath,
                            mediaType = preferences.customBackgroundType,
                            dimAlpha = preferences.customBackgroundDim,
                            videoVolume = 0f,
                            scale = latestScale,
                            offsetX = latestOffsetX,
                            offsetY = latestOffsetY,
                            videoFitMode = preferences.customVideoFitMode,
                            modifier = Modifier.matchParentSize(),
                        )

                        // Translucent keycap grid guide showing exact keyboard placement
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            listOf(10, 9, 7).forEach { keyCount ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    repeat(keyCount) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(22.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    Color.White.copy(
                                                        alpha = (preferences.customKeyAlpha * 0.34f).coerceIn(0.06f, 0.30f)
                                                    )
                                                )
                                                .border(
                                                    0.5.dp,
                                                    Color.White.copy(alpha = 0.25f),
                                                    RoundedCornerShape(6.dp),
                                                ),
                                        )
                                    }
                                }
                            }
                        }

                        // Drag badge & audio quick toggle
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xAA0A1020))
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.OpenWith,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "Drag to position",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                    )
                                }
                            }
                            if (preferences.customBackgroundType == CustomBackgroundType.VIDEO) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xAA0A1020))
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

                    // Fit Mode Toggle: Smart Fill vs Full Frame (Ambient Blur)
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
                        listOf(
                            "Top" to { onCustomBackgroundOffsetYChange(-0.85f) },
                            "Upper (Portrait)" to { onCustomBackgroundOffsetYChange(-0.35f) },
                            "Center" to { onApplyFramingPreset(1.0f, 0f, 0f, preferences.customVideoFitMode) },
                            "Lower" to { onCustomBackgroundOffsetYChange(0.40f) },
                            "Bottom" to { onCustomBackgroundOffsetYChange(0.85f) },
                            "Left" to { onCustomBackgroundOffsetXChange(-0.70f) },
                            "Right" to { onCustomBackgroundOffsetXChange(0.70f) },
                        ).forEach { (label, action) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colorScheme.surfaceVariant)
                                    .border(1.dp, colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                    .clickable(onClick = action)
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                                    .testTag("framing_preset_${label.lowercase().replace(" ", "_").replace("(", "").replace(")", "")}"),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Zoom, X, Y, Dim Sliders
                    FramingSliderRow(
                        label = "Zoom",
                        valueText = "${((preferences.customBackgroundScale * 10f).roundToInt() / 10f)}×",
                        value = preferences.customBackgroundScale,
                        valueRange = 1.0f..2.2f,
                        onValueChange = onCustomBackgroundScaleChange,
                        testTag = "slider_bg_zoom",
                    )
                    FramingSliderRow(
                        label = "Horizontal Position (X)",
                        valueText = "${(preferences.customBackgroundOffsetX * 100f).roundToInt()}%",
                        value = preferences.customBackgroundOffsetX,
                        valueRange = -1.0f..1.0f,
                        onValueChange = onCustomBackgroundOffsetXChange,
                        testTag = "slider_bg_offset_x",
                    )
                    FramingSliderRow(
                        label = "Vertical Position (Y)",
                        valueText = "${(preferences.customBackgroundOffsetY * 100f).roundToInt()}%",
                        value = preferences.customBackgroundOffsetY,
                        valueRange = -1.0f..1.0f,
                        onValueChange = onCustomBackgroundOffsetYChange,
                        testTag = "slider_bg_offset_y",
                    )
                    FramingSliderRow(
                        label = "Backdrop Dim",
                        valueText = "${(preferences.customBackgroundDim * 100f).roundToInt()}%",
                        value = preferences.customBackgroundDim,
                        valueRange = 0.0f..0.85f,
                        onValueChange = onCustomBackgroundDimChange,
                        testTag = "slider_wallpaper_dim",
                    )
                }
            }
        }

        // Video Vault Card (5 Catbox Videos + Custom Link Importer)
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
                                text = "Wallpaper Video Vault",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = "${vaultVideos.size} clips • $cachedCount cached offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onProbeOrientations,
                            enabled = !isProbingOrientations,
                            modifier = Modifier.testTag("probe_orientations_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Detect portrait or landscape",
                                tint = colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { showAddUrlForm = !showAddUrlForm },
                            modifier = Modifier.testTag("toggle_add_video_url_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddLink,
                                contentDescription = "Add custom MP4 link",
                                tint = colorScheme.primary,
                            )
                        }
                    }
                }

                // Custom Video URL Importer (v2.1.0 Feature)
                AnimatedVisibility(visible = showAddUrlForm) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Add Direct MP4 Video Link",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                        )
                        OutlinedTextField(
                            value = customTitleInput,
                            onValueChange = { customTitleInput = it },
                            label = { Text("Title (optional)") },
                            placeholder = { Text("Anime Loop") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_video_title_input"),
                        )
                        OutlinedTextField(
                            value = customUrlInput,
                            onValueChange = {
                                customUrlInput = it
                                customUrlError = null
                            },
                            label = { Text("Direct .mp4 URL") },
                            placeholder = { Text("https://files.catbox.moe/...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_video_url_input"),
                        )
                        if (customUrlError != null) {
                            Text(
                                text = customUrlError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.error,
                            )
                        }
                        Button(
                            onClick = {
                                onAddCustomVaultUrl(customTitleInput, customUrlInput) { err ->
                                    customUrlError = err
                                }
                                if (WallpaperVaultCatalog.validateCustomVideoUrl(customUrlInput) != null) {
                                    customTitleInput = ""
                                    customUrlInput = ""
                                    showAddUrlForm = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("add_custom_video_url_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download & Apply Video")
                        }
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
                            text = "No videos match this filter yet. Tap Refresh or Download a clip to detect its Portrait / Landscape layout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredVideos.forEach { item ->
                            val meta = vaultMetadata[item.id]
                            val progress = downloadProgress[item.id]
                            val errorMsg = vaultErrors[item.id]
                            val isActive = meta?.localPath != null &&
                                preferences.customBackgroundPath == meta.localPath &&
                                preferences.customBackgroundType == CustomBackgroundType.VIDEO

                            VaultVideoRowCard(
                                item = item,
                                metadata = meta,
                                progressPct = progress,
                                errorMessage = errorMsg,
                                isActive = isActive,
                                onApply = { onApplyVaultVideo(item) },
                                onDeleteCache = { onDeleteCachedVaultVideo(item) },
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
                    Text("Open Studio Theme & Key Opacity")
                }
            }
        }
    }
}

@Composable
private fun VaultVideoRowCard(
    item: VaultVideoItem,
    metadata: VaultVideoMetadata?,
    progressPct: Int?,
    errorMessage: String?,
    isActive: Boolean,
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
    val framingHint = when (orientation) {
        VideoOrientation.PORTRAIT -> "Vertical clip • Auto-frames upper subject"
        VideoOrientation.LANDSCAPE -> "Widescreen clip • Full-width keyboard fit"
        VideoOrientation.SQUARE -> "Square clip • Balanced center framing"
        VideoOrientation.UNKNOWN -> "Auto-detects Portrait or Landscape on cache"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isActive) colorScheme.primaryContainer.copy(alpha = 0.72f) else colorScheme.surfaceVariant.copy(alpha = 0.78f)
            )
            .border(
                width = if (isActive) 1.6.dp else 1.dp,
                color = if (isActive) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp),
            )
            .padding(14.dp)
            .testTag("vault_card_${item.id}"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isActive) colorScheme.primary else colorScheme.surface
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = orientationIcon,
                    contentDescription = null,
                    tint = if (isActive) colorScheme.onPrimary else colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }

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
                    if (orientation != VideoOrientation.UNKNOWN) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colorScheme.primary.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = orientation.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                            )
                        }
                    }
                }
                Text(
                    text = if (metadata?.isCached == true) {
                        "${metadata.aspectRatioLabel} • ${metadata.durationLabel} • Offline ready"
                    } else {
                        framingHint
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.error,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (progressPct != null) {
                FilledTonalButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("vault_downloading_${item.id}"),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Downloading $progressPct%")
                }
            } else if (isActive) {
                FilledTonalButton(
                    onClick = onApply,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("vault_apply_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CenterFocusStrong,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Re-center Smart Frame")
                }
            } else if (metadata?.isCached == true) {
                Button(
                    onClick = onApply,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("vault_apply_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DownloadDone,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply Wallpaper")
                }
            } else {
                Button(
                    onClick = onApply,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("vault_apply_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (errorMessage != null) "Retry & Apply" else "Download & Apply")
                }
            }

            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Active",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            if (metadata?.isCached == true || item.isUserAdded) {
                IconButton(
                    onClick = onDeleteCache,
                    modifier = Modifier
                        .size(48.dp)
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
    }
}

@Composable
private fun FramingSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    val colorScheme = MaterialTheme.colorScheme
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
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
            )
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
