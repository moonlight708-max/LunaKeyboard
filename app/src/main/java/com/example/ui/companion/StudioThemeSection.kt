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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import com.example.data.KeyShapeStyle
import com.example.data.KeyTapEffect
import com.example.data.LunaFontStyle
import com.example.data.LunaThemeMode
import com.example.ui.theme.AnimatedThemeBackdrop
import com.example.ui.theme.fontFamilyForStyle
import com.example.ui.theme.rememberFrameClockSeconds
import kotlin.math.roundToInt

@Composable
fun StudioAppearanceCard(
    selectedTheme: LunaThemeMode,
    selectedFontStyle: LunaFontStyle = LunaFontStyle.MODERN,
    selectedKeyShape: KeyShapeStyle = KeyShapeStyle.FLOATING_GLASS,
    keyBorderGlowEnabled: Boolean = true,
    selectedTapEffect: KeyTapEffect = KeyTapEffect.GLOW_PULSE,
    targetFps: Int = 90,
    ultraLowLagMode: Boolean = false,
    customBackgroundType: CustomBackgroundType = CustomBackgroundType.NONE,
    customBackgroundDim: Float = 0.35f,
    customKeyAlpha: Float = 0.48f,
    customTextAlpha: Float = 1.0f,
    customVideoAudioEnabled: Boolean = true,
    customVideoVolume: Float = 0.70f,
    onThemeModeChange: (LunaThemeMode) -> Unit,
    onFontStyleChange: (LunaFontStyle) -> Unit = {},
    onKeyShapeStyleChange: (KeyShapeStyle) -> Unit = {},
    onKeyBorderGlowChange: (Boolean) -> Unit = {},
    onKeyTapEffectChange: (KeyTapEffect) -> Unit = {},
    onTargetFpsChange: (Int) -> Unit = {},
    onPickCustomBackground: () -> Unit = {},
    onClearCustomBackground: () -> Unit = {},
    onCustomBackgroundDimChange: (Float) -> Unit = {},
    onCustomKeyAlphaChange: (Float) -> Unit = {},
    onCustomTextAlphaChange: (Float) -> Unit = {},
    onCustomVideoAudioEnabledChange: (Boolean) -> Unit = {},
    onCustomVideoVolumeChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    // Miniature swatch cards run at 24fps so the live keyboard preview keeps smooth 60/90fps headroom
    val sharedSwatchTime = rememberFrameClockSeconds(active = !ultraLowLagMode, targetFps = 24)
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
                        text = "Choose classic clarity, 120fps motion, or your photo/video",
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

                // 60fps / 90fps / 120fps Selector
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colorScheme.surfaceVariant)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(60, 90, 120).forEach { fps ->
                        val isFpsSelected = when (fps) {
                            120 -> targetFps >= 120
                            90 -> targetFps in 90..119
                            else -> targetFps < 90
                        }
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
                        label = "Starlight Prism",
                        themeMode = LunaThemeMode.STARLIGHT_PRISM,
                        targetFps = targetFps,
                        keyColor = Color(0xCC121B3A),
                        accentColor = Color(0xFF38BDF8),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.STARLIGHT_PRISM,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.STARLIGHT_PRISM) },
                        testTag = "theme_starlight_prism",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Frost Glacier",
                        themeMode = LunaThemeMode.FROST_GLACIER,
                        targetFps = targetFps,
                        keyColor = Color(0xCC0D2338),
                        accentColor = Color(0xFF67E8F9),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.FROST_GLACIER,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.FROST_GLACIER) },
                        testTag = "theme_frost_glacier",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedThemeSwatchCard(
                        label = "Sunset Vapor",
                        themeMode = LunaThemeMode.SUNSET_VAPOR,
                        targetFps = targetFps,
                        keyColor = Color(0xCC2A1238),
                        accentColor = Color(0xFFFB923C),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.SUNSET_VAPOR,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.SUNSET_VAPOR) },
                        testTag = "theme_sunset_vapor",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Midnight Galaxy",
                        themeMode = LunaThemeMode.MIDNIGHT_GALAXY,
                        targetFps = targetFps,
                        keyColor = Color(0xCC141036),
                        accentColor = Color(0xFFA78BFA),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.MIDNIGHT_GALAXY,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.MIDNIGHT_GALAXY) },
                        testTag = "theme_midnight_galaxy",
                        modifier = Modifier.weight(1f),
                    )
                }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedThemeSwatchCard(
                        label = "Cyber Neon",
                        themeMode = LunaThemeMode.CYBER_NEON,
                        targetFps = targetFps,
                        keyColor = Color(0xCC141236),
                        accentColor = Color(0xFF22D3EE),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.CYBER_NEON,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.CYBER_NEON) },
                        testTag = "theme_cyber_neon",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Golden Moon",
                        themeMode = LunaThemeMode.GOLDEN_ECLIPSE,
                        targetFps = targetFps,
                        keyColor = Color(0xCC1E192E),
                        accentColor = Color(0xFFFBBF24),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.GOLDEN_ECLIPSE,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.GOLDEN_ECLIPSE) },
                        testTag = "theme_golden_eclipse",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedThemeSwatchCard(
                        label = "Crimson Rose",
                        themeMode = LunaThemeMode.CRIMSON_VELVET,
                        targetFps = targetFps,
                        keyColor = Color(0xCC2E121F),
                        accentColor = Color(0xFFFB7185),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.CRIMSON_VELVET,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.CRIMSON_VELVET) },
                        testTag = "theme_crimson_velvet",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Emerald Mist",
                        themeMode = LunaThemeMode.EMERALD_MIST,
                        targetFps = targetFps,
                        keyColor = Color(0xCC0F2E23),
                        accentColor = Color(0xFF34D399),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.EMERALD_MIST,
                        sharedTimeState = sharedSwatchTime,
                        ultraLowLagMode = ultraLowLagMode,
                        onClick = { onThemeModeChange(LunaThemeMode.EMERALD_MIST) },
                        testTag = "theme_emerald_mist",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedThemeSwatchCard(
                        label = "Obsidian Gold",
                        themeMode = LunaThemeMode.OBSIDIAN_GOLD,
                        targetFps = targetFps,
                        keyColor = Color(0xCC16141B),
                        accentColor = Color(0xFFFACC15),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.OBSIDIAN_GOLD,
                        sharedTimeState = sharedSwatchTime,
                        ultraLowLagMode = ultraLowLagMode,
                        onClick = { onThemeModeChange(LunaThemeMode.OBSIDIAN_GOLD) },
                        testTag = "theme_obsidian_gold",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Quantum Prism",
                        themeMode = LunaThemeMode.QUANTUM_PRISM,
                        targetFps = targetFps,
                        keyColor = Color(0xCC121428),
                        accentColor = Color(0xFF22D3EE),
                        selected = !hasCustomBg && selectedTheme == LunaThemeMode.QUANTUM_PRISM,
                        sharedTimeState = sharedSwatchTime,
                        ultraLowLagMode = ultraLowLagMode,
                        onClick = { onThemeModeChange(LunaThemeMode.QUANTUM_PRISM) },
                        testTag = "theme_quantum_prism",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            // Font Style Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FormatSize,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "Keyboard & App Font Style",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Applies across every keycap, suggestion pill & screen",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(LunaFontStyle.entries) { style ->
                        val isSelected = selectedFontStyle == style
                        val previewFamily = fontFamilyForStyle(style)
                        Column(
                            modifier = Modifier
                                .widthIn(min = 76.dp)
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { onFontStyleChange(style) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("font_style_${style.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = style.previewSample,
                                fontFamily = previewFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.primary,
                            )
                            Text(
                                text = style.label,
                                fontFamily = previewFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.5.sp,
                                color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            // Keycap Geometry Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.RoundedCorner,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "Keycap Geometry",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Switch between frosted glass, soft pills, or crisp blocks",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(KeyShapeStyle.entries) { shape ->
                        val isSelected = selectedKeyShape == shape
                        Column(
                            modifier = Modifier
                                .widthIn(min = 92.dp)
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { onKeyShapeStyleChange(shape) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("shape_${shape.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(34.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(shape.cornerDp.dp))
                                    .background(
                                        if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    ),
                            )
                            Text(
                                text = shape.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onKeyBorderGlowChange(!keyBorderGlowEnabled) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Keycap Prism Edge Glow",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = "Subtle luminous rim highlight around floating keycaps",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = keyBorderGlowEnabled,
                        onCheckedChange = onKeyBorderGlowChange,
                        modifier = Modifier.testTag("switch_key_border_glow"),
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            // Key Tap Visual Effects Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.BlurOn,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "Key Tap Visual Effects",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = selectedTapEffect.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tap_effects_lazy_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(KeyTapEffect.entries) { effect ->
                        val isSelected = selectedTapEffect == effect
                        Box(
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { onKeyTapEffectChange(effect) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("effect_${effect.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = effect.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                            )
                        }
                    }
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
                                text = "Use any gallery photo or looping video (tune crop & X/Y position in Wallpaper)",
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
                            valueRange = 0.0f..0.85f,
                            modifier = Modifier.testTag("slider_bg_dim"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Key Box Opacity",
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
                            valueRange = 0.0f..0.95f,
                            modifier = Modifier.testTag("slider_key_opacity"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Text & Icon Opacity",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${(customTextAlpha * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.primary,
                            )
                        }
                        Slider(
                            value = customTextAlpha,
                            onValueChange = onCustomTextAlphaChange,
                            valueRange = 0.30f..1.0f,
                            modifier = Modifier.testTag("slider_text_opacity"),
                        )

                        if (customBackgroundType == CustomBackgroundType.VIDEO) {
                            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.2f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onCustomVideoAudioEnabledChange(!customVideoAudioEnabled) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = if (customVideoAudioEnabled) colorScheme.primary else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Video Background Sound",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Play audio from your looping video wallpaper",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = customVideoAudioEnabled,
                                    onCheckedChange = onCustomVideoAudioEnabledChange,
                                    modifier = Modifier.testTag("switch_video_audio"),
                                )
                            }

                            AnimatedVisibility(visible = customVideoAudioEnabled) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Video Sound Volume",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = "${(customVideoVolume * 100f).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorScheme.primary,
                                        )
                                    }
                                    Slider(
                                        value = customVideoVolume,
                                        onValueChange = onCustomVideoVolumeChange,
                                        valueRange = 0.0f..1.0f,
                                        modifier = Modifier.testTag("slider_video_volume"),
                                    )
                                }
                            }
                        }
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
    sharedTimeState: State<Float>?,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    ultraLowLagMode: Boolean = false,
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
                ultraLowLagMode = ultraLowLagMode,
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
