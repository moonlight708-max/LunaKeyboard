package com.example.ime.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.GifBox
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material.icons.filled.KeyboardTab
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.R
import com.example.data.CustomBackgroundType
import com.example.data.KeyShapeStyle
import com.example.data.KeyTapEffect
import com.example.data.KeyboardPreferences
import com.example.data.OneHandedMode
import com.example.dictionary.SuggestionItem
import com.example.ime.KeyboardUiState
import com.example.ime.gif.AnimeGifItem
import com.example.ime.model.ImeActionType
import com.example.ime.model.KeySpec
import com.example.ime.model.KeyboardLayouts
import com.example.ime.model.KeyboardPage
import com.example.ime.model.ShiftState
import com.example.ime.model.SpecialKeyType
import com.example.ime.model.TextEditAction
import com.example.ui.theme.AnimatedThemeBackdrop
import com.example.ui.theme.CustomMediaBackdrop
import com.example.ui.theme.LocalLunaHintFontFamily
import com.example.ui.theme.LocalLunaKeyFontFamily
import com.example.ui.theme.LocalLunaKeyboardColors
import com.example.ui.theme.LocalLunaThemeMode
import com.example.ui.theme.drawKeyTapVisualEffect
import com.example.ui.theme.effectiveThemeTargetFps
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ResponsiveKeyboardMetrics(
    val keyBaseHeight: Dp,
    val numberRowBaseHeight: Dp,
    val horizontalGap: Dp,
    val verticalGap: Dp,
    val horizontalMargin: Dp,
    val row2SideIndent: Dp,
    val letterFontSize: TextUnit,
    val numberFontSize: TextUnit,
    val hintFontSize: TextUnit,
)

@Composable
fun LunaKeyboardView(
    uiState: KeyboardUiState,
    preferences: KeyboardPreferences,
    onCharTyped: (String) -> Unit,
    onSpacePressed: () -> Unit,
    onBackspacePressed: (Boolean) -> Unit,
    onShiftPressed: () -> Unit,
    onEnterPressed: () -> Unit,
    onSuggestionSelected: (SuggestionItem) -> Unit,
    onPageSelected: (KeyboardPage) -> Unit,
    onEmojiSelected: (String) -> Unit,
    onGifSelected: (AnimeGifItem) -> Unit = {},
    onSendGifFallbackLink: (AnimeGifItem) -> Unit = {},
    onQuickPastePressed: () -> Unit = {},
    onDismissQuickPaste: () -> Unit = {},
    onClipboardItemSelected: (String) -> Unit = {},
    onTogglePinClipboardClip: (String) -> Unit = {},
    onDeleteClipboardClip: (String) -> Unit = {},
    onClearClipboardHistory: () -> Unit = {},
    onMoveCursor: (Int) -> Unit = {},
    onTextEditAction: (TextEditAction) -> Unit = {},
    onDeleteWord: () -> Unit = {},
    onUndoPressed: () -> Unit = {},
    onRedoPressed: () -> Unit = {},
    onCommitCalculatedResult: ((String) -> Unit)? = null,
    onToggleFavoriteEmoji: (String) -> Unit = {},
    onToggleFavoriteGif: (AnimeGifItem) -> Unit = {},
    onToggleUltraLowLag: () -> Unit = {},
    onToggleVideoAudio: () -> Unit = {},
    onToggleIncognito: () -> Unit = {},
    onGlobePressed: () -> Unit,
    onSettingsPressed: () -> Unit,
    onOneHandedModeChange: (OneHandedMode) -> Unit = {},
    onTapHaptic: () -> Unit,
    onLongPressHaptic: () -> Unit,
    applyNavigationBarsPadding: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val baseColors = LocalLunaKeyboardColors.current
    val themeMode = LocalLunaThemeMode.current
    val heightScale = preferences.keyboardHeightScale.coerceIn(0.80f, 1.25f)
    val oneHandedMode = preferences.oneHandedMode
    val hasCustomBg = preferences.customBackgroundType != CustomBackgroundType.NONE &&
        preferences.customBackgroundPath.isNotBlank()

    val effectiveColors = remember(
        baseColors,
        hasCustomBg,
        preferences.customKeyAlpha,
        preferences.customTextAlpha,
    ) {
        if (!hasCustomBg) {
            baseColors
        } else {
            val keyAlpha = preferences.customKeyAlpha.coerceIn(0.0f, 0.95f)
            val modAlpha = if (keyAlpha <= 0.02f) 0f else (keyAlpha + 0.08f).coerceAtMost(0.95f)
            val textAlpha = preferences.customTextAlpha.coerceIn(0.30f, 1.0f)
            baseColors.copy(
                deckBackground = Color.Transparent,
                suggestionStripBackground = Color(0x52090D18),
                keyBackground = baseColors.keyBackground.copy(alpha = keyAlpha),
                keyPressedBackground = baseColors.keyPressedBackground.copy(
                    alpha = (keyAlpha + 0.22f).coerceIn(0.24f, 0.98f)
                ),
                modifierKeyBackground = baseColors.modifierKeyBackground.copy(alpha = modAlpha),
                modifierKeyPressedBackground = baseColors.modifierKeyPressedBackground.copy(
                    alpha = (modAlpha + 0.24f).coerceIn(0.26f, 0.98f)
                ),
                accentKeyBackground = baseColors.accentKeyBackground.copy(
                    alpha = (keyAlpha + 0.34f).coerceIn(0.55f, 0.98f)
                ),
                accentKeyPressedBackground = baseColors.accentKeyPressedBackground.copy(
                    alpha = (keyAlpha + 0.44f).coerceIn(0.68f, 1.0f)
                ),
                keyText = baseColors.keyText.copy(alpha = textAlpha),
                modifierKeyText = baseColors.modifierKeyText.copy(alpha = textAlpha),
                accentKeyText = baseColors.accentKeyText.copy(alpha = textAlpha),
                keyHintText = baseColors.keyHintText.copy(alpha = (textAlpha * 0.92f).coerceIn(0.25f, 1.0f)),
                suggestionText = baseColors.suggestionText.copy(alpha = textAlpha),
                spacebarLabel = baseColors.spacebarLabel.copy(alpha = textAlpha),
                suggestionPillBackground = baseColors.suggestionPillBackground.copy(
                    alpha = (keyAlpha + 0.14f).coerceIn(0.18f, 0.88f)
                ),
                divider = Color.White.copy(alpha = 0.14f),
                keyBorderAccent = Color.White.copy(
                    alpha = (0.14f + (1f - keyAlpha) * 0.14f).coerceIn(0.10f, 0.28f)
                ),
            )
        }
    }

    val rootCoordsHolder = remember { arrayOfNulls<LayoutCoordinates>(1) }
    var rootWidthPx by remember { mutableIntStateOf(0) }
    var activeKeyPopup by remember { mutableStateOf<ActiveKeyPopup?>(null) }
    var longPressPopup by remember { mutableStateOf<LongPressPopupState?>(null) }

    val safeKeyboardInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom).union(
        WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
    )

    CompositionLocalProvider(LocalLunaKeyboardColors provides effectiveColors) {
        val colors = LocalLunaKeyboardColors.current
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .onGloballyPositioned { rootCoordsHolder[0] = it }
                .onSizeChanged { rootWidthPx = it.width },
        ) {
            val deckMaxWidth = if (maxWidth > 720.dp) 720.dp else maxWidth
            val effectiveWidth = if (oneHandedMode == OneHandedMode.OFF) deckMaxWidth else deckMaxWidth * 0.84f
            val metrics = remember(effectiveWidth, oneHandedMode) {
                when {
                    effectiveWidth < 330.dp -> ResponsiveKeyboardMetrics(
                        keyBaseHeight = 39.dp,
                        numberRowBaseHeight = 33.dp,
                        horizontalGap = 3.dp,
                        verticalGap = 4.5.dp,
                        horizontalMargin = 3.dp,
                        row2SideIndent = 8.dp,
                        letterFontSize = 17.sp,
                        numberFontSize = 14.5.sp,
                        hintFontSize = 8.sp,
                    )
                    effectiveWidth < 420.dp -> ResponsiveKeyboardMetrics(
                        keyBaseHeight = 43.dp,
                        numberRowBaseHeight = 36.dp,
                        horizontalGap = if (oneHandedMode == OneHandedMode.OFF) 4.dp else 3.dp,
                        verticalGap = 5.5.dp,
                        horizontalMargin = 4.dp,
                        row2SideIndent = 11.dp,
                        letterFontSize = 19.sp,
                        numberFontSize = 16.sp,
                        hintFontSize = 8.5.sp,
                    )
                    else -> ResponsiveKeyboardMetrics(
                        keyBaseHeight = 46.dp,
                        numberRowBaseHeight = 38.dp,
                        horizontalGap = 5.dp,
                        verticalGap = 6.dp,
                        horizontalMargin = 5.dp,
                        row2SideIndent = 14.dp,
                        letterFontSize = 20.sp,
                        numberFontSize = 16.5.sp,
                        hintFontSize = 9.sp,
                    )
                }
            }

            if (hasCustomBg) {
                val videoVolume = if (preferences.customVideoAudioEnabled) {
                    preferences.customVideoVolume.coerceIn(0f, 1f)
                } else {
                    0f
                }
                CustomMediaBackdrop(
                    mediaPath = preferences.customBackgroundPath,
                    mediaType = preferences.customBackgroundType,
                    dimAlpha = preferences.customBackgroundDim,
                    videoVolume = videoVolume,
                    playbackSpeed = preferences.customVideoPlaybackSpeed,
                    vignetteAlpha = preferences.customVideoVignette,
                    scale = preferences.customBackgroundScale,
                    offsetX = preferences.customBackgroundOffsetX,
                    offsetY = preferences.customBackgroundOffsetY,
                    videoFitMode = preferences.customVideoFitMode,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                AnimatedThemeBackdrop(
                    themeMode = themeMode,
                    targetFps = effectiveThemeTargetFps(themeMode, preferences.animationTargetFps),
                    ultraLowLagMode = preferences.ultraLowLagMode,
                    modifier = Modifier.matchParentSize(),
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(bottom = preferences.keyboardBottomPaddingDp.coerceIn(0, 36).dp)
                    .then(
                        if (applyNavigationBarsPadding) {
                            Modifier.windowInsetsPadding(safeKeyboardInsets)
                        } else {
                            Modifier
                        }
                    ),
                verticalAlignment = Alignment.Bottom,
            ) {
                if (oneHandedMode == OneHandedMode.RIGHT) {
                    OneHandedSideDock(
                        oneHandedMode = oneHandedMode,
                        onSwapSide = {
                            onTapHaptic()
                            onOneHandedModeChange(OneHandedMode.LEFT)
                        },
                        onExpandFull = {
                            onTapHaptic()
                            onOneHandedModeChange(OneHandedMode.OFF)
                        },
                        modifier = Modifier.weight(0.16f),
                    )
                }

                Column(
                    modifier = if (oneHandedMode == OneHandedMode.OFF) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier.weight(0.84f)
                    },
                ) {
                SuggestionAndToolbarStrip(
                    uiState = uiState,
                    isIncognito = preferences.incognitoMode,
                    ultraLowLagMode = preferences.ultraLowLagMode,
                    quickUndoEnabled = preferences.toolbarQuickUndoEnabled,
                    hasVideoBackground = preferences.customBackgroundType == CustomBackgroundType.VIDEO &&
                        preferences.customBackgroundPath.isNotBlank(),
                    isVideoAudioEnabled = preferences.customVideoAudioEnabled,
                    onSuggestionSelected = { item ->
                        onTapHaptic()
                        onSuggestionSelected(item)
                    },
                    onQuickPastePressed = {
                        onTapHaptic()
                        onQuickPastePressed()
                    },
                    onDismissQuickPaste = {
                        onTapHaptic()
                        onDismissQuickPaste()
                    },
                    onToggleEmoji = {
                        onTapHaptic()
                        val nextPage = if (uiState.currentPage == KeyboardPage.EMOJI) {
                            KeyboardPage.QWERTY
                        } else {
                            KeyboardPage.EMOJI
                        }
                        onPageSelected(nextPage)
                    },
                    onToggleGif = {
                        onTapHaptic()
                        val nextPage = if (uiState.currentPage == KeyboardPage.GIF) {
                            KeyboardPage.QWERTY
                        } else {
                            KeyboardPage.GIF
                        }
                        onPageSelected(nextPage)
                    },
                    onToggleClipboard = {
                        onTapHaptic()
                        val nextPage = if (uiState.currentPage == KeyboardPage.CLIPBOARD) {
                            KeyboardPage.QWERTY
                        } else {
                            KeyboardPage.CLIPBOARD
                        }
                        onPageSelected(nextPage)
                    },
                    onToggleTextTools = {
                        onTapHaptic()
                        val nextPage = if (uiState.currentPage == KeyboardPage.TEXT_TOOLS) {
                            KeyboardPage.QWERTY
                        } else {
                            KeyboardPage.TEXT_TOOLS
                        }
                        onPageSelected(nextPage)
                    },
                    onUndoPressed = {
                        onTapHaptic()
                        onUndoPressed()
                    },
                    onToggleUltraLowLag = {
                        onTapHaptic()
                        onToggleUltraLowLag()
                    },
                    onToggleVideoAudio = {
                        onTapHaptic()
                        onToggleVideoAudio()
                    },
                    onToggleIncognito = {
                        onTapHaptic()
                        onToggleIncognito()
                    },
                    onOpenSettings = {
                        onTapHaptic()
                        onSettingsPressed()
                    },
                    onReturnToAbc = {
                        onTapHaptic()
                        onPageSelected(KeyboardPage.QWERTY)
                    },
                )

                if (preferences.quickEmojiBarEnabled && uiState.currentPage == KeyboardPage.QWERTY) {
                    QuickEmojiBarStrip(
                        emojis = uiState.recentEmojis.take(10),
                        onEmojiSelected = { emoji ->
                            onTapHaptic()
                            onEmojiSelected(emoji)
                        },
                    )
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }

                val renderPageContent: @Composable (KeyboardPage) -> Unit = { page ->
                    when (page) {
                        KeyboardPage.EMOJI -> {
                            EmojiPickerPanel(
                                recentEmojis = uiState.recentEmojis,
                                pinnedFavorites = preferences.emojiPinnedFavorites,
                                heightScale = heightScale,
                                onEmojiSelected = onEmojiSelected,
                                onToggleFavoriteEmoji = onToggleFavoriteEmoji,
                                onBackspace = onBackspacePressed,
                                onReturnToAbc = { onPageSelected(KeyboardPage.QWERTY) },
                                onTapFeedback = onTapHaptic,
                            )
                        }
                        KeyboardPage.GIF -> {
                            GifPickerPanel(
                                recentGifs = uiState.recentGifs,
                                favoriteGifUrls = preferences.favoriteGifUrls,
                                statusMessage = uiState.gifStatusMessage,
                                fallbackLinkItem = uiState.gifFallbackLinkItem,
                                heightScale = heightScale,
                                targetFps = preferences.animationTargetFps,
                                onGifSelected = onGifSelected,
                                onToggleFavoriteGif = onToggleFavoriteGif,
                                onSendFallbackLink = onSendGifFallbackLink,
                                onBackspace = onBackspacePressed,
                                onReturnToAbc = { onPageSelected(KeyboardPage.QWERTY) },
                                onTapFeedback = onTapHaptic,
                            )
                        }
                        KeyboardPage.CLIPBOARD -> {
                            ClipboardPanel(
                                items = uiState.clipboardHistory,
                                pinnedClips = preferences.pinnedClipboardClips,
                                heightScale = heightScale,
                                onClipSelected = onClipboardItemSelected,
                                onTogglePinClip = onTogglePinClipboardClip,
                                onDeleteClip = onDeleteClipboardClip,
                                onClearAll = onClearClipboardHistory,
                                onBackspace = onBackspacePressed,
                                onReturnToAbc = { onPageSelected(KeyboardPage.QWERTY) },
                                onTapFeedback = onTapHaptic,
                            )
                        }
                        KeyboardPage.TEXT_TOOLS -> {
                            TextToolsPanel(
                                heightScale = heightScale,
                                textShortcuts = preferences.textShortcuts,
                                canUndo = uiState.canUndo,
                                canRedo = uiState.canRedo,
                                sessionWpm = uiState.sessionWpm,
                                hasSignature = preferences.customSignature.isNotBlank(),
                                onMoveCursor = onMoveCursor,
                                onTextEditAction = onTextEditAction,
                                onUndoPressed = onUndoPressed,
                                onRedoPressed = onRedoPressed,
                                onInsertSnippet = onCommitCalculatedResult ?: onCharTyped,
                                onDeleteWord = onDeleteWord,
                                onBackspace = onBackspacePressed,
                                onReturnToAbc = { onPageSelected(KeyboardPage.QWERTY) },
                                onTapFeedback = onTapHaptic,
                            )
                        }
                        else -> {
                            val rows = remember(
                                page,
                                preferences.showNumberRow,
                                uiState.showGlobeKey,
                            ) {
                                when (page) {
                                    KeyboardPage.QWERTY -> KeyboardLayouts.qwertyRows(
                                        showNumberRow = preferences.showNumberRow,
                                        showGlobeKey = uiState.showGlobeKey,
                                    )
                                    KeyboardPage.SYMBOLS_PRIMARY -> KeyboardLayouts.symbolsPrimaryRows
                                    KeyboardPage.SYMBOLS_SECONDARY -> KeyboardLayouts.symbolsSecondaryRows
                                    KeyboardPage.EMOJI,
                                    KeyboardPage.GIF,
                                    KeyboardPage.CLIPBOARD,
                                    KeyboardPage.TEXT_TOOLS -> emptyList()
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = metrics.horizontalMargin, vertical = 5.dp),
                                verticalArrangement = Arrangement.spacedBy(metrics.verticalGap * heightScale),
                            ) {
                                rows.forEachIndexed { rowIndex, rowKeys ->
                                    key(page, rowIndex) {
                                        val isCompactRow2 = page == KeyboardPage.QWERTY &&
                                            ((preferences.showNumberRow && rowIndex == 2) ||
                                                (!preferences.showNumberRow && rowIndex == 1))
                                        val isNumberRow = (page == KeyboardPage.QWERTY &&
                                            preferences.showNumberRow && rowIndex == 0) ||
                                            (page == KeyboardPage.SYMBOLS_PRIMARY && rowIndex == 0)

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = if (isCompactRow2) metrics.row2SideIndent else 0.dp),
                                            horizontalArrangement = Arrangement.spacedBy(metrics.horizontalGap),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            rowKeys.forEach { keySpec ->
                                                val specId = when (keySpec) {
                                                    is KeySpec.CharKey -> keySpec.id
                                                    is KeySpec.ActionKey -> keySpec.id
                                                }
                                                key(specId) {
                                                    KeyButton(
                                                        keySpec = keySpec,
                                                        shiftState = uiState.shiftState,
                                                        imeAction = uiState.imeAction,
                                                        sessionWpm = uiState.sessionWpm,
                                                        spacebarShowWpm = preferences.spacebarShowWpm,
                                                        ultraLowLagMode = preferences.ultraLowLagMode,
                                                        isNumberRow = isNumberRow,
                                                        heightScale = heightScale,
                                                        metrics = metrics,
                                                        keyShapeStyle = preferences.keyShapeStyle,
                                                        keyBorderGlowEnabled = preferences.keyBorderGlowEnabled,
                                                        keyTapEffect = preferences.keyTapEffect,
                                                        showKeyHints = preferences.showKeyHints,
                                                        swipeUpForHintEnabled = preferences.swipeUpForHintEnabled,
                                                        longPressDelayMs = preferences.longPressDelayMs,
                                                        keyPopupEnabled = preferences.keyPopupEnabled,
                                                        swipeBackspaceDeletesWord = preferences.swipeBackspaceDeletesWord,
                                                        spacebarCursorSensitivity = preferences.spacebarCursorSensitivity,
                                                        rootCoordinatesProvider = { rootCoordsHolder[0] },
                                                        onShowPreview = { activeKeyPopup = it },
                                                        onShowLongPress = { longPressPopup = it },
                                                        onTapHaptic = onTapHaptic,
                                                        onLongPressHaptic = onLongPressHaptic,
                                                        onCharCommitted = onCharTyped,
                                                        onSpacePressed = onSpacePressed,
                                                        onBackspacePressed = onBackspacePressed,
                                                        onDeleteWord = onDeleteWord,
                                                        onShiftPressed = onShiftPressed,
                                                        onEnterPressed = onEnterPressed,
                                                        onPageSelected = onPageSelected,
                                                        onMoveCursor = onMoveCursor,
                                                        onGlobePressed = onGlobePressed,
                                                        modifier = Modifier.weight(keySpec.weight),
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

                if (preferences.ultraLowLagMode) {
                    renderPageContent(uiState.currentPage)
                } else {
                    AnimatedContent(
                        targetState = uiState.currentPage,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(140)) +
                                slideInVertically(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                    initialOffsetY = { it / 14 },
                                )) togetherWith (fadeOut(animationSpec = tween(110)) +
                                slideOutVertically(
                                    animationSpec = tween(110),
                                    targetOffsetY = { -it / 18 },
                                ))
                        },
                        label = "keyboard_page_transition",
                    ) { page ->
                        renderPageContent(page)
                    }
                }
            }

            if (oneHandedMode == OneHandedMode.LEFT) {
                OneHandedSideDock(
                    oneHandedMode = oneHandedMode,
                    onSwapSide = {
                        onTapHaptic()
                        onOneHandedModeChange(OneHandedMode.RIGHT)
                    },
                    onExpandFull = {
                        onTapHaptic()
                        onOneHandedModeChange(OneHandedMode.OFF)
                    },
                    modifier = Modifier.weight(0.16f),
                )
            }
        }

        // Floating overlays rendered above keys
        KeyPreviewPopupOverlay(
            popup = if (longPressPopup == null) activeKeyPopup else null,
            rootWidthPx = rootWidthPx,
        )
        LongPressPopupOverlay(
            popup = longPressPopup,
            rootWidthPx = rootWidthPx,
        )
        }
    }
}

@Composable
private fun OneHandedSideDock(
    oneHandedMode: OneHandedMode,
    onSwapSide: () -> Unit,
    onExpandFull: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val dockBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)
    val cloverBrush = remember(colors.modifierKeyBackground, colors.keyBackground) {
        Brush.linearGradient(
            colors = listOf(
                colors.modifierKeyBackground.copy(alpha = 0.96f),
                colors.keyBackground.copy(alpha = 0.88f),
            )
        )
    }
    val octaBrush = remember(colors.accentKeyBackground) {
        Brush.linearGradient(
            colors = listOf(
                lerp(colors.accentKeyBackground, Color.White, 0.14f),
                colors.accentKeyBackground,
            )
        )
    }
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(LunaSoftCloverShape)
                .background(cloverBrush)
                .border(0.75.dp, dockBorder, LunaSoftCloverShape)
                .clickable(onClick = onExpandFull)
                .testTag("one_handed_expand_button"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.OpenInFull,
                contentDescription = "Expand to full keyboard",
                tint = colors.modifierKeyText,
                modifier = Modifier.size(20.dp),
            )
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(LunaSoftOctaBadgeShape)
                .background(octaBrush)
                .border(0.75.dp, Color.White.copy(alpha = 0.28f), LunaSoftOctaBadgeShape)
                .clickable(onClick = onSwapSide)
                .testTag("one_handed_swap_button"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (oneHandedMode == OneHandedMode.LEFT) {
                    Icons.AutoMirrored.Filled.KeyboardArrowRight
                } else {
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft
                },
                contentDescription = "Switch keyboard side",
                tint = colors.accentKeyText,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

// Signature Luna organic 4-lobe rounded squircle badge (distinct from 10-point gear cookies)
private class LunaPetalBadgeShape(
    private val lobes: Int = 4,
    private val depthRatio: Float = 0.085f,
    private val phaseOffsetRad: Double = PI / 4.0,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val baseRadius = minOf(size.width, size.height) * 0.5f
        val steps = 64
        val path = Path()
        for (i in 0..steps) {
            val angle = (2.0 * PI * i) / steps
            val wave = cos(lobes * (angle - phaseOffsetRad)).toFloat()
            val radius = baseRadius * (1f - depthRatio + depthRatio * wave)
            val x = cx + radius * cos(angle).toFloat()
            val y = cy + radius * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

private val LunaSoftCloverShape = LunaPetalBadgeShape(lobes = 4, depthRatio = 0.09f, phaseOffsetRad = PI / 4.0)
private val LunaSoftOctaBadgeShape = LunaPetalBadgeShape(lobes = 6, depthRatio = 0.065f, phaseOffsetRad = 0.0)

@Composable
private fun SuggestionAndToolbarStrip(
    uiState: KeyboardUiState,
    isIncognito: Boolean,
    ultraLowLagMode: Boolean,
    quickUndoEnabled: Boolean,
    hasVideoBackground: Boolean,
    isVideoAudioEnabled: Boolean,
    onSuggestionSelected: (SuggestionItem) -> Unit,
    onQuickPastePressed: () -> Unit,
    onDismissQuickPaste: () -> Unit,
    onToggleEmoji: () -> Unit,
    onToggleGif: () -> Unit,
    onToggleClipboard: () -> Unit,
    onToggleTextTools: () -> Unit,
    onUndoPressed: () -> Unit,
    onToggleUltraLowLag: () -> Unit,
    onToggleVideoAudio: () -> Unit,
    onToggleIncognito: () -> Unit,
    onOpenSettings: () -> Unit,
    onReturnToAbc: () -> Unit,
) {
    val colors = LocalLunaKeyboardColors.current
    val keyFont = LocalLunaKeyFontFamily.current
    val hintFont = LocalLunaHintFontFamily.current

    val hasInlineOverlay = uiState.isPasswordField ||
        uiState.suggestions.isNotEmpty() ||
        uiState.quickPasteClip != null
    var forceToolsDock by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.suggestions, uiState.quickPasteClip, uiState.isPasswordField) {
        if (!hasInlineOverlay) {
            forceToolsDock = false
        }
    }

    val showIconDock = !hasInlineOverlay || forceToolsDock || uiState.currentPage != KeyboardPage.QWERTY
    val isInSubPanel = uiState.currentPage != KeyboardPage.QWERTY
    val leftIconRotation by animateFloatAsState(
        targetValue = if (isInSubPanel || forceToolsDock) 180f else 0f,
        animationSpec = if (ultraLowLagMode) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
        label = "toolbar_left_chevron_rotation",
    )

    val leftBadgeBrush = remember(colors.modifierKeyBackground, colors.keyBackground) {
        Brush.linearGradient(
            colors = listOf(
                colors.modifierKeyBackground.copy(alpha = 0.96f),
                colors.keyBackground.copy(alpha = 0.88f),
            )
        )
    }
    val centerCapsuleBrush = remember(colors.modifierKeyBackground, colors.suggestionPillBackground) {
        Brush.horizontalGradient(
            colors = listOf(
                colors.modifierKeyBackground.copy(alpha = 0.86f),
                colors.suggestionPillBackground.copy(alpha = 0.92f),
                colors.modifierKeyBackground.copy(alpha = 0.86f),
            )
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(colors.suggestionStripBackground)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left Luna Squircle-Clover Badge: Quick Dock / Back / Text Tools toggle
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(LunaSoftCloverShape)
                .background(leftBadgeBrush)
                .border(0.75.dp, colors.keyBorderAccent, LunaSoftCloverShape)
                .clickable {
                    when {
                        isInSubPanel -> onReturnToAbc()
                        hasInlineOverlay -> forceToolsDock = !forceToolsDock
                        else -> onToggleTextTools()
                    }
                }
                .testTag("strip_dock_toggle_button"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = when {
                    hasInlineOverlay && !forceToolsDock && !isInSubPanel -> Icons.Filled.Apps
                    else -> Icons.Filled.KeyboardArrowUp
                },
                contentDescription = if (isInSubPanel) "Back to keyboard" else "Toggle toolbar",
                tint = colors.modifierKeyText,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        if (!(hasInlineOverlay && !forceToolsDock && !isInSubPanel)) {
                            rotationZ = leftIconRotation
                        }
                    },
            )
        }

        // Center Floating Frosted Capsule (holds Icons OR Typing Suggestions / Quick Paste)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(50))
                .background(centerCapsuleBrush)
                .border(0.75.dp, colors.keyBorderAccent, RoundedCornerShape(50))
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            val renderCapsuleBody: @Composable (Boolean) -> Unit = { displayIcons ->
                if (displayIcons) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CapsuleToolbarIcon(
                            icon = Icons.Filled.EmojiEmotions,
                            contentDescription = stringResource(R.string.cd_emoji),
                            active = uiState.currentPage == KeyboardPage.EMOJI,
                            onClick = onToggleEmoji,
                            testTag = "strip_emoji_button",
                        )
                        CapsuleToolbarIcon(
                            icon = Icons.Filled.ContentPaste,
                            contentDescription = stringResource(R.string.cd_clipboard),
                            active = uiState.currentPage == KeyboardPage.CLIPBOARD,
                            onClick = onToggleClipboard,
                            testTag = "strip_clipboard_button",
                        )
                        CapsuleToolbarIcon(
                            icon = Icons.Filled.OpenWith,
                            contentDescription = stringResource(R.string.cd_text_tools),
                            active = uiState.currentPage == KeyboardPage.TEXT_TOOLS,
                            onClick = onToggleTextTools,
                            testTag = "strip_text_tools_button",
                        )
                        if (quickUndoEnabled && uiState.canUndo) {
                            CapsuleToolbarIcon(
                                icon = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = stringResource(R.string.cd_undo),
                                active = false,
                                onClick = onUndoPressed,
                                testTag = "strip_undo_button",
                            )
                        }
                        if (hasVideoBackground) {
                            CapsuleToolbarIcon(
                                icon = if (isVideoAudioEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                                contentDescription = stringResource(R.string.cd_video_sound),
                                active = isVideoAudioEnabled,
                                onClick = onToggleVideoAudio,
                                testTag = "strip_video_audio_button",
                            )
                        }
                        CapsuleToolbarIcon(
                            icon = Icons.Filled.Bolt,
                            contentDescription = "Zero-lag Turbo mode",
                            active = ultraLowLagMode,
                            onClick = onToggleUltraLowLag,
                            testTag = "strip_turbo_button",
                        )
                        CapsuleToolbarIcon(
                            icon = if (isIncognito) Icons.Filled.VisibilityOff else Icons.Outlined.VisibilityOff,
                            contentDescription = stringResource(R.string.cd_incognito),
                            active = isIncognito,
                            onClick = onToggleIncognito,
                            testTag = "strip_incognito_button",
                        )
                        CapsuleToolbarIcon(
                            icon = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            active = false,
                            onClick = onOpenSettings,
                            testTag = "strip_settings_button",
                        )
                    }
                } else if (uiState.isPasswordField) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Password mode • Suggestions paused",
                            color = colors.keyHintText,
                            fontFamily = hintFont,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else if (uiState.suggestions.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        uiState.suggestions.take(3).forEachIndexed { index, item ->
                            val display = when {
                                item.isMathResult -> "= ${item.text}"
                                item.isShortcut -> "⚡ ${item.text}"
                                item.isRawKeep -> "\"${item.text}\""
                                else -> item.text
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        when {
                                            item.isMathResult -> colors.accentKeyBackground.copy(alpha = 0.24f)
                                            item.isAutoCorrect -> colors.suggestionAutoCorrectBackground
                                            else -> colors.keyBackground.copy(alpha = 0.55f)
                                        }
                                    )
                                    .then(
                                        if (item.isMathResult) {
                                            Modifier.border(0.75.dp, colors.accentKeyBackground, RoundedCornerShape(50))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onSuggestionSelected(item) }
                                    .padding(horizontal = 8.dp)
                                    .testTag("suggestion_pill_$index"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    if (item.isMathResult) {
                                        Icon(
                                            imageVector = Icons.Filled.Calculate,
                                            contentDescription = null,
                                            tint = colors.accentKeyBackground,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                    Text(
                                        text = display,
                                        color = colors.suggestionText,
                                        fontFamily = keyFont,
                                        fontWeight = if (item.isAutoCorrect || item.isMathResult) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                } else if (uiState.quickPasteClip != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onQuickPastePressed)
                            .padding(start = 10.dp, end = 4.dp)
                            .testTag("quick_paste_bar"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentPaste,
                            contentDescription = null,
                            tint = colors.accentKeyBackground,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = uiState.quickPasteClip.replace('\n', ' '),
                            color = colors.suggestionText,
                            fontFamily = hintFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onDismissQuickPaste,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("dismiss_quick_paste_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss paste",
                                tint = colors.keyHintText,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            if (ultraLowLagMode) {
                renderCapsuleBody(showIconDock)
            } else {
                AnimatedContent(
                    targetState = showIconDock,
                    transitionSpec = {
                        (fadeIn(tween(150)) + scaleIn(initialScale = 0.96f, animationSpec = tween(150))) togetherWith
                            (fadeOut(tween(110)) + scaleOut(targetScale = 0.96f, animationSpec = tween(110)))
                    },
                    label = "toolbar_capsule_content",
                ) { displayIcons ->
                    renderCapsuleBody(displayIcons)
                }
            }
        }

        // Right Glowing Luna Accent Badge: Anime GIF Hub
        val gifActive = uiState.currentPage == KeyboardPage.GIF
        val gifBadgeBrush = remember(colors.accentKeyBackground, gifActive) {
            Brush.linearGradient(
                colors = listOf(
                    lerp(colors.accentKeyBackground, Color.White, if (gifActive) 0.24f else 0.12f),
                    colors.accentKeyBackground,
                )
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(LunaSoftOctaBadgeShape)
                .background(gifBadgeBrush)
                .border(
                    width = if (gifActive) 1.5.dp else 0.75.dp,
                    color = if (gifActive) colors.accentKeyText.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.28f),
                    shape = LunaSoftOctaBadgeShape,
                )
                .clickable(onClick = onToggleGif)
                .testTag("strip_gif_button"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.GifBox,
                contentDescription = stringResource(R.string.cd_gif),
                tint = colors.accentKeyText,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun CapsuleToolbarIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = LocalLunaKeyboardColors.current
    Box(
        modifier = Modifier
            .size(31.dp)
            .clip(CircleShape)
            .background(
                if (active) colors.accentKeyBackground.copy(alpha = 0.22f) else Color.Transparent
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) colors.accentKeyBackground else colors.modifierKeyText,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun QuickEmojiBarStrip(
    emojis: List<String>,
    onEmojiSelected: (String) -> Unit,
) {
    val colors = LocalLunaKeyboardColors.current
    val pillBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag("quick_emoji_bar"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        emojis.forEachIndexed { idx, emoji ->
            Box(
                modifier = Modifier
                    .height(29.dp)
                    .widthIn(min = 36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.suggestionPillBackground.copy(alpha = 0.78f))
                    .border(0.75.dp, pillBorder, RoundedCornerShape(50))
                    .clickable { onEmojiSelected(emoji) }
                    .padding(horizontal = 8.dp)
                    .testTag("quick_emoji_item_$idx"),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = emoji, fontSize = 15.5.sp)
            }
        }
    }
}

@Composable
private fun KeyButton(
    keySpec: KeySpec,
    shiftState: ShiftState,
    imeAction: ImeActionType,
    sessionWpm: Int,
    spacebarShowWpm: Boolean,
    ultraLowLagMode: Boolean,
    isNumberRow: Boolean,
    heightScale: Float,
    metrics: ResponsiveKeyboardMetrics,
    keyShapeStyle: KeyShapeStyle,
    keyBorderGlowEnabled: Boolean,
    keyTapEffect: KeyTapEffect,
    showKeyHints: Boolean,
    swipeUpForHintEnabled: Boolean,
    longPressDelayMs: Int,
    keyPopupEnabled: Boolean,
    swipeBackspaceDeletesWord: Boolean,
    spacebarCursorSensitivity: Float,
    rootCoordinatesProvider: () -> LayoutCoordinates?,
    onShowPreview: (ActiveKeyPopup?) -> Unit,
    onShowLongPress: (LongPressPopupState?) -> Unit,
    onTapHaptic: () -> Unit,
    onLongPressHaptic: () -> Unit,
    onCharCommitted: (String) -> Unit,
    onSpacePressed: () -> Unit,
    onBackspacePressed: (Boolean) -> Unit,
    onDeleteWord: () -> Unit,
    onShiftPressed: () -> Unit,
    onEnterPressed: () -> Unit,
    onPageSelected: (KeyboardPage) -> Unit,
    onMoveCursor: (Int) -> Unit,
    onGlobePressed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val keyFont = LocalLunaKeyFontFamily.current
    val hintFont = LocalLunaHintFontFamily.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var isPressed by remember { mutableStateOf(false) }
    var isSpaceSliding by remember { mutableStateOf(false) }
    val keyCoordsHolder = remember { arrayOfNulls<LayoutCoordinates>(1) }

    val displayLabel = when (keySpec) {
        is KeySpec.CharKey -> if (shiftState != ShiftState.OFF) keySpec.shiftLabel else keySpec.primary
        is KeySpec.ActionKey -> keySpec.label
    }

    val currentKeySpec by rememberUpdatedState(keySpec)
    val currentDisplayLabel by rememberUpdatedState(displayLabel)
    val currentTapEffect by rememberUpdatedState(keyTapEffect)
    val currentUltraLowLag by rememberUpdatedState(ultraLowLagMode)
    val currentLongPressDelayMs by rememberUpdatedState(longPressDelayMs.coerceIn(200, 560))
    val currentPopupEnabled by rememberUpdatedState(keyPopupEnabled)
    val currentSwipeUpForHint by rememberUpdatedState(swipeUpForHintEnabled)
    val currentTapHaptic by rememberUpdatedState(onTapHaptic)
    val currentLongPressHaptic by rememberUpdatedState(onLongPressHaptic)
    val currentOnCharCommitted by rememberUpdatedState(onCharCommitted)
    val currentOnSpacePressed by rememberUpdatedState(onSpacePressed)
    val currentOnBackspacePressed by rememberUpdatedState(onBackspacePressed)
    val currentOnDeleteWord by rememberUpdatedState(onDeleteWord)
    val currentSwipeBackspace by rememberUpdatedState(swipeBackspaceDeletesWord)
    val currentSpacebarSensitivity by rememberUpdatedState(spacebarCursorSensitivity.coerceIn(0.6f, 2.0f))
    val currentOnShiftPressed by rememberUpdatedState(onShiftPressed)
    val currentOnEnterPressed by rememberUpdatedState(onEnterPressed)
    val currentOnPageSelected by rememberUpdatedState(onPageSelected)
    val currentOnMoveCursor by rememberUpdatedState(onMoveCursor)
    val currentOnGlobePressed by rememberUpdatedState(onGlobePressed)

    val isAction = keySpec is KeySpec.ActionKey
    val isAccent = keySpec is KeySpec.ActionKey && keySpec.type == SpecialKeyType.ENTER
    val isShiftActive = keySpec is KeySpec.ActionKey &&
        keySpec.type == SpecialKeyType.SHIFT &&
        shiftState != ShiftState.OFF

    val baseBackgroundColor = when {
        isAccent -> colors.accentKeyBackground
        isShiftActive -> colors.accentKeyBackground
        isAction && keySpec.type == SpecialKeyType.SPACE -> colors.keyBackground
        isAction -> colors.modifierKeyBackground
        else -> colors.keyBackground
    }
    val pressedBackgroundColor = when {
        isAccent -> colors.accentKeyPressedBackground
        isShiftActive -> colors.accentKeyPressedBackground
        isAction && keySpec.type == SpecialKeyType.SPACE -> colors.keyPressedBackground
        isAction -> colors.modifierKeyPressedBackground
        else -> colors.keyPressedBackground
    }

    val isTranslucentKey = baseBackgroundColor.alpha < 0.95f
    val isTransparentCustomKey = baseBackgroundColor.alpha <= 0.02f
    val isGlassStyle = keyShapeStyle == KeyShapeStyle.FLOATING_GLASS
    val isCapsuleKey = isAction && keyShapeStyle != KeyShapeStyle.SHARP
    val keyShape = remember(keyShapeStyle, isCapsuleKey) {
        if (isCapsuleKey) RoundedCornerShape(50) else RoundedCornerShape(keyShapeStyle.cornerDp.dp)
    }
    val cornerRadiusPx = with(density) {
        (if (isCapsuleKey) 22.dp else keyShapeStyle.cornerDp.dp).toPx()
    }
    val borderColor = when {
        isAccent || isShiftActive -> Color.White.copy(alpha = if (isTranslucentKey) 0.28f else 0.34f)
        keyBorderGlowEnabled -> colors.glowAccent.copy(alpha = if (isTranslucentKey) 0.48f else 0.55f)
        colors.keyBorderAccent != Color.Transparent -> colors.keyBorderAccent
        isGlassStyle -> Color.White.copy(alpha = if (isTranslucentKey) 0.22f else 0.11f)
        isCapsuleKey -> colors.divider.copy(alpha = if (isTranslucentKey) 0.35f else 0.65f)
        isTranslucentKey -> Color.White.copy(alpha = 0.16f)
        else -> Color.Transparent
    }
    val glowBorderBrush = remember(colors.glowAccent, colors.secondaryGlowAccent, keyBorderGlowEnabled) {
        if (keyBorderGlowEnabled) {
            Brush.linearGradient(
                colors = listOf(
                    colors.glowAccent.copy(alpha = 0.62f),
                    colors.secondaryGlowAccent.copy(alpha = 0.44f),
                )
            )
        } else {
            null
        }
    }
    val restingGlassBrush = remember(baseBackgroundColor, isCapsuleKey, isGlassStyle, isAction) {
        if (isCapsuleKey || isGlassStyle) {
            val highlightRatio = if (isAction) 0.055f else 0.038f
            val topTint = lerp(baseBackgroundColor, Color.White, highlightRatio).copy(alpha = baseBackgroundColor.alpha)
            Brush.verticalGradient(colors = listOf(topTint, baseBackgroundColor))
        } else {
            null
        }
    }

    val pressAnim = remember { Animatable(0f) }
    LaunchedEffect(isPressed, ultraLowLagMode) {
        val target = if (isPressed) 1f else 0f
        if (pressAnim.value == target) return@LaunchedEffect
        if (ultraLowLagMode) {
            pressAnim.snapTo(target)
        } else if (isPressed) {
            pressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 32),
            )
        } else {
            pressAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.56f,
                    stiffness = 1050f,
                ),
            )
        }
    }

    val keyHeight = ((if (isNumberRow) metrics.numberRowBaseHeight else metrics.keyBaseHeight) * heightScale.coerceIn(0.80f, 1.25f))
        .coerceIn(30.dp, 60.dp)
    val cellWidthPx = with(density) { 40.dp.toPx() }
    val pressDepthPx = with(density) { 2.dp.toPx() }

    Box(
        modifier = modifier
            .height(keyHeight)
            .graphicsLayer {
                val p = pressAnim.value
                scaleX = 1f - 0.068f * p
                scaleY = 1f - 0.082f * p
                translationY = p * pressDepthPx
            }
            .clip(keyShape)
            .then(
                when {
                    glowBorderBrush != null && !isAccent && !isShiftActive -> Modifier.border(
                        width = 1.dp,
                        brush = glowBorderBrush,
                        shape = keyShape,
                    )
                    borderColor != Color.Transparent -> Modifier.border(0.75.dp, borderColor, keyShape)
                    else -> Modifier
                }
            )
            .drawBehind {
                val p = pressAnim.value.coerceIn(0f, 1f)
                val bg = if (p <= 0.005f) {
                    baseBackgroundColor
                } else {
                    lerp(baseBackgroundColor, pressedBackgroundColor, p)
                }
                if (!isTransparentCustomKey || p > 0.005f) {
                    when {
                        currentUltraLowLag -> drawRect(color = bg)
                        isAccent || isShiftActive -> {
                            val topLum = lerp(bg, Color.White, 0.16f * (1f - p)).copy(alpha = bg.alpha)
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(topLum, bg),
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height),
                                )
                            )
                        }
                        (isCapsuleKey || isGlassStyle) && p <= 0.005f && restingGlassBrush != null -> {
                            drawRect(brush = restingGlassBrush)
                        }
                        isCapsuleKey || isGlassStyle -> {
                            val highlightRatio = if (isAction) 0.055f else 0.038f
                            val topTint = lerp(bg, Color.White, highlightRatio * (1f - p)).copy(alpha = bg.alpha)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(topTint, bg),
                                )
                            )
                        }
                        else -> drawRect(color = bg)
                    }
                }
                if (isGlassStyle && !isAccent && !isShiftActive && !isTransparentCustomKey && p < 0.75f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.10f * (1f - p)),
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx()),
                    )
                }
                if (!isTranslucentKey && p < 0.85f) {
                    val shadowStripPx = 1.25.dp.toPx()
                    drawRect(
                        color = colors.keyShadow.copy(alpha = 0.72f),
                        topLeft = Offset(0f, size.height - shadowStripPx),
                        size = androidx.compose.ui.geometry.Size(size.width, shadowStripPx),
                    )
                }
                if (p > 0.01f && !currentUltraLowLag) {
                    drawKeyTapVisualEffect(
                        effect = currentTapEffect,
                        progress = p,
                        cornerRadiusPx = cornerRadiusPx,
                        primaryGlow = colors.glowAccent,
                        secondaryGlow = colors.secondaryGlowAccent,
                    )
                }
            }
            .onGloballyPositioned { keyCoordsHolder[0] = it }
            .pointerInput(keySpec.let { if (it is KeySpec.CharKey) it.id else (it as KeySpec.ActionKey).id }) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    currentTapHaptic()

                    val boundsInRoot = computeBoundsInRoot(keyCoordsHolder[0], rootCoordinatesProvider())
                    val spec = currentKeySpec

                    if (spec is KeySpec.CharKey && currentPopupEnabled && boundsInRoot != null) {
                        onShowPreview(ActiveKeyPopup(currentDisplayLabel, boundsInRoot))
                    }

                    var longPressTriggered = false
                    var selectedLongPressIdx = 0
                    val longPressOptions = if (spec is KeySpec.CharKey) spec.longPressChars else emptyList()

                    val timerJob = scope.launch {
                        if (spec is KeySpec.ActionKey && spec.type == SpecialKeyType.BACKSPACE) {
                            currentOnBackspacePressed(false)
                            delay(380L)
                            while (true) {
                                currentOnBackspacePressed(true)
                                delay(55L)
                            }
                        } else if (spec is KeySpec.CharKey && longPressOptions.isNotEmpty()) {
                            delay(currentLongPressDelayMs.toLong())
                            if (boundsInRoot != null) {
                                longPressTriggered = true
                                currentLongPressHaptic()
                                onShowPreview(null)
                                onShowLongPress(
                                    LongPressPopupState(
                                        options = longPressOptions,
                                        selectedIndex = 0,
                                        keyBoundsInRoot = boundsInRoot,
                                    )
                                )
                            }
                        }
                    }

                    if (spec is KeySpec.ActionKey && spec.type == SpecialKeyType.BACKSPACE) {
                        val swipeWordThresholdPx = with(density) { 38.dp.toPx() }
                        var swipedWord = false
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            val deltaX = change.position.x - down.position.x
                            if (currentSwipeBackspace && !swipedWord && deltaX <= -swipeWordThresholdPx) {
                                swipedWord = true
                                timerJob.cancel()
                                currentLongPressHaptic()
                                currentOnDeleteWord()
                            }
                        }
                        timerJob.cancel()
                        isPressed = false
                    } else {
                        var releasedCleanly = false
                        var spaceSlideStepsEmitted = 0
                        var swipedUpHint = false
                        val spaceSlideThresholdPx = with(density) { 18.dp.toPx() }
                        val spaceStepPx = with(density) { (14f / currentSpacebarSensitivity).dp.toPx() }
                        val swipeUpThresholdPx = with(density) { 22.dp.toPx() }
                        val swipeUpHint = (spec as? KeySpec.CharKey)?.hint?.takeIf { it.isNotEmpty() }

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                releasedCleanly = true
                                break
                            }
                            if (spec is KeySpec.ActionKey && spec.type == SpecialKeyType.SPACE) {
                                val deltaX = change.position.x - down.position.x
                                if (!isSpaceSliding && kotlin.math.abs(deltaX) > spaceSlideThresholdPx) {
                                    isSpaceSliding = true
                                    currentLongPressHaptic()
                                }
                                if (isSpaceSliding) {
                                    val targetSteps = (deltaX / spaceStepPx).toInt()
                                    val diff = targetSteps - spaceSlideStepsEmitted
                                    if (diff != 0) {
                                        currentOnMoveCursor(diff)
                                        spaceSlideStepsEmitted = targetSteps
                                    }
                                }
                            } else if (longPressTriggered && longPressOptions.isNotEmpty()) {
                                val deltaX = change.position.x - down.position.x
                                val stepOffset = (deltaX / cellWidthPx).toInt()
                                val nextIdx = stepOffset.coerceIn(0, longPressOptions.lastIndex)
                                if (nextIdx != selectedLongPressIdx && boundsInRoot != null) {
                                    selectedLongPressIdx = nextIdx
                                    onShowLongPress(
                                        LongPressPopupState(
                                            options = longPressOptions,
                                            selectedIndex = selectedLongPressIdx,
                                            keyBoundsInRoot = boundsInRoot,
                                        )
                                    )
                                }
                            } else if (currentSwipeUpForHint && swipeUpHint != null) {
                                val deltaY = change.position.y - down.position.y
                                val deltaX = change.position.x - down.position.x
                                val nextSwipeUp = deltaY <= -swipeUpThresholdPx &&
                                    kotlin.math.abs(deltaX) < kotlin.math.abs(deltaY) * 1.1f
                                if (nextSwipeUp != swipedUpHint) {
                                    swipedUpHint = nextSwipeUp
                                    if (nextSwipeUp) {
                                        timerJob.cancel()
                                        if (currentPopupEnabled && boundsInRoot != null) {
                                            onShowPreview(ActiveKeyPopup(swipeUpHint, boundsInRoot))
                                        }
                                    } else if (currentPopupEnabled && boundsInRoot != null) {
                                        onShowPreview(ActiveKeyPopup(currentDisplayLabel, boundsInRoot))
                                    }
                                }
                            }
                        }
                        val wasSpaceSliding = isSpaceSliding
                        isSpaceSliding = false
                        timerJob.cancel()
                        isPressed = false
                        onShowPreview(null)
                        onShowLongPress(null)

                        if (releasedCleanly) {
                            if (longPressTriggered && longPressOptions.isNotEmpty()) {
                                currentOnCharCommitted(longPressOptions[selectedLongPressIdx])
                            } else if (swipedUpHint && swipeUpHint != null) {
                                currentOnCharCommitted(swipeUpHint)
                            } else if (!wasSpaceSliding) {
                                when (spec) {
                                    is KeySpec.CharKey -> currentOnCharCommitted(currentDisplayLabel)
                                    is KeySpec.ActionKey -> when (spec.type) {
                                        SpecialKeyType.SHIFT -> currentOnShiftPressed()
                                        SpecialKeyType.BACKSPACE -> Unit
                                        SpecialKeyType.SYMBOLS_PRIMARY -> currentOnPageSelected(KeyboardPage.SYMBOLS_PRIMARY)
                                        SpecialKeyType.SYMBOLS_SECONDARY -> currentOnPageSelected(KeyboardPage.SYMBOLS_SECONDARY)
                                        SpecialKeyType.ABC -> currentOnPageSelected(KeyboardPage.QWERTY)
                                        SpecialKeyType.EMOJI -> currentOnPageSelected(KeyboardPage.EMOJI)
                                        SpecialKeyType.GLOBE -> currentOnGlobePressed()
                                        SpecialKeyType.SPACE -> currentOnSpacePressed()
                                        SpecialKeyType.ENTER -> currentOnEnterPressed()
                                    }
                                }
                            }
                        }
                    }
                }
            }
            .testTag(
                when (keySpec) {
                    is KeySpec.CharKey -> "key_${keySpec.id}"
                    is KeySpec.ActionKey -> "key_${keySpec.id}"
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        when (keySpec) {
            is KeySpec.CharKey -> {
                val needsTextShadow = baseBackgroundColor.alpha < 0.35f
                if (showKeyHints && !keySpec.hint.isNullOrEmpty()) {
                    Text(
                        text = keySpec.hint,
                        color = colors.keyHintText,
                        fontFamily = hintFont,
                        fontSize = metrics.hintFontSize,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 4.dp),
                    )
                }
                Text(
                    text = displayLabel,
                    color = colors.keyText,
                    fontFamily = keyFont,
                    fontWeight = if (isNumberRow) FontWeight.Medium else FontWeight.Normal,
                    fontSize = if (isNumberRow) metrics.numberFontSize else metrics.letterFontSize,
                    style = if (needsTextShadow) {
                        TextStyle(
                            shadow = Shadow(
                                color = Color(0xCC000000),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 4f,
                            )
                        )
                    } else {
                        TextStyle.Default
                    },
                    maxLines = 1,
                )
            }
            is KeySpec.ActionKey -> {
                when (keySpec.type) {
                    SpecialKeyType.SHIFT -> Icon(
                        imageVector = if (shiftState == ShiftState.CAPS_LOCK) {
                            Icons.Filled.KeyboardCapslock
                        } else {
                            Icons.Filled.ArrowUpward
                        },
                        contentDescription = stringResource(R.string.cd_shift),
                        tint = if (isShiftActive) colors.accentKeyText else colors.modifierKeyText,
                        modifier = Modifier.size(20.dp),
                    )
                    SpecialKeyType.BACKSPACE -> Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        tint = colors.modifierKeyText,
                        modifier = Modifier.size(19.dp),
                    )
                    SpecialKeyType.EMOJI -> Icon(
                        imageVector = Icons.Filled.EmojiEmotions,
                        contentDescription = stringResource(R.string.cd_emoji),
                        tint = colors.modifierKeyText,
                        modifier = Modifier.size(19.dp),
                    )
                    SpecialKeyType.GLOBE -> Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = stringResource(R.string.cd_globe),
                        tint = colors.modifierKeyText,
                        modifier = Modifier.size(19.dp),
                    )
                    SpecialKeyType.SPACE -> Text(
                        text = when {
                            isSpaceSliding -> "◄  Move cursor  ►"
                            spacebarShowWpm && sessionWpm > 0 -> "Luna • EN • $sessionWpm WPM"
                            else -> "Luna • EN"
                        },
                        color = if (isSpaceSliding) colors.accentKeyBackground else colors.spacebarLabel,
                        fontFamily = hintFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                    )
                    SpecialKeyType.ENTER -> {
                        val actionIcon = when (imeAction) {
                            ImeActionType.SEARCH -> Icons.Filled.Search
                            ImeActionType.SEND -> Icons.AutoMirrored.Filled.Send
                            ImeActionType.NEXT -> Icons.Filled.KeyboardTab
                            ImeActionType.DONE -> Icons.Filled.Check
                            ImeActionType.GO, ImeActionType.ENTER -> Icons.AutoMirrored.Filled.KeyboardReturn
                        }
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = stringResource(R.string.cd_enter),
                            tint = colors.accentKeyText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    SpecialKeyType.SYMBOLS_PRIMARY,
                    SpecialKeyType.SYMBOLS_SECONDARY,
                    SpecialKeyType.ABC -> Text(
                        text = keySpec.label,
                        color = colors.modifierKeyText,
                        fontFamily = keyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                    )
                }
            }
        }
    }
}

private fun computeBoundsInRoot(
    keyCoordinates: LayoutCoordinates?,
    rootCoordinates: LayoutCoordinates?,
): Rect? {
    if (keyCoordinates == null || rootCoordinates == null || !keyCoordinates.isAttached || !rootCoordinates.isAttached) {
        return null
    }
    val topLeft = rootCoordinates.localPositionOf(keyCoordinates, Offset.Zero)
    val size = keyCoordinates.size
    return Rect(
        left = topLeft.x,
        top = topLeft.y,
        right = topLeft.x + size.width,
        bottom = topLeft.y + size.height,
    )
}
