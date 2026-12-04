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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AutoCorrectSensitivity
import com.example.data.CustomVideoFitMode
import com.example.data.HapticProfile
import com.example.data.KeyShapeStyle
import com.example.data.KeySoundProfile
import com.example.data.KeyTapEffect
import com.example.data.KeyboardPreferences
import com.example.data.LunaFontStyle
import com.example.data.LunaThemeMode
import com.example.data.OneHandedMode
import com.example.data.VaultVideoItem
import com.example.data.VaultVideoMetadata
import com.example.data.WallpaperVaultCatalog
import com.example.dictionary.EnglishDictionary
import com.example.dictionary.SuggestionResult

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
    onKeyBorderGlowChange: (Boolean) -> Unit = {},
    onKeyTapEffectChange: (KeyTapEffect) -> Unit = {},
    onShowNumberRowChange: (Boolean) -> Unit,
    onShowKeyHintsChange: (Boolean) -> Unit = {},
    onSwipeUpForHintChange: (Boolean) -> Unit = {},
    onQuickEmojiBarChange: (Boolean) -> Unit = {},
    onLongPressDelayChange: (Int) -> Unit = {},
    onSpacebarCursorSensitivityChange: (Float) -> Unit = {},
    onAutoCorrectChange: (Boolean) -> Unit,
    onAutoCapChange: (Boolean) -> Unit,
    onDoubleSpacePeriodChange: (Boolean) -> Unit,
    onAutoSpaceAfterPunctuationChange: (Boolean) -> Unit = {},
    onAutoFullscreenChange: (Boolean) -> Unit = {},
    onKeyPopupChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onHapticStrengthChange: (Int) -> Unit,
    onHapticProfileChange: (HapticProfile) -> Unit = {},
    onAddCustomWord: (String) -> Unit,
    onRemoveCustomWord: (String) -> Unit,
    onKeyboardHeightScaleChange: (Float) -> Unit = {},
    onKeyboardBottomPaddingChange: (Int) -> Unit = {},
    onOneHandedModeChange: (OneHandedMode) -> Unit = {},
    onAddTextShortcut: (String, String) -> Unit = { _, _ -> },
    onRemoveTextShortcut: (String) -> Unit = {},
    onAnimationTargetFpsChange: (Int) -> Unit = {},
    onPickCustomBackgroundUri: (Uri) -> Unit = {},
    onClearCustomBackground: () -> Unit = {},
    onCustomBackgroundDimChange: (Float) -> Unit = {},
    onCustomKeyAlphaChange: (Float) -> Unit = {},
    onCustomTextAlphaChange: (Float) -> Unit = {},
    onCustomBackgroundScaleChange: (Float) -> Unit = {},
    onCustomBackgroundOffsetXChange: (Float) -> Unit = {},
    onCustomBackgroundOffsetYChange: (Float) -> Unit = {},
    onCustomVideoFitModeChange: (CustomVideoFitMode) -> Unit = {},
    onApplyFramingPreset: (Float, Float, Float, CustomVideoFitMode) -> Unit = { _, _, _, _ -> },
    onCustomVideoAudioEnabledChange: (Boolean) -> Unit = {},
    onCustomVideoVolumeChange: (Float) -> Unit = {},
    onKeySoundEnabledChange: (Boolean) -> Unit = {},
    onKeySoundVolumeChange: (Float) -> Unit = {},
    onKeySoundProfileChange: (KeySoundProfile) -> Unit = {},
    onSwipeBackspaceDeletesWordChange: (Boolean) -> Unit = {},
    onIncognitoModeChange: (Boolean) -> Unit = {},
    onImportBackupJson: (String, (Boolean) -> Unit) -> Unit = { _, _ -> },
    onResetVisualDefaults: () -> Unit = {},
    onResetWordsTyped: () -> Unit = {},
    vaultVideos: List<VaultVideoItem> = WallpaperVaultCatalog.builtInVideos,
    vaultMetadata: Map<String, VaultVideoMetadata> = emptyMap(),
    vaultThumbnails: Map<String, String> = emptyMap(),
    previewingVaultVideo: VaultVideoItem? = null,
    vaultDownloadProgress: Map<String, Int> = emptyMap(),
    vaultErrors: Map<String, String> = emptyMap(),
    isProbingVaultOrientations: Boolean = false,
    onPreviewVaultVideo: (VaultVideoItem?) -> Unit = {},
    onApplyVaultVideo: (VaultVideoItem) -> Unit = {},
    onDownloadAllVaultVideos: () -> Unit = {},
    onProbeVaultOrientations: () -> Unit = {},
    onDeleteCachedVaultVideo: (VaultVideoItem) -> Unit = {},
    onReplayWelcome: () -> Unit = {},
    learnedWords: List<String> = emptyList(),
    onClearLearnedWords: () -> Unit = {},
    onCleanTempCache: ((Long) -> Unit) -> Unit = { it(0L) },
    onUltraLowLagModeChange: (Boolean) -> Unit = {},
    onToolbarQuickUndoChange: (Boolean) -> Unit = {},
    onSpacebarShowWpmChange: (Boolean) -> Unit = {},
    onCustomVideoPlaybackSpeedChange: (Float) -> Unit = {},
    onCustomVideoVignetteChange: (Float) -> Unit = {},
    onAutoCorrectSensitivityChange: (AutoCorrectSensitivity) -> Unit = {},
    onCustomSignatureChange: (String) -> Unit = {},
    onToggleFavoriteEmoji: (String) -> Unit = {},
    onToggleFavoriteGif: (String) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colorScheme.primary.copy(alpha = 0.13f),
                            colorScheme.secondary.copy(alpha = 0.05f),
                            Color.Transparent,
                        )
                    )
                ),
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = colorScheme.surface,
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
                                    learnedWordsCount = learnedWords.size,
                                    onOpenImeSettings = onOpenImeSettings,
                                    onShowImePicker = onShowImePicker,
                                    onSandboxTextChange = onSandboxTextChange,
                                    onClearSandbox = onClearSandbox,
                                    onOpenStudio = { onSelectTab(CompanionTab.STUDIO) },
                                    onOpenWallpaper = { onSelectTab(CompanionTab.WALLPAPER) },
                                    onToggleHaptic = onHapticEnabledChange,
                                    onToggleKeySound = onKeySoundEnabledChange,
                                    onToggleIncognito = { onIncognitoModeChange(!preferences.incognitoMode) },
                                    onUltraLowLagModeChange = onUltraLowLagModeChange,
                                    onCleanTempCache = onCleanTempCache,
                                    onReplayWelcome = onReplayWelcome,
                                )
                                CompanionTab.STUDIO -> StudioTab(
                                    preferences = preferences,
                                    dictionary = dictionary,
                                    onThemeModeChange = onThemeModeChange,
                                    onFontStyleChange = onFontStyleChange,
                                    onKeyShapeStyleChange = onKeyShapeStyleChange,
                                    onKeyBorderGlowChange = onKeyBorderGlowChange,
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
                                    onKeyboardBottomPaddingChange = onKeyboardBottomPaddingChange,
                                    onOneHandedModeChange = onOneHandedModeChange,
                                    onShowNumberRowChange = onShowNumberRowChange,
                                    onShowKeyHintsChange = onShowKeyHintsChange,
                                    onSwipeUpForHintChange = onSwipeUpForHintChange,
                                    onQuickEmojiBarChange = onQuickEmojiBarChange,
                                    onLongPressDelayChange = onLongPressDelayChange,
                                    onSpacebarCursorSensitivityChange = onSpacebarCursorSensitivityChange,
                                    onKeyPopupChange = onKeyPopupChange,
                                    onHapticEnabledChange = onHapticEnabledChange,
                                    onHapticStrengthChange = onHapticStrengthChange,
                                    onHapticProfileChange = onHapticProfileChange,
                                    onAutoFullscreenChange = onAutoFullscreenChange,
                                    onUltraLowLagModeChange = onUltraLowLagModeChange,
                                    onToolbarQuickUndoChange = onToolbarQuickUndoChange,
                                    onSpacebarShowWpmChange = onSpacebarShowWpmChange,
                                    onToggleFavoriteEmoji = onToggleFavoriteEmoji,
                                    onToggleFavoriteGif = onToggleFavoriteGif,
                                    onToggleIncognito = { onIncognitoModeChange(!preferences.incognitoMode) },
                                    onTestHaptic = onTestHaptic,
                                )
                                CompanionTab.WALLPAPER -> WallpaperTab(
                                    preferences = preferences,
                                    vaultVideos = vaultVideos,
                                    vaultMetadata = vaultMetadata,
                                    vaultThumbnails = vaultThumbnails,
                                    previewingVaultVideo = previewingVaultVideo,
                                    downloadProgress = vaultDownloadProgress,
                                    vaultErrors = vaultErrors,
                                    isProbingOrientations = isProbingVaultOrientations,
                                    onPreviewVaultVideo = onPreviewVaultVideo,
                                    onApplyVaultVideo = onApplyVaultVideo,
                                    onDownloadAllVaultVideos = onDownloadAllVaultVideos,
                                    onProbeOrientations = onProbeVaultOrientations,
                                    onDeleteCachedVaultVideo = onDeleteCachedVaultVideo,
                                    onClearCustomBackground = onClearCustomBackground,
                                    onCustomBackgroundScaleChange = onCustomBackgroundScaleChange,
                                    onCustomBackgroundOffsetXChange = onCustomBackgroundOffsetXChange,
                                    onCustomBackgroundOffsetYChange = onCustomBackgroundOffsetYChange,
                                    onCustomVideoFitModeChange = onCustomVideoFitModeChange,
                                    onApplyFramingPreset = onApplyFramingPreset,
                                    onCustomBackgroundDimChange = onCustomBackgroundDimChange,
                                    onCustomKeyAlphaChange = onCustomKeyAlphaChange,
                                    onCustomTextAlphaChange = onCustomTextAlphaChange,
                                    onKeyBorderGlowChange = onKeyBorderGlowChange,
                                    onCustomVideoAudioEnabledChange = onCustomVideoAudioEnabledChange,
                                    onCustomVideoVolumeChange = onCustomVideoVolumeChange,
                                    onCustomVideoPlaybackSpeedChange = onCustomVideoPlaybackSpeedChange,
                                    onCustomVideoVignetteChange = onCustomVideoVignetteChange,
                                    onKeyboardHeightScaleChange = onKeyboardHeightScaleChange,
                                    onKeyboardBottomPaddingChange = onKeyboardBottomPaddingChange,
                                    onOneHandedModeChange = onOneHandedModeChange,
                                    onShowNumberRowChange = onShowNumberRowChange,
                                    onOpenStudio = { onSelectTab(CompanionTab.STUDIO) },
                                )
                                CompanionTab.TYPING -> TypingTab(
                                    preferences = preferences,
                                    dictionaryLoaded = dictionaryLoaded,
                                    learnedWords = learnedWords,
                                    onInspectWord = onInspectWord,
                                    onAutoCorrectChange = onAutoCorrectChange,
                                    onAutoCorrectSensitivityChange = onAutoCorrectSensitivityChange,
                                    onAutoCapChange = onAutoCapChange,
                                    onDoubleSpacePeriodChange = onDoubleSpacePeriodChange,
                                    onAutoSpaceAfterPunctuationChange = onAutoSpaceAfterPunctuationChange,
                                    onSwipeBackspaceDeletesWordChange = onSwipeBackspaceDeletesWordChange,
                                    onIncognitoModeChange = onIncognitoModeChange,
                                    onAddCustomWord = onAddCustomWord,
                                    onRemoveCustomWord = onRemoveCustomWord,
                                    onClearLearnedWords = onClearLearnedWords,
                                    onCustomSignatureChange = onCustomSignatureChange,
                                    onAddTextShortcut = onAddTextShortcut,
                                    onRemoveTextShortcut = onRemoveTextShortcut,
                                    onImportBackupJson = onImportBackupJson,
                                    onResetVisualDefaults = onResetVisualDefaults,
                                    onResetWordsTyped = onResetWordsTyped,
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
