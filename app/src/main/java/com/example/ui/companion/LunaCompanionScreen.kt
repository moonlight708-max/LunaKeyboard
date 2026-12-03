package com.example.ui.companion

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import com.example.R
import com.example.data.KeyShapeStyle
import com.example.data.KeySoundProfile
import com.example.data.KeyTapEffect
import com.example.data.KeyboardPreferences
import com.example.data.LunaFontStyle
import com.example.data.LunaThemeMode
import com.example.data.OneHandedMode
import com.example.dictionary.EnglishDictionary
import com.example.dictionary.SuggestionResult
import com.example.ui.theme.WinterSnowfallOverlay

@Composable
fun LunaCompanionScreen(
    selectedTab: CompanionTab,
    preferences: KeyboardPreferences,
    imeStatus: ImeActivationStatus,
    sandboxText: String,
    dictionary: EnglishDictionary,
    dictionaryLoaded: Boolean,
    onSelectTab: (CompanionTab) -> Unit,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
    onSandboxTextChange: (String) -> Unit,
    onClearSandbox: () -> Unit,
    onInspectWord: (String) -> SuggestionResult,
    onTestHaptic: () -> Unit,
    onThemeModeChange: (LunaThemeMode) -> Unit,
    onFontStyleChange: (LunaFontStyle) -> Unit = {},
    onKeyShapeStyleChange: (KeyShapeStyle) -> Unit = {},
    onKeyTapEffectChange: (KeyTapEffect) -> Unit = {},
    onShowNumberRowChange: (Boolean) -> Unit,
    onShowKeyHintsChange: (Boolean) -> Unit = {},
    onQuickEmojiBarChange: (Boolean) -> Unit = {},
    onLongPressDelayChange: (Int) -> Unit = {},
    onAutoCorrectChange: (Boolean) -> Unit,
    onAutoCapChange: (Boolean) -> Unit,
    onDoubleSpacePeriodChange: (Boolean) -> Unit,
    onAutoSpaceAfterPunctuationChange: (Boolean) -> Unit = {},
    onAutoFullscreenChange: (Boolean) -> Unit = {},
    onKeyPopupChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onHapticStrengthChange: (Int) -> Unit,
    onAddCustomWord: (String) -> Unit,
    onRemoveCustomWord: (String) -> Unit,
    onKeyboardHeightScaleChange: (Float) -> Unit = {},
    onOneHandedModeChange: (OneHandedMode) -> Unit = {},
    onAddTextShortcut: (String, String) -> Unit = { _, _ -> },
    onRemoveTextShortcut: (String) -> Unit = {},
    onAnimationTargetFpsChange: (Int) -> Unit = {},
    onPickCustomBackgroundUri: (Uri) -> Unit = {},
    onClearCustomBackground: () -> Unit = {},
    onCustomBackgroundDimChange: (Float) -> Unit = {},
    onCustomKeyAlphaChange: (Float) -> Unit = {},
    onCustomTextAlphaChange: (Float) -> Unit = {},
    onCustomVideoAudioEnabledChange: (Boolean) -> Unit = {},
    onCustomVideoVolumeChange: (Float) -> Unit = {},
    onKeySoundEnabledChange: (Boolean) -> Unit = {},
    onKeySoundVolumeChange: (Float) -> Unit = {},
    onKeySoundProfileChange: (KeySoundProfile) -> Unit = {},
    onSwipeBackspaceDeletesWordChange: (Boolean) -> Unit = {},
    onIncognitoModeChange: (Boolean) -> Unit = {},
    giftFeedback: GiftFeedbackUi? = null,
    onRedeemGiftCode: (String) -> Unit = {},
    onImportBackupJson: (String, (Boolean) -> Unit) -> Unit = { _, _ -> },
    onResetVisualDefaults: () -> Unit = {},
    onApplyBundledWallpaper: (BundledVideoWallpaper) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme

    val isChristmas = preferences.themeMode == LunaThemeMode.CHRISTMAS_EVE

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isChristmas) 290.dp else 220.dp)
                .background(
                    if (isChristmas) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x387CE8FF),
                                Color(0x28FFD875),
                                Color(0x1EE11D48),
                                Color.Transparent,
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                colorScheme.primary.copy(alpha = 0.13f),
                                colorScheme.secondary.copy(alpha = 0.05f),
                                Color.Transparent,
                            )
                        )
                    }
                ),
        )

        if (isChristmas) {
            WinterSnowfallOverlay(
                targetFps = 120,
                modifier = Modifier.fillMaxSize(),
            )
            val garlandPath = androidx.compose.runtime.remember { Path() }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
            ) {
                val w = size.width
                val h = size.height
                if (w > 0f && h > 0f) {
                    val steps = 20
                    garlandPath.reset()
                    garlandPath.moveTo(0f, h * 0.22f)
                    for (i in 1..steps) {
                        val frac = i / steps.toFloat()
                        val dip = kotlin.math.abs(sin(frac * PI.toFloat() * 2f)) * h * 0.34f
                        garlandPath.lineTo(w * frac, h * 0.22f + dip)
                    }
                    drawPath(
                        path = garlandPath,
                        color = Color(0x55FFD875),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                    val bulbColors = listOf(
                        Color(0xFFFFD875),
                        Color(0xFFFB7185),
                        Color(0xFF7CE8FF),
                        Color(0xFF34D399),
                    )
                    for (i in 1..11) {
                        val frac = i / 12f
                        val bx = w * frac
                        val by = h * 0.22f + kotlin.math.abs(sin(frac * PI.toFloat() * 2f)) * h * 0.34f
                        val bulb = bulbColors[i % bulbColors.size]
                        drawCircle(color = bulb.copy(alpha = 0.24f), radius = 7.dp.toPx(), center = Offset(bx, by))
                        drawCircle(color = bulb.copy(alpha = 0.88f), radius = 2.4.dp.toPx(), center = Offset(bx, by))
                    }
                }
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = if (isChristmas) Color(0xEA081324) else colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        CompanionNavItem(
                            tab = CompanionTab.HOME,
                            selected = selectedTab == CompanionTab.HOME,
                            label = stringResource(R.string.nav_home),
                            onClick = { onSelectTab(CompanionTab.HOME) },
                        )
                        CompanionNavItem(
                            tab = CompanionTab.STUDIO,
                            selected = selectedTab == CompanionTab.STUDIO,
                            label = stringResource(R.string.nav_studio),
                            onClick = { onSelectTab(CompanionTab.STUDIO) },
                        )
                        CompanionNavItem(
                            tab = CompanionTab.WALLPAPER,
                            selected = selectedTab == CompanionTab.WALLPAPER,
                            label = stringResource(R.string.nav_wallpaper),
                            onClick = { onSelectTab(CompanionTab.WALLPAPER) },
                        )
                        CompanionNavItem(
                            tab = CompanionTab.TYPING,
                            selected = selectedTab == CompanionTab.TYPING,
                            label = stringResource(R.string.nav_typing),
                            onClick = { onSelectTab(CompanionTab.TYPING) },
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        NavigationRailItem(
                            selected = selectedTab == CompanionTab.HOME,
                            onClick = { onSelectTab(CompanionTab.HOME) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == CompanionTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                    contentDescription = stringResource(R.string.nav_home),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_home)) },
                            modifier = Modifier.testTag("nav_home"),
                        )
                        NavigationRailItem(
                            selected = selectedTab == CompanionTab.STUDIO,
                            onClick = { onSelectTab(CompanionTab.STUDIO) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == CompanionTab.STUDIO) Icons.Filled.Palette else Icons.Outlined.Palette,
                                    contentDescription = stringResource(R.string.nav_studio),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_studio)) },
                            modifier = Modifier.testTag("nav_studio"),
                        )
                        NavigationRailItem(
                            selected = selectedTab == CompanionTab.WALLPAPER,
                            onClick = { onSelectTab(CompanionTab.WALLPAPER) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == CompanionTab.WALLPAPER) Icons.Filled.Wallpaper else Icons.Outlined.Wallpaper,
                                    contentDescription = stringResource(R.string.nav_wallpaper),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_wallpaper)) },
                            modifier = Modifier.testTag("nav_wallpaper"),
                        )
                        NavigationRailItem(
                            selected = selectedTab == CompanionTab.TYPING,
                            onClick = { onSelectTab(CompanionTab.TYPING) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == CompanionTab.TYPING) Icons.Filled.AutoFixHigh else Icons.Outlined.AutoFixHigh,
                                    contentDescription = stringResource(R.string.nav_typing),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_typing)) },
                            modifier = Modifier.testTag("nav_typing"),
                        )
                    }
                }

                val tabScrollState = androidx.compose.foundation.rememberScrollState()
                androidx.compose.runtime.LaunchedEffect(selectedTab) {
                    tabScrollState.scrollTo(0)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .verticalScroll(tabScrollState)
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                                (fadeIn(animationSpec = tween(150)) +
                                    slideInHorizontally(
                                        animationSpec = spring(
                                            dampingRatio = 0.86f,
                                            stiffness = Spring.StiffnessMedium,
                                        ),
                                        initialOffsetX = { width -> direction * (width / 10) },
                                    )) togetherWith (fadeOut(animationSpec = tween(100)) +
                                    slideOutHorizontally(
                                        animationSpec = tween(100),
                                        targetOffsetX = { width -> -direction * (width / 14) },
                                    ))
                            },
                            label = "tab_animated_content",
                        ) { tab ->
                            when (tab) {
                                CompanionTab.HOME -> SetupHomeTab(
                                    imeStatus = imeStatus,
                                    sandboxText = sandboxText,
                                    preferences = preferences,
                                    giftFeedback = giftFeedback,
                                    onOpenImeSettings = onOpenImeSettings,
                                    onShowImePicker = onShowImePicker,
                                    onSandboxTextChange = onSandboxTextChange,
                                    onClearSandbox = onClearSandbox,
                                    onRedeemGiftCode = onRedeemGiftCode,
                                    onOpenStudio = { onSelectTab(CompanionTab.STUDIO) },
                                )
                                CompanionTab.STUDIO -> StudioTab(
                                    preferences = preferences,
                                    dictionary = dictionary,
                                    onThemeModeChange = onThemeModeChange,
                                    onFontStyleChange = onFontStyleChange,
                                    onKeyShapeStyleChange = onKeyShapeStyleChange,
                                    onKeyTapEffectChange = onKeyTapEffectChange,
                                    onAnimationTargetFpsChange = onAnimationTargetFpsChange,
                                    onPickCustomBackgroundUri = onPickCustomBackgroundUri,
                                    onClearCustomBackground = onClearCustomBackground,
                                    onCustomBackgroundDimChange = onCustomBackgroundDimChange,
                                    onCustomKeyAlphaChange = onCustomKeyAlphaChange,
                                    onCustomTextAlphaChange = onCustomTextAlphaChange,
                                    onCustomVideoAudioEnabledChange = onCustomVideoAudioEnabledChange,
                                    onCustomVideoVolumeChange = onCustomVideoVolumeChange,
                                    onKeySoundEnabledChange = onKeySoundEnabledChange,
                                    onKeySoundVolumeChange = onKeySoundVolumeChange,
                                    onKeySoundProfileChange = onKeySoundProfileChange,
                                    onKeyboardHeightScaleChange = onKeyboardHeightScaleChange,
                                    onOneHandedModeChange = onOneHandedModeChange,
                                    onShowNumberRowChange = onShowNumberRowChange,
                                    onShowKeyHintsChange = onShowKeyHintsChange,
                                    onQuickEmojiBarChange = onQuickEmojiBarChange,
                                    onLongPressDelayChange = onLongPressDelayChange,
                                    onKeyPopupChange = onKeyPopupChange,
                                    onHapticEnabledChange = onHapticEnabledChange,
                                    onHapticStrengthChange = onHapticStrengthChange,
                                    onAutoFullscreenChange = onAutoFullscreenChange,
                                    onToggleIncognito = { onIncognitoModeChange(!preferences.incognitoMode) },
                                    onTestHaptic = onTestHaptic,
                                )
                                CompanionTab.WALLPAPER -> WallpaperTab(
                                    preferences = preferences,
                                    onApplyBundledVideo = onApplyBundledWallpaper,
                                    onOpenStudio = { onSelectTab(CompanionTab.STUDIO) },
                                )
                                CompanionTab.TYPING -> TypingTab(
                                    preferences = preferences,
                                    dictionaryLoaded = dictionaryLoaded,
                                    onInspectWord = onInspectWord,
                                    onAutoCorrectChange = onAutoCorrectChange,
                                    onAutoCapChange = onAutoCapChange,
                                    onDoubleSpacePeriodChange = onDoubleSpacePeriodChange,
                                    onAutoSpaceAfterPunctuationChange = onAutoSpaceAfterPunctuationChange,
                                    onSwipeBackspaceDeletesWordChange = onSwipeBackspaceDeletesWordChange,
                                    onIncognitoModeChange = onIncognitoModeChange,
                                    onAddCustomWord = onAddCustomWord,
                                    onRemoveCustomWord = onRemoveCustomWord,
                                    onAddTextShortcut = onAddTextShortcut,
                                    onRemoveTextShortcut = onRemoveTextShortcut,
                                    onImportBackupJson = onImportBackupJson,
                                    onResetVisualDefaults = onResetVisualDefaults,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.CompanionNavItem(
    tab: CompanionTab,
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    val (selectedIcon, unselectedIcon, tag) = when (tab) {
        CompanionTab.HOME -> Triple(Icons.Filled.Home, Icons.Outlined.Home, "nav_home")
        CompanionTab.STUDIO -> Triple(Icons.Filled.Palette, Icons.Outlined.Palette, "nav_studio")
        CompanionTab.WALLPAPER -> Triple(Icons.Filled.Wallpaper, Icons.Outlined.Wallpaper, "nav_wallpaper")
        CompanionTab.TYPING -> Triple(Icons.Filled.AutoFixHigh, Icons.Outlined.AutoFixHigh, "nav_typing")
    }

    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
            )
        },
        label = { Text(label) },
        modifier = Modifier.testTag(tag),
    )
}
