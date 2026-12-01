package com.example.ui.companion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
import com.example.ui.theme.AnimatedThemeBackdrop
import com.example.ui.theme.rememberFrameClockSeconds
import kotlin.math.roundToInt

@Composable
fun StudioAppearanceCard(
    preferences: KeyboardPreferences,
    onThemeModeChange: (LunaThemeMode) -> Unit,
    onUpdateGoddessStyle: (Float, Float, Float, Float) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val selectedTheme = preferences.themeMode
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
                        text = "Pinned exclusive edition at the top",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Pinned #1 Exclusive Goddess Luna Theme
            PinnedGoddessLunaCard(
                selected = selectedTheme == LunaThemeMode.GODDESS_LUNA,
                preferences = preferences,
                sharedTimeState = sharedSwatchTime,
                onClick = { onThemeModeChange(LunaThemeMode.GODDESS_LUNA) },
                onUpdateGoddessStyle = onUpdateGoddessStyle,
            )

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PinnedGoddessLunaCard(
    selected: Boolean,
    preferences: KeyboardPreferences,
    sharedTimeState: State<Float>,
    onClick: () -> Unit,
    onUpdateGoddessStyle: (Float, Float, Float, Float) -> Unit,
) {
    val latestPrefs by rememberUpdatedState(preferences)
    val latestOnUpdate by rememberUpdatedState(onUpdateGoddessStyle)
    var bannerSize by remember { mutableStateOf(IntSize.Zero) }
    val keyOpacity = preferences.goddessKeyOpacity.coerceIn(0.12f, 1.0f)
    val gold = Color(0xFFFDE68A)
    val violet = Color(0xFFA78BFA)
    val borderBrush = Brush.linearGradient(
        colors = if (selected) {
            listOf(gold, violet, gold)
        } else {
            listOf(gold.copy(alpha = 0.55f), violet.copy(alpha = 0.55f))
        }
    )

    val cardScale by animateFloatAsState(
        targetValue = if (selected) 1.015f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "goddess_card_scale",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0E0A24))
            .border(
                width = if (selected) 2.dp else 1.25.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("theme_goddess_luna"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Pinned + Luna Exclusive + 60fps Tags Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(gold.copy(alpha = 0.18f))
                        .border(0.75.dp, gold.copy(alpha = 0.55f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = null,
                        tint = gold,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "PINNED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = gold,
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF7C3AED), Color(0xFFB45309))
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFFFBEB),
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "LUNA EXCLUSIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFFBEB),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(violet.copy(alpha = 0.24f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "60fps",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE9DDFF),
                )
            }
        }

        // Live Celestial Moon Goddess Preview Banner (directly draggable when equipped)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(0.75.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .onSizeChanged { bannerSize = it }
                .then(
                    if (selected) {
                        Modifier.pointerInput(selected) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val w = bannerSize.width.coerceAtLeast(1)
                                val h = bannerSize.height.coerceAtLeast(1)
                                val nextX = (latestPrefs.goddessOffsetX + dragAmount.x / (w * 0.42f)).coerceIn(-1f, 1f)
                                val nextY = (latestPrefs.goddessOffsetY + dragAmount.y / (h * 0.42f)).coerceIn(-1f, 1f)
                                latestOnUpdate(
                                    nextX,
                                    nextY,
                                    latestPrefs.goddessScale,
                                    latestPrefs.goddessKeyOpacity,
                                )
                            }
                        }
                    } else {
                        Modifier
                    }
                ),
        ) {
            AnimatedThemeBackdrop(
                themeMode = LunaThemeMode.GODDESS_LUNA,
                goddessOffsetX = preferences.goddessOffsetX,
                goddessOffsetY = preferences.goddessOffsetY,
                goddessScale = preferences.goddessScale,
                modifier = Modifier.matchParentSize(),
                externalTimeState = sharedTimeState,
            )

            if (selected) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xA60E0924))
                        .border(0.75.dp, gold.copy(alpha = 0.50f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenWith,
                        contentDescription = null,
                        tint = gold,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "Drag Goddess",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = gold,
                    )
                }
            }

            // Compact frosted pearl-gold bordered keycap dock reflecting live key opacity
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF140F2E).copy(alpha = 0.85f * keyOpacity))
                                .border(0.6.dp, gold.copy(alpha = 0.48f), RoundedCornerShape(4.dp)),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0F0B26).copy(alpha = 0.82f * keyOpacity))
                            .border(0.6.dp, gold.copy(alpha = 0.40f), RoundedCornerShape(4.dp)),
                    )
                    Box(
                        modifier = Modifier
                            .weight(2.6f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF140F2E).copy(alpha = 0.88f * keyOpacity))
                            .border(0.6.dp, gold.copy(alpha = 0.55f), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "☾ Goddess Luna ☽",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = gold,
                            maxLines = 1,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF9D7BF8).copy(alpha = (0.35f + 0.65f * keyOpacity).coerceIn(0.35f, 1f))),
                    )
                }
            }
        }

        // Title + Goddess Avatar + Active status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_goddess_luna),
                    contentDescription = stringResource(R.string.cd_goddess_luna),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(
                            width = 1.4.dp,
                            brush = Brush.linearGradient(colors = listOf(gold, violet)),
                            shape = CircleShape,
                        ),
                )
                Column {
                    Text(
                        text = "Goddess Luna",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFFBEB),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Moon Goddess portrait & celestial aura",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD8CCFF),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (selected) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(gold)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF241642),
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "Equipped",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF241642),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(gold.copy(alpha = 0.16f))
                        .border(0.8.dp, gold.copy(alpha = 0.55f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "Equip",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = gold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Exclusive Unlocked Features List
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ExclusivePerkChip("Movable Goddess")
            ExclusivePerkChip("Adjustable Key Opacity")
            ExclusivePerkChip("Lunar Ripple Keys")
            ExclusivePerkChip("🌙 Luna Emoji & Kaomoji Tab")
            ExclusivePerkChip("Gold Pearl Key Borders")
            ExclusivePerkChip("Signature Spacebar")
        }

        // Exclusive Customization Controls (visible when Goddess Luna is equipped)
        AnimatedVisibility(visible = selected) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF150E31))
                    .border(0.75.dp, gold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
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
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = gold,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Goddess Exclusive Controls",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = gold,
                        )
                    }
                    TextButton(
                        onClick = { onUpdateGoddessStyle(0f, -0.10f, 1.08f, 0.58f) },
                        modifier = Modifier.testTag("studio_goddess_reset"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset Goddess layout",
                            tint = Color(0xFFD8CCFF),
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Reset",
                            fontSize = 11.sp,
                            color = Color(0xFFD8CCFF),
                            modifier = Modifier.padding(start = 3.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Key Opacity",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFEBE4FF),
                    )
                    Text(
                        text = "${(keyOpacity * 100f).roundToInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = gold,
                    )
                }
                Slider(
                    value = keyOpacity,
                    onValueChange = { nextOpacity ->
                        onUpdateGoddessStyle(
                            preferences.goddessOffsetX,
                            preferences.goddessOffsetY,
                            preferences.goddessScale,
                            nextOpacity,
                        )
                    },
                    valueRange = 0.12f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = gold,
                        activeTrackColor = violet,
                        inactiveTrackColor = Color(0xFF2D2258),
                    ),
                    modifier = Modifier.testTag("studio_goddess_opacity_slider"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Goddess Zoom",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFEBE4FF),
                    )
                    Text(
                        text = "${(preferences.goddessScale * 100f).roundToInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = gold,
                    )
                }
                Slider(
                    value = preferences.goddessScale,
                    onValueChange = { nextScale ->
                        onUpdateGoddessStyle(
                            preferences.goddessOffsetX,
                            preferences.goddessOffsetY,
                            nextScale,
                            preferences.goddessKeyOpacity,
                        )
                    },
                    valueRange = 0.85f..1.45f,
                    colors = SliderDefaults.colors(
                        thumbColor = gold,
                        activeTrackColor = Color(0xFF60A5FA),
                        inactiveTrackColor = Color(0xFF2D2258),
                    ),
                    modifier = Modifier.testTag("studio_goddess_zoom_slider"),
                )

                Text(
                    text = "Tip: Drag the preview above or tap \"☾ Goddess Luna\" on the keyboard bar anytime.",
                    fontSize = 10.5.sp,
                    color = Color(0xFFC4B5FD),
                )
            }
        }
    }
}

@Composable
private fun ExclusivePerkChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1D1640))
            .border(0.6.dp, Color(0x55FDE68A), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFFFF4CC),
        )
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
