package com.example.ui.companion

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomBackgroundType
import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
import kotlin.math.roundToInt

@Composable
fun SetupHomeTab(
    imeStatus: ImeActivationStatus,
    sandboxText: String,
    preferences: KeyboardPreferences = KeyboardPreferences(),
    learnedWordsCount: Int = 0,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
    onSandboxTextChange: (String) -> Unit,
    onClearSandbox: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenWallpaper: () -> Unit = {},
    onToggleHaptic: (Boolean) -> Unit = {},
    onToggleKeySound: (Boolean) -> Unit = {},
    onToggleIncognito: () -> Unit = {},
    onUltraLowLagModeChange: (Boolean) -> Unit = {},
    onCleanTempCache: ((Long) -> Unit) -> Unit = { it(0L) },
    onReplayWelcome: () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LunaHeaderCard(
            imeStatus = imeStatus,
            preferences = preferences,
            onOpenStudio = onOpenStudio,
            onOpenWallpaper = onOpenWallpaper,
            onReplayWelcome = onReplayWelcome,
        )

        QuickControlsCard(
            preferences = preferences,
            onOpenWallpaper = onOpenWallpaper,
            onToggleHaptic = onToggleHaptic,
            onToggleKeySound = onToggleKeySound,
            onToggleIncognito = onToggleIncognito,
        )

        UltraPerformanceDiagnosticCard(
            preferences = preferences,
            learnedWordsCount = learnedWordsCount,
            onUltraLowLagModeChange = onUltraLowLagModeChange,
            onCleanTempCache = onCleanTempCache,
        )

        ActivationStepperCard(
            imeStatus = imeStatus,
            onOpenImeSettings = onOpenImeSettings,
            onShowImePicker = onShowImePicker,
        )

        LiveSandboxCard(
            sandboxText = sandboxText,
            onSandboxTextChange = onSandboxTextChange,
            onClearSandbox = onClearSandbox,
        )
    }
}

@Composable
private fun LunaHeaderCard(
    imeStatus: ImeActivationStatus,
    preferences: KeyboardPreferences,
    onOpenStudio: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onReplayWelcome: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusText = when {
        imeStatus.isEnabled && imeStatus.isSelectedAsDefault -> stringResource(R.string.status_ready)
        imeStatus.isEnabled -> stringResource(R.string.status_enabled_only)
        else -> stringResource(R.string.status_not_enabled)
    }
    val statusDotColor = when {
        imeStatus.isEnabled && imeStatus.isSelectedAsDefault -> Color(0xFF22C55E)
        imeStatus.isEnabled -> colorScheme.primary
        else -> Color(0xFFF59E0B)
    }
    val activeLookSummary = remember(
        preferences.customBackgroundType,
        preferences.customBackgroundPath,
        preferences.themeMode,
        preferences.animationTargetFps,
    ) {
        val themeLabel = formatThemeLabel(preferences.themeMode)
        when (preferences.customBackgroundType) {
            CustomBackgroundType.VIDEO -> "Video Wallpaper • ${preferences.animationTargetFps}fps"
            CustomBackgroundType.IMAGE -> "Photo Backdrop • $themeLabel"
            CustomBackgroundType.NONE -> "$themeLabel • ${preferences.animationTargetFps}fps"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colorScheme.primary.copy(alpha = 0.14f),
                            Color.Transparent,
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colorScheme.primary.copy(alpha = 0.45f),
                            colorScheme.outline.copy(alpha = 0.40f),
                        )
                    ),
                    shape = RoundedCornerShape(22.dp),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.luna_v2_app_icon_1796290636815),
                        contentDescription = stringResource(R.string.cd_app_icon),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = 1.6.dp,
                                color = colorScheme.primary.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(18.dp),
                            ),
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colorScheme.primary.copy(alpha = 0.18f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "v2.2",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary,
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )

                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colorScheme.surfaceVariant)
                                .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(statusDotColor),
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.onSurface,
                            )
                        }
                    }

                    IconButton(
                        onClick = onReplayWelcome,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant.copy(alpha = 0.85f))
                            .testTag("home_replay_welcome_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Replay welcome animation",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Active Look & Quick Navigation Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.72f))
                        .border(1.dp, colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "ACTIVE LOOK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            color = colorScheme.primary,
                        )
                        Text(
                            text = activeLookSummary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colorScheme.surface)
                                .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(11.dp))
                                .clickable(onClick = onOpenWallpaper)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("hero_wallpaper_shortcut"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Wallpaper,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Wallpaper",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colorScheme.onSurface,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colorScheme.primaryContainer)
                                .border(1.dp, colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(11.dp))
                                .clickable(onClick = onOpenStudio)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("hero_studio_shortcut"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Palette,
                                    contentDescription = null,
                                    tint = colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Studio",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }

                // Compact Stats Trio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatMiniTile(
                        value = "${preferences.totalWordsTyped}",
                        label = "Words Typed",
                        modifier = Modifier.weight(1f),
                    )
                    StatMiniTile(
                        value = "${preferences.textShortcuts.size}",
                        label = "Shortcuts",
                        modifier = Modifier.weight(1f),
                    )
                    StatMiniTile(
                        value = "${preferences.customWords.size}",
                        label = "Custom Words",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colorScheme.surfaceVariant.copy(alpha = 0.72f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickControlsCard(
    preferences: KeyboardPreferences,
    onOpenWallpaper: () -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleKeySound: (Boolean) -> Unit,
    onToggleIncognito: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_quick_controls_card"),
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
            Text(
                text = "Quick Controls",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickControlTile(
                    icon = Icons.Filled.Wallpaper,
                    title = "Video Vault",
                    subtitle = "5 HD Clips • Fit",
                    active = preferences.customBackgroundType == CustomBackgroundType.VIDEO,
                    onClick = onOpenWallpaper,
                    testTag = "home_quick_wallpaper",
                    modifier = Modifier.weight(1f),
                )
                QuickControlTile(
                    icon = Icons.Filled.Vibration,
                    title = "Haptics",
                    subtitle = if (preferences.hapticEnabled) "ON • Crisp" else "OFF",
                    active = preferences.hapticEnabled,
                    onClick = { onToggleHaptic(!preferences.hapticEnabled) },
                    testTag = "home_toggle_haptic",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickControlTile(
                    icon = if (preferences.keySoundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    title = "Key Sounds",
                    subtitle = if (preferences.keySoundEnabled) "ON • ${preferences.keySoundProfile.label}" else "OFF",
                    active = preferences.keySoundEnabled,
                    onClick = { onToggleKeySound(!preferences.keySoundEnabled) },
                    testTag = "home_toggle_sound",
                    modifier = Modifier.weight(1f),
                )
                QuickControlTile(
                    icon = Icons.Filled.Security,
                    title = "Incognito",
                    subtitle = if (preferences.incognitoMode) "Private ON" else "Standard",
                    active = preferences.incognitoMode,
                    onClick = onToggleIncognito,
                    testTag = "home_toggle_incognito",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun QuickControlTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (active) colorScheme.primaryContainer.copy(alpha = 0.72f)
                else colorScheme.surfaceVariant.copy(alpha = 0.72f)
            )
            .border(
                width = if (active) 1.4.dp else 1.dp,
                color = if (active) colorScheme.primary.copy(alpha = 0.65f) else colorScheme.outline.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    if (active) colorScheme.primary else colorScheme.surface
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (active) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UltraPerformanceDiagnosticCard(
    preferences: KeyboardPreferences,
    learnedWordsCount: Int,
    onUltraLowLagModeChange: (Boolean) -> Unit,
    onCleanTempCache: ((Long) -> Unit) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var cacheFeedback by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_ultra_perf_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = colorScheme.primary,
                    )
                    Text(
                        text = "Ultra Engine & Cache",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (preferences.ultraLowLagMode) Color(0x2222C55E) else colorScheme.primaryContainer
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = if (preferences.ultraLowLagMode) "Zero-Lag" else "${preferences.animationTargetFps}fps",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (preferences.ultraLowLagMode) Color(0xFF22C55E) else colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "$learnedWordsCount learned",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .clickable { onUltraLowLagModeChange(!preferences.ultraLowLagMode) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "Zero-Lag Turbo Mode",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "Disables heavy shaders & crossfades for instant key response",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = preferences.ultraLowLagMode,
                    onCheckedChange = onUltraLowLagModeChange,
                    modifier = Modifier.testTag("home_zero_lag_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        onCleanTempCache { bytes ->
                            val kb = (bytes / 1024L).coerceAtLeast(0L)
                            cacheFeedback = if (kb >= 1024L) {
                                "Cleaned ${kb / 1024L} MB temp & GIF cache"
                            } else {
                                "Cleaned $kb KB temp & GIF cache"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("home_clean_cache_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CleaningServices,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = cacheFeedback ?: "Clean Temp & GIF Cache",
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
private fun ActivationStepperCard(
    imeStatus: ImeActivationStatus,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val completedSteps = (if (imeStatus.isEnabled) 1 else 0) +
        (if (imeStatus.isSelectedAsDefault) 1 else 0)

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Keyboard,
                        contentDescription = null,
                        tint = colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.setup_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (completedSteps == 2) Color(0x2222C55E) else colorScheme.primaryContainer
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = if (completedSteps == 2) "2/2 Ready" else "$completedSteps/2 Done",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (completedSteps == 2) Color(0xFF22C55E) else colorScheme.onPrimaryContainer,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { completedSteps / 2f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = if (completedSteps == 2) Color(0xFF22C55E) else colorScheme.primary,
                trackColor = colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
            )

            StepTile(
                stepNumber = "01",
                title = stringResource(R.string.setup_step_1_title),
                description = stringResource(R.string.setup_step_1_desc),
                actionLabel = if (imeStatus.isEnabled) {
                    stringResource(R.string.setup_step_1_done)
                } else {
                    stringResource(R.string.setup_step_1_action)
                },
                isCompleted = imeStatus.isEnabled,
                onClick = onOpenImeSettings,
                testTag = "enable_keyboard_button",
            )

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.3f))

            StepTile(
                stepNumber = "02",
                title = stringResource(R.string.setup_step_2_title),
                description = stringResource(R.string.setup_step_2_desc),
                actionLabel = if (imeStatus.isSelectedAsDefault) {
                    stringResource(R.string.setup_step_2_done)
                } else {
                    stringResource(R.string.setup_step_2_action)
                },
                isCompleted = imeStatus.isSelectedAsDefault,
                onClick = onShowImePicker,
                testTag = "select_keyboard_button",
            )
        }
    }
}

@Composable
private fun StepTile(
    stepNumber: String,
    title: String,
    description: String,
    actionLabel: String,
    isCompleted: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    if (isCompleted) Color(0x2222C55E) else colorScheme.primaryContainer
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF22C55E),
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Text(
                    text = stepNumber,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimaryContainer,
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        if (isCompleted) {
            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag),
            ) {
                Text(actionLabel)
            }
        } else {
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag),
            ) {
                Text(actionLabel)
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun LiveSandboxCard(
    sandboxText: String,
    onSandboxTextChange: (String) -> Unit,
    onClearSandbox: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val wordCount = sandboxText.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
    val charCount = sandboxText.length
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var sessionStartMs by remember { mutableLongStateOf(0L) }
    var wpm by remember { mutableIntStateOf(0) }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("Delete text?") },
            text = { Text("Are you sure you want to delete all text in the test box?") },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_clear_sandbox_button"),
                ) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirmDialog = false
                        sessionStartMs = 0L
                        wpm = 0
                        onClearSandbox()
                    },
                    modifier = Modifier.testTag("confirm_clear_sandbox_button"),
                ) {
                    Text("Delete", color = colorScheme.error)
                }
            },
        )
    }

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextFields,
                        contentDescription = null,
                        tint = colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.sandbox_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colorScheme.primaryContainer)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                            .testTag("sandbox_wpm_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = null,
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "$wpm WPM",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onPrimaryContainer,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "$wordCount w • $charCount ch",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    if (sandboxText.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearConfirmDialog = true },
                            modifier = Modifier.testTag("clear_sandbox_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = stringResource(R.string.sandbox_clear),
                                tint = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = sandboxText,
                onValueChange = { updated ->
                    val now = System.currentTimeMillis()
                    if (updated.isEmpty()) {
                        sessionStartMs = 0L
                        wpm = 0
                    } else {
                        if (sessionStartMs == 0L) sessionStartMs = now
                        val elapsedMin = ((now - sessionStartMs).coerceAtLeast(1500L)) / 60_000f
                        val estWords = updated.length / 5f
                        wpm = (estWords / elapsedMin).roundToInt().coerceIn(0, 260)
                    }
                    onSandboxTextChange(updated)
                },
                placeholder = {
                    Text(
                        text = stringResource(R.string.sandbox_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.6f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("test_typing_field"),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "Try: helo wrld" to "helo wrld ",
                    "Try: 25*4=" to "25*4=",
                    "✨ Luna v2.2" to "Luna v2.2 Ultra is fast! ✨ ",
                ).forEach { (chipLabel, sampleInsert) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colorScheme.primaryContainer.copy(alpha = 0.55f))
                            .border(1.dp, colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .clickable {
                                val now = System.currentTimeMillis()
                                if (sessionStartMs == 0L) sessionStartMs = now
                                onSandboxTextChange(sandboxText + sampleInsert)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = chipLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onPrimaryContainer,
                        )
                    }
                }
                listOf(
                    "Slide Spacebar ◄►",
                    "Long-press E / .",
                ).forEach { hint ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun formatThemeLabel(mode: LunaThemeMode): String = when (mode) {
    LunaThemeMode.AUTO -> "Auto"
    LunaThemeMode.DARK -> "Dark"
    LunaThemeMode.LIGHT -> "Light"
    LunaThemeMode.STARLIGHT_PRISM -> "Starlight Prism"
    LunaThemeMode.FROST_GLACIER -> "Frost Glacier"
    LunaThemeMode.SUNSET_VAPOR -> "Sunset Vapor"
    LunaThemeMode.MIDNIGHT_GALAXY -> "Midnight Galaxy"
    LunaThemeMode.AURORA -> "Aurora"
    LunaThemeMode.NEBULA -> "Nebula"
    LunaThemeMode.OCEAN -> "Ocean"
    LunaThemeMode.SAKURA -> "Sakura"
    LunaThemeMode.CYBER_NEON -> "Cyber Neon"
    LunaThemeMode.GOLDEN_ECLIPSE -> "Golden Eclipse"
    LunaThemeMode.CRIMSON_VELVET -> "Crimson Velvet"
    LunaThemeMode.EMERALD_MIST -> "Emerald Mist"
    LunaThemeMode.OBSIDIAN_GOLD -> "Obsidian Gold"
    LunaThemeMode.QUANTUM_PRISM -> "Quantum Prism"
}
