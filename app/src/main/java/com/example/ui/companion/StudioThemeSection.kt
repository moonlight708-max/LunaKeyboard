package com.example.ui.companion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomBackgroundType
import com.example.data.LunaThemeMode
import com.example.ui.theme.AnimatedThemeBackdrop
import com.example.ui.theme.rememberFrameClockSeconds
import kotlin.math.roundToInt

@Composable
fun StudioAppearanceCard(
    selectedTheme: LunaThemeMode,
    targetFps: Int = 90,
    customBackgroundType: CustomBackgroundType = CustomBackgroundType.NONE,
    customBackgroundDim: Float = 0.42f,
    customKeyAlpha: Float = 0.78f,
    onThemeModeChange: (LunaThemeMode) -> Unit,
    onTargetFpsChange: (Int) -> Unit = {},
    onPickCustomBackground: () -> Unit = {},
    onClearCustomBackground: () -> Unit = {},
    onCustomBackgroundDimChange: (Float) -> Unit = {},
    onCustomKeyAlphaChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val sharedSwatchTime = rememberFrameClockSeconds(active = true, targetFps = targetFps)
    val hasCustomBg = customBackgroundType != CustomBackgroundType.NONE

    Card(
        modifier = modifier.fillMaxWidth(),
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = null,
                    tint = colorScheme.primary,
                )
                Column {
                    Text(
                        text = "Luna Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "Choose classic clarity, 90fps motion, or your photo/video",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ThemeSwatchCard(
                    label = "Auto",
                    deckColor = Color(0xFF28324B),
                    keyColor = Color(0xFF7C9EFF),
                    selected = !hasCustomBg && selectedTheme == LunaThemeMode.AUTO,
                    onClick = { onThemeModeChange(LunaThemeMode.AUTO) },
                    testTag = "theme_auto",
                    modifier = Modifier.weight(1f),
                )
                ThemeSwatchCard(
                    label = "Midnight",
                    deckColor = Color(0xFF0D111A),
                    keyColor = Color(0xFF1E2638),
                    selected = !hasCustomBg && selectedTheme == LunaThemeMode.DARK,
                    onClick = { onThemeModeChange(LunaThemeMode.DARK) },
                    testTag = "theme_dark",
                    modifier = Modifier.weight(1f),
                )
                ThemeSwatchCard(
                    label = "Daylight",
                    deckColor = Color(0xFFE6ECF5),
                    keyColor = Color(0xFFFFFFFF),
                    selected = !hasCustomBg && selectedTheme == LunaThemeMode.LIGHT,
                    onClick = { onThemeModeChange(LunaThemeMode.LIGHT) },
                    testTag = "theme_light",
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Live Motion Themes",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                // 60fps / 90fps Selector
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colorScheme.surfaceVariant)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(60, 90).forEach { fps ->
                        val isFpsSelected = (fps >= 90 && targetFps >= 90) || (fps == 60 && targetFps < 90)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isFpsSelected) colorScheme.primary else Color.Transparent
                                )
                                .clickable { onTargetFpsChange(fps) }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .testTag("fps_$fps"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${fps}fps",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isFpsSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedThemeSwatchCard(
                        label = "Aurora",
                        themeMode = LunaThemeMode.AURORA,
                        targetFps = targetFps,
                        keyColor = Color(0xCC122538),
                        accentColor = Color(0xFF2DD4BF),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.AURORA,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.AURORA) },
                        testTag = "theme_aurora",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Nebula",
                        themeMode = LunaThemeMode.NEBULA,
                        targetFps = targetFps,
                        keyColor = Color(0xCC221640),
                        accentColor = Color(0xFFC084FC),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.NEBULA,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.NEBULA) },
                        testTag = "theme_nebula",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedThemeSwatchCard(
                        label = "Ocean Wave",
                        themeMode = LunaThemeMode.OCEAN,
                        targetFps = targetFps,
                        keyColor = Color(0xCC0E283D),
                        accentColor = Color(0xFF38BDF8),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.OCEAN,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.OCEAN) },
                        testTag = "theme_ocean",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Sakura",
                        themeMode = LunaThemeMode.SAKURA,
                        targetFps = targetFps,
                        keyColor = Color(0xCC331930),
                        accentColor = Color(0xFFF472B6),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.SAKURA,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.SAKURA) },
                        testTag = "theme_sakura",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            // Custom Photo / Video Keyboard Background Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PermMedia,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(19.dp),
                        )
                        Column {
                            Text(
                                text = "Custom Photo / Video Background",
                                style = MaterialTheme.typography.labelLarge,
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Use any gallery photo or looping muted video",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (hasCustomBg) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (customBackgroundType == CustomBackgroundType.VIDEO) {
                                    Icons.Filled.Videocam
                                } else {
                                    Icons.Filled.Image
                                },
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = if (customBackgroundType == CustomBackgroundType.VIDEO) "Video" else "Photo",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onPickCustomBackground,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pick_custom_background_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PermMedia,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (hasCustomBg) "Change Photo / Video" else "Choose Photo / Video")
                    }

                    if (hasCustomBg) {
                        OutlinedButton(
                            onClick = onClearCustomBackground,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("clear_custom_background_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Remove custom background",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = hasCustomBg) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Background Dim",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${(customBackgroundDim * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.primary,
                            )
                        }
                        Slider(
                            value = customBackgroundDim,
                            onValueChange = onCustomBackgroundDimChange,
                            valueRange = 0.10f..0.85f,
                            modifier = Modifier.testTag("slider_bg_dim"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Key Opacity",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${(customKeyAlpha * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.primary,
                            )
                        }
                        Slider(
                            value = customKeyAlpha,
                            onValueChange = onCustomKeyAlphaChange,
                            valueRange = 0.35f..0.95f,
                            modifier = Modifier.testTag("slider_key_opacity"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSwatchCard(
    label: String,
    deckColor: Color,
    keyColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardScale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "swatch_scale",
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(deckColor)
                .padding(6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(keyColor),
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AnimatedThemeSwatchCard(
    label: String,
    themeMode: LunaThemeMode,
    targetFps: Int,
    keyColor: Color,
    accentColor: Color,
    selected: Boolean,
    sharedTimeState: State<Float>,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardScale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "anim_swatch_scale",
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accentColor else colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedThemeBackdrop(
                themeMode = themeMode,
                targetFps = targetFps,
                modifier = Modifier.matchParentSize(),
                externalTimeState = sharedTimeState,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(2) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(keyColor),
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accentColor),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.18f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "${targetFps}fps",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                )
            }
        }
    }
}
