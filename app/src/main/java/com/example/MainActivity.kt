package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.companion.LunaCompanionScreen
import com.example.ui.companion.LunaCompanionViewModel
import com.example.ui.companion.LunaWelcomeOverlay
import com.example.ui.theme.DisplayRefreshHelper
import com.example.ui.theme.LunaTheme
import com.example.ui.theme.effectiveThemeTargetFps
import com.example.ui.theme.isLunaThemeDark

class MainActivity : ComponentActivity() {

    private val viewModel: LunaCompanionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DisplayRefreshHelper.enableHighRefreshRate(window, this)

        setContent {
            val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
            val sandboxText by viewModel.sandboxText.collectAsStateWithLifecycle()
            val dictionaryLoaded by viewModel.dictionaryLoaded.collectAsStateWithLifecycle()
            val vaultVideos by viewModel.vaultVideos.collectAsStateWithLifecycle()
            val vaultMetadata by viewModel.vaultMetadata.collectAsStateWithLifecycle()
            val vaultThumbnails by viewModel.vaultThumbnails.collectAsStateWithLifecycle()
            val previewingVaultVideo by viewModel.previewingVaultVideo.collectAsStateWithLifecycle()
            val vaultDownloadProgress by viewModel.vaultDownloadProgress.collectAsStateWithLifecycle()
            val vaultErrors by viewModel.vaultErrors.collectAsStateWithLifecycle()
            val isProbingVaultOrientations by viewModel.isProbingVaultOrientations.collectAsStateWithLifecycle()
            val learnedWords by viewModel.learnedWords.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkContent = isLunaThemeDark(preferences.themeMode, systemDark)

            val effectiveTargetFps = effectiveThemeTargetFps(
                themeMode = preferences.themeMode,
                baseTargetFps = preferences.animationTargetFps,
            )

            LaunchedEffect(effectiveTargetFps) {
                DisplayRefreshHelper.enableHighRefreshRate(window, this@MainActivity, effectiveTargetFps)
            }

            LaunchedEffect(preferences.autoFullscreen, isDarkContent) {
                DisplayRefreshHelper.applyImmersiveFullscreen(
                    window = window,
                    enabled = preferences.autoFullscreen,
                    isDarkContent = isDarkContent,
                )
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, preferences.autoFullscreen, effectiveTargetFps, isDarkContent) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshImeStatus()
                        DisplayRefreshHelper.enableHighRefreshRate(window, this@MainActivity, effectiveTargetFps)
                        DisplayRefreshHelper.applyImmersiveFullscreen(
                            window = window,
                            enabled = preferences.autoFullscreen,
                            isDarkContent = isDarkContent,
                        )
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            var showWelcomeOverlay by remember { mutableStateOf(true) }

            LunaTheme(
                themeMode = preferences.themeMode,
                fontStyle = preferences.fontStyle,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LunaCompanionScreen(
                        selectedTab = selectedTab,
                        preferences = preferences,
                        imeStatus = imeStatus,
                        sandboxText = sandboxText,
                        dictionary = viewModel.previewDictionary,
                        dictionaryLoaded = dictionaryLoaded,
                        onSelectTab = viewModel::selectTab,
                        onOpenImeSettings = {
                            startActivity(
                                Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
                                }
                            )
                        },
                        onShowImePicker = {
                            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        onSandboxTextChange = viewModel::updateSandboxText,
                        onClearSandbox = viewModel::clearSandboxText,
                        onInspectWord = viewModel::inspectEnglishWord,
                        onTestHaptic = viewModel::testHapticTap,
                        onThemeModeChange = viewModel::setThemeMode,
                        onFontStyleChange = viewModel::setFontStyle,
                        onKeyShapeStyleChange = viewModel::setKeyShapeStyle,
                        onKeyBorderGlowChange = viewModel::setKeyBorderGlowEnabled,
                        onKeyTapEffectChange = viewModel::setKeyTapEffect,
                        onAnimationTargetFpsChange = viewModel::setAnimationTargetFps,
                        onPickCustomBackgroundUri = { uri -> viewModel.setCustomBackgroundFromUri(uri) },
                        onClearCustomBackground = viewModel::clearCustomBackground,
                        onCustomBackgroundDimChange = viewModel::setCustomBackgroundDim,
                        onCustomKeyAlphaChange = viewModel::setCustomKeyAlpha,
                        onCustomTextAlphaChange = viewModel::setCustomTextAlpha,
                        onCustomBackgroundScaleChange = viewModel::setCustomBackgroundScale,
                        onCustomBackgroundOffsetXChange = viewModel::setCustomBackgroundOffsetX,
                        onCustomBackgroundOffsetYChange = viewModel::setCustomBackgroundOffsetY,
                        onCustomVideoFitModeChange = viewModel::setCustomVideoFitMode,
                        onApplyFramingPreset = viewModel::applyBackgroundFraming,
                        onCustomVideoAudioEnabledChange = viewModel::setCustomVideoAudioEnabled,
                        onCustomVideoVolumeChange = viewModel::setCustomVideoVolume,
                        onKeySoundEnabledChange = viewModel::setKeySoundEnabled,
                        onKeySoundVolumeChange = viewModel::setKeySoundVolume,
                        onKeySoundProfileChange = viewModel::setKeySoundProfile,
                        onKeyboardHeightScaleChange = viewModel::setKeyboardHeightScale,
                        onKeyboardBottomPaddingChange = viewModel::setKeyboardBottomPaddingDp,
                        onOneHandedModeChange = viewModel::setOneHandedMode,
                        onShowNumberRowChange = viewModel::setShowNumberRow,
                        onShowKeyHintsChange = viewModel::setShowKeyHints,
                        onSwipeUpForHintChange = viewModel::setSwipeUpForHintEnabled,
                        onQuickEmojiBarChange = viewModel::setQuickEmojiBarEnabled,
                        onLongPressDelayChange = viewModel::setLongPressDelayMs,
                        onSpacebarCursorSensitivityChange = viewModel::setSpacebarCursorSensitivity,
                        onAutoCorrectChange = viewModel::setAutoCorrectEnabled,
                        onAutoCapChange = viewModel::setAutoCapEnabled,
                        onDoubleSpacePeriodChange = viewModel::setDoubleSpacePeriod,
                        onAutoSpaceAfterPunctuationChange = viewModel::setAutoSpaceAfterPunctuation,
                        onSwipeBackspaceDeletesWordChange = viewModel::setSwipeBackspaceDeletesWord,
                        onIncognitoModeChange = viewModel::setIncognitoMode,
                        onAutoFullscreenChange = viewModel::setAutoFullscreen,
                        onKeyPopupChange = viewModel::setKeyPopupEnabled,
                        onHapticEnabledChange = viewModel::setHapticEnabled,
                        onHapticStrengthChange = viewModel::setHapticStrengthMs,
                        onHapticProfileChange = viewModel::setHapticProfile,
                        onAddCustomWord = viewModel::addCustomWord,
                        onRemoveCustomWord = viewModel::removeCustomWord,
                        onAddTextShortcut = viewModel::setTextShortcut,
                        onRemoveTextShortcut = viewModel::removeTextShortcut,
                        onImportBackupJson = viewModel::importBackupJson,
                        onResetVisualDefaults = viewModel::resetVisualDefaults,
                        onResetWordsTyped = viewModel::resetWordsTyped,
                        vaultVideos = vaultVideos,
                        vaultMetadata = vaultMetadata,
                        vaultThumbnails = vaultThumbnails,
                        previewingVaultVideo = previewingVaultVideo,
                        vaultDownloadProgress = vaultDownloadProgress,
                        vaultErrors = vaultErrors,
                        isProbingVaultOrientations = isProbingVaultOrientations,
                        onPreviewVaultVideo = viewModel::previewVaultVideoOnKeyboard,
                        onApplyVaultVideo = viewModel::downloadAndApplyVaultVideo,
                        onDownloadAllVaultVideos = viewModel::downloadAllVaultVideos,
                        onProbeVaultOrientations = { viewModel.probeRemoteOrientationsIfNeeded(force = true) },
                        onDeleteCachedVaultVideo = viewModel::deleteCachedVaultVideo,
                        onReplayWelcome = { showWelcomeOverlay = true },
                        learnedWords = learnedWords,
                        onClearLearnedWords = viewModel::clearLearnedWords,
                        onCleanTempCache = viewModel::cleanTempCache,
                        onUltraLowLagModeChange = viewModel::setUltraLowLagMode,
                        onToolbarQuickUndoChange = viewModel::setToolbarQuickUndoEnabled,
                        onSpacebarShowWpmChange = viewModel::setSpacebarShowWpm,
                        onCustomVideoPlaybackSpeedChange = viewModel::setCustomVideoPlaybackSpeed,
                        onCustomVideoVignetteChange = viewModel::setCustomVideoVignette,
                        onAutoCorrectSensitivityChange = viewModel::setAutoCorrectSensitivity,
                        onCustomSignatureChange = viewModel::setCustomSignature,
                        onToggleFavoriteEmoji = viewModel::toggleEmojiFavorite,
                        onToggleFavoriteGif = viewModel::toggleFavoriteGif,
                    )

                    AnimatedVisibility(
                        visible = showWelcomeOverlay,
                        enter = fadeIn(animationSpec = tween(220)),
                        exit = fadeOut(animationSpec = tween(420)) + scaleOut(
                            targetScale = 1.04f,
                            animationSpec = tween(420),
                        ),
                    ) {
                        LunaWelcomeOverlay(
                            targetFps = effectiveTargetFps,
                            onFinished = { showWelcomeOverlay = false },
                        )
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            viewModel.refreshImeStatus()
            val prefs = viewModel.preferences.value
            val nightMask = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
            val isDarkContent = isLunaThemeDark(prefs.themeMode, nightMask == android.content.res.Configuration.UI_MODE_NIGHT_YES)
            val effectiveTargetFps = effectiveThemeTargetFps(prefs.themeMode, prefs.animationTargetFps)
            DisplayRefreshHelper.enableHighRefreshRate(window, this, effectiveTargetFps)
            DisplayRefreshHelper.applyImmersiveFullscreen(
                window = window,
                enabled = prefs.autoFullscreen,
                isDarkContent = isDarkContent,
            )
        }
    }
}
