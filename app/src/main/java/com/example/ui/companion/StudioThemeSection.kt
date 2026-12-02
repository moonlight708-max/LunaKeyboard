package com.example.ui.companion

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.LunaThemeMode
import com.example.ui.theme.AnimatedThemeBackdrop
import com.example.ui.theme.rememberFrameClockSeconds

@Composable
fun StudioAppearanceCard(
    selectedTheme: LunaThemeMode,
    onThemeModeChange: (LunaThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val sharedSwatchTime = rememberFrameClockSeconds(active = true)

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
                        text = "Choose classic clarity or live 60fps motion backdrops",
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
                    selected = selectedTheme == LunaThemeMode.AUTO,
                    onClick = { onThemeModeChange(LunaThemeMode.AUTO) },
                    testTag = "theme_auto",
                    modifier = Modifier.weight(1f),
                )
                ThemeSwatchCard(
                    label = "Midnight",
                    deckColor = Color(0xFF0D111A),
                    keyColor = Color(0xFF1E2638),
                    selected = selectedTheme == LunaThemeMode.DARK,
                    onClick = { onThemeModeChange(LunaThemeMode.DARK) },
                    testTag = "theme_dark",
                    modifier = Modifier.weight(1f),
                )
                ThemeSwatchCard(
                    label = "Daylight",
                    deckColor = Color(0xFFE6ECF5),
                    keyColor = Color(0xFFFFFFFF),
                    selected = selectedTheme == LunaThemeMode.LIGHT,
                    onClick = { onThemeModeChange(LunaThemeMode.LIGHT) },
                    testTag = "theme_light",
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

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
                    text = "Live 60fps Motion Themes",
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedThemeSwatchCard(
                        label = "Aurora",
                        themeMode = LunaThemeMode.AURORA,
                        keyColor = Color(0xCC122538),
                        accentColor = Color(0xFF2DD4BF),
                        selected = selectedTheme == LunaThemeMode.AURORA,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.AURORA) },
                        testTag = "theme_aurora",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Nebula",
                        themeMode = LunaThemeMode.NEBULA,
                        keyColor = Color(0xCC221640),
                        accentColor = Color(0xFFC084FC),
                        selected = selectedTheme == LunaThemeMode.NEBULA,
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
                        keyColor = Color(0xCC0E283D),
                        accentColor = Color(0xFF38BDF8),
                        selected = selectedTheme == LunaThemeMode.OCEAN,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.OCEAN) },
                        testTag = "theme_ocean",
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedThemeSwatchCard(
                        label = "Sakura",
                        themeMode = LunaThemeMode.SAKURA,
                        keyColor = Color(0xCC331930),
                        accentColor = Color(0xFFF472B6),
                        selected = selectedTheme == LunaThemeMode.SAKURA,
                        sharedTimeState = sharedSwatchTime,
                        onClick = { onThemeModeChange(LunaThemeMode.SAKURA) },
                        testTag = "theme_sakura",
                        modifier = Modifier.weight(1f),
                    )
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
                    text = "60fps",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                )
            }
        }
    }
}
