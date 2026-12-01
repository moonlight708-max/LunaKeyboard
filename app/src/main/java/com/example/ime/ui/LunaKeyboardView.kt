package com.example.ime.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.GifBox
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material.icons.filled.KeyboardTab
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KeyboardPreferences
import com.example.dictionary.SuggestionItem
import com.example.ime.KeyboardUiState
import com.example.ime.gif.AnimeGifItem
import com.example.ime.model.ImeActionType
import com.example.ime.model.KeySpec
import com.example.ime.model.KeyboardLayouts
import com.example.ime.model.KeyboardPage
import com.example.ime.model.ShiftState
import com.example.ime.model.SpecialKeyType
import com.example.ui.theme.AnimatedThemeBackdrop
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalLunaKeyboardColors
import com.example.ui.theme.LocalLunaThemeMode
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.drawGoddessKeyRipple
import com.example.ui.theme.drawRoundedKeyGlow
import com.example.ui.theme.toCenter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val KeyCornerShape = RoundedCornerShape(8.dp)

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
    onQuickPastePressed: () -> Unit = {},
    onDismissQuickPaste: () -> Unit = {},
    onClipboardItemSelected: (String) -> Unit = {},
    onDeleteClipboardClip: (String) -> Unit = {},
    onClearClipboardHistory: () -> Unit = {},
    onMoveCursor: (Int) -> Unit = {},
    onGlobePressed: () -> Unit,
    onSettingsPressed: () -> Unit,
    onUpdateGoddessStyle: (offsetX: Float, offsetY: Float, scale: Float, keyOpacity: Float) -> Unit = { _, _, _, _ -> },
    onTapHaptic: () -> Unit,
    onLongPressHaptic: () -> Unit,
    applyNavigationBarsPadding: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val themeMode = LocalLunaThemeMode.current
    var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var rootWidthPx by remember { mutableIntStateOf(0) }
    var activeKeyPopup by remember { mutableStateOf<ActiveKeyPopup?>(null) }
    var longPressPopup by remember { mutableStateOf<LongPressPopupState?>(null) }
    var showGoddessCustomizer by remember { mutableStateOf(false) }

    LaunchedEffect(themeMode) {
        if (!themeMode.isExclusive) {
            showGoddessCustomizer = false
        }
    }

    val safeKeyboardInsets = WindowInsets.navigationBars.union(
        WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { rootCoordinates = it }
            .onSizeChanged { rootWidthPx = it.width },
    ) {
        AnimatedThemeBackdrop(
            themeMode = themeMode,
            goddessOffsetX = preferences.goddessOffsetX,
            goddessOffsetY = preferences.goddessOffsetY,
            goddessScale = preferences.goddessScale,
            modifier = Modifier.matchParentSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (applyNavigationBarsPadding) {
                        Modifier.windowInsetsPadding(safeKeyboardInsets)
                    } else {
                        Modifier
                    }
                ),
        ) {
            SuggestionAndToolbarStrip(
                uiState = uiState,
                onSuggestionSelected = {
                    onTapHaptic()
                    onSuggestionSelected(it)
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
                onOpenSettings = {
                    onTapHaptic()
                    onSettingsPressed()
                },
                onToggleGoddessCustomizer = {
                    onTapHaptic()
                    showGoddessCustomizer = !showGoddessCustomizer
                },
                isGoddessCustomizerOpen = showGoddessCustomizer,
            )

            HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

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
                when (page) {
                    KeyboardPage.EMOJI -> {
                        EmojiPickerPanel(
                            recentEmojis = uiState.recentEmojis,
                            isGoddessLunaActive = themeMode.isExclusive,
                            onEmojiSelected = onEmojiSelected,
                            onBackspace = onBackspacePressed,
                            onReturnToAbc = { onPageSelected(KeyboardPage.QWERTY) },
                            onTapFeedback = onTapHaptic,
                        )
                    }
                    KeyboardPage.GIF -> {
                        GifPickerPanel(
                            recentGifs = uiState.recentGifs,
                            statusMessage = uiState.gifStatusMessage,
                            onGifSelected = onGifSelected,
                            onBackspace = onBackspacePressed,
                            onReturnToAbc = { onPageSelected(KeyboardPage.QWERTY) },
                            onTapFeedback = onTapHaptic,
                        )
                    }
                    KeyboardPage.CLIPBOARD -> {
                        ClipboardPanel(
                            items = uiState.clipboardHistory,
                            onClipSelected = onClipboardItemSelected,
                            onDeleteClip = onDeleteClipboardClip,
                            onClearAll = onClearClipboardHistory,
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
                                KeyboardPage.EMOJI, KeyboardPage.GIF, KeyboardPage.CLIPBOARD -> emptyList()
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            rows.forEachIndexed { rowIndex, rowKeys ->
                                val isCompactRow2 = page == KeyboardPage.QWERTY &&
                                    ((preferences.showNumberRow && rowIndex == 2) ||
                                        (!preferences.showNumberRow && rowIndex == 1))
                                val isNumberRow = (page == KeyboardPage.QWERTY &&
                                    preferences.showNumberRow && rowIndex == 0) ||
                                    (page == KeyboardPage.SYMBOLS_PRIMARY && rowIndex == 0)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = if (isCompactRow2) 16.dp else 0.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    rowKeys.forEach { keySpec ->
                                        KeyButton(
                                            keySpec = keySpec,
                                            shiftState = uiState.shiftState,
                                            imeAction = uiState.imeAction,
                                            isNumberRow = isNumberRow,
                                            keyPopupEnabled = preferences.keyPopupEnabled,
                                            keyOpacity = if (themeMode.isExclusive) preferences.goddessKeyOpacity else 1f,
                                            rootCoordinatesProvider = { rootCoordinates },
                                            onShowPreview = { activeKeyPopup = it },
                                            onShowLongPress = { longPressPopup = it },
                                            onTapHaptic = onTapHaptic,
                                            onLongPressHaptic = onLongPressHaptic,
                                            onCharCommitted = onCharTyped,
                                            onSpacePressed = onSpacePressed,
                                            onBackspacePressed = onBackspacePressed,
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

        if (themeMode.isExclusive && showGoddessCustomizer) {
            GoddessKeyboardCustomizerOverlay(
                preferences = preferences,
                onUpdateGoddessStyle = onUpdateGoddessStyle,
                onClose = { showGoddessCustomizer = false },
                modifier = Modifier.matchParentSize(),
            )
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

@Composable
private fun SuggestionAndToolbarStrip(
    uiState: KeyboardUiState,
    onSuggestionSelected: (SuggestionItem) -> Unit,
    onQuickPastePressed: () -> Unit,
    onDismissQuickPaste: () -> Unit,
    onToggleEmoji: () -> Unit,
    onToggleGif: () -> Unit,
    onToggleClipboard: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleGoddessCustomizer: () -> Unit,
    isGoddessCustomizerOpen: Boolean,
) {
    val colors = LocalLunaKeyboardColors.current
    val isExclusiveLuna = LocalLunaThemeMode.current.isExclusive

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(colors.suggestionStripBackground)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onToggleEmoji,
            modifier = Modifier
                .size(34.dp)
                .testTag("strip_emoji_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEmotions,
                contentDescription = stringResource(R.string.cd_emoji),
                tint = if (uiState.currentPage == KeyboardPage.EMOJI) {
                    colors.accentKeyBackground
                } else {
                    colors.modifierKeyText
                },
                modifier = Modifier.size(19.dp),
            )
        }

        IconButton(
            onClick = onToggleGif,
            modifier = Modifier
                .size(34.dp)
                .testTag("strip_gif_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.GifBox,
                contentDescription = stringResource(R.string.cd_gif),
                tint = if (uiState.currentPage == KeyboardPage.GIF) {
                    colors.accentKeyBackground
                } else {
                    colors.modifierKeyText
                },
                modifier = Modifier.size(20.dp),
            )
        }

        IconButton(
            onClick = onToggleClipboard,
            modifier = Modifier
                .size(34.dp)
                .testTag("strip_clipboard_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.ContentPaste,
                contentDescription = stringResource(R.string.cd_clipboard),
                tint = if (uiState.currentPage == KeyboardPage.CLIPBOARD) {
                    colors.accentKeyBackground
                } else {
                    colors.modifierKeyText
                },
                modifier = Modifier.size(18.dp),
            )
        }

        if (uiState.isPasswordField) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Password mode • Suggestions paused",
                    color = colors.keyHintText,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else if (uiState.suggestions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                uiState.suggestions.take(3).forEachIndexed { index, item ->
                    val display = if (item.isRawKeep) "\"${item.text}\"" else item.text
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (item.isAutoCorrect) {
                                    colors.suggestionAutoCorrectBackground
                                } else {
                                    colors.suggestionPillBackground
                                }
                            )
                            .clickable { onSuggestionSelected(item) }
                            .padding(horizontal = 6.dp)
                            .testTag("suggestion_pill_$index"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = display,
                            color = colors.suggestionText,
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = if (item.isAutoCorrect) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        } else if (uiState.quickPasteClip != null) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.suggestionAutoCorrectBackground)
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
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismissQuickPaste,
                    modifier = Modifier
                        .size(26.dp)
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
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isExclusiveLuna) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isGoddessCustomizerOpen) {
                                    colors.suggestionAutoCorrectBackground
                                } else {
                                    colors.suggestionPillBackground
                                }
                            )
                            .border(0.7.dp, colors.keyBorderAccent, RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleGoddessCustomizer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("goddess_quick_customize_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NightsStay,
                            contentDescription = stringResource(R.string.cd_goddess_luna),
                            tint = colors.glowAccent,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Goddess Luna",
                            color = colors.glowAccent,
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Customize Goddess Luna",
                            tint = colors.glowAccent.copy(alpha = 0.85f),
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(34.dp)
                .testTag("strip_settings_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                tint = colors.modifierKeyText,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun GoddessKeyboardCustomizerOverlay(
    preferences: KeyboardPreferences,
    onUpdateGoddessStyle: (offsetX: Float, offsetY: Float, scale: Float, keyOpacity: Float) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val currentPrefs by rememberUpdatedState(preferences)
    val currentUpdate by rememberUpdatedState(onUpdateGoddessStyle)

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val width = size.width.coerceAtLeast(1).toFloat()
                    val height = size.height.coerceAtLeast(1).toFloat()
                    val nextX = (currentPrefs.goddessOffsetX + (dragAmount.x / (width * 0.32f))).coerceIn(-1f, 1f)
                    val nextY = (currentPrefs.goddessOffsetY + (dragAmount.y / (height * 0.32f))).coerceIn(-1f, 1f)
                    currentUpdate(nextX, nextY, currentPrefs.goddessScale, currentPrefs.goddessKeyOpacity)
                }
            }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clip(CircleShape)
                .background(androidx.compose.ui.graphics.Color(0xD90E0A24))
                .border(0.8.dp, colors.glowAccent.copy(alpha = 0.65f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.OpenWith,
                contentDescription = null,
                tint = colors.glowAccent,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "Drag anywhere to move Goddess",
                color = colors.keyText,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(androidx.compose.ui.graphics.Color(0xE0110D29))
                .border(0.9.dp, colors.glowAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Key Opacity • ${(preferences.goddessKeyOpacity * 100).toInt()}%",
                    color = colors.glowAccent,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.suggestionPillBackground)
                            .clickable {
                                onUpdateGoddessStyle(0f, -0.10f, 1.08f, 0.58f)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("goddess_overlay_reset"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset Goddess",
                            tint = colors.modifierKeyText,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Reset",
                            color = colors.modifierKeyText,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.glowAccent)
                            .clickable(onClick = onClose)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("goddess_overlay_done"),
                    ) {
                        Text(
                            text = "Done",
                            color = androidx.compose.ui.graphics.Color(0xFF241642),
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        )
                    }
                }
            }

            Slider(
                value = preferences.goddessKeyOpacity,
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
                    thumbColor = colors.glowAccent,
                    activeTrackColor = colors.glowAccent,
                    inactiveTrackColor = colors.accentKeyBackground.copy(alpha = 0.3f),
                ),
                modifier = Modifier
                    .height(26.dp)
                    .testTag("goddess_overlay_opacity_slider"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Zoom • ${((preferences.goddessScale * 100).toInt())}%",
                    color = colors.modifierKeyText,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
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
                    thumbColor = colors.secondaryGlowAccent,
                    activeTrackColor = colors.secondaryGlowAccent,
                    inactiveTrackColor = colors.accentKeyBackground.copy(alpha = 0.25f),
                ),
                modifier = Modifier.height(26.dp),
            )
        }
    }
}

@Composable
private fun KeyButton(
    keySpec: KeySpec,
    shiftState: ShiftState,
    imeAction: ImeActionType,
    isNumberRow: Boolean,
    keyPopupEnabled: Boolean,
    keyOpacity: Float,
    rootCoordinatesProvider: () -> LayoutCoordinates?,
    onShowPreview: (ActiveKeyPopup?) -> Unit,
    onShowLongPress: (LongPressPopupState?) -> Unit,
    onTapHaptic: () -> Unit,
    onLongPressHaptic: () -> Unit,
    onCharCommitted: (String) -> Unit,
    onSpacePressed: () -> Unit,
    onBackspacePressed: (Boolean) -> Unit,
    onShiftPressed: () -> Unit,
    onEnterPressed: () -> Unit,
    onPageSelected: (KeyboardPage) -> Unit,
    onMoveCursor: (Int) -> Unit,
    onGlobePressed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val isExclusiveLuna = LocalLunaThemeMode.current.isExclusive
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var isPressed by remember { mutableStateOf(false) }
    var isSpaceSliding by remember { mutableStateOf(false) }
    var keyCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val displayLabel = when (keySpec) {
        is KeySpec.CharKey -> if (shiftState != ShiftState.OFF) keySpec.shiftLabel else keySpec.primary
        is KeySpec.ActionKey -> keySpec.label
    }

    val currentKeySpec by rememberUpdatedState(keySpec)
    val currentDisplayLabel by rememberUpdatedState(displayLabel)
    val currentPopupEnabled by rememberUpdatedState(keyPopupEnabled)
    val currentTapHaptic by rememberUpdatedState(onTapHaptic)
    val currentLongPressHaptic by rememberUpdatedState(onLongPressHaptic)
    val currentOnCharCommitted by rememberUpdatedState(onCharCommitted)
    val currentOnSpacePressed by rememberUpdatedState(onSpacePressed)
    val currentOnBackspacePressed by rememberUpdatedState(onBackspacePressed)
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

    val rawBaseBackgroundColor = when {
        isAccent -> colors.accentKeyBackground
        isShiftActive -> colors.accentKeyBackground
        isAction && keySpec.type == SpecialKeyType.SPACE -> colors.keyBackground
        isAction -> colors.modifierKeyBackground
        else -> colors.keyBackground
    }
    val rawPressedBackgroundColor = when {
        isAccent -> colors.accentKeyPressedBackground
        isShiftActive -> colors.accentKeyPressedBackground
        isAction && keySpec.type == SpecialKeyType.SPACE -> colors.keyPressedBackground
        isAction -> colors.modifierKeyPressedBackground
        else -> colors.keyPressedBackground
    }
    val baseBackgroundColor = rawBaseBackgroundColor.copy(
        alpha = if (isExclusiveLuna) (rawBaseBackgroundColor.alpha * keyOpacity).coerceIn(0.06f, 0.96f) else rawBaseBackgroundColor.alpha
    )
    val pressedBackgroundColor = rawPressedBackgroundColor.copy(
        alpha = if (isExclusiveLuna) (rawPressedBackgroundColor.alpha * (keyOpacity + 0.28f)).coerceIn(0.22f, 0.96f) else rawPressedBackgroundColor.alpha
    )

    val pressAnim = remember { Animatable(0f) }
    LaunchedEffect(isPressed) {
        val target = if (isPressed) 1f else 0f
        if (pressAnim.value == target) return@LaunchedEffect
        if (isPressed) {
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

    val keyHeight = if (isNumberRow) 40.dp else 48.dp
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
            .shadow(
                elevation = if (isExclusiveLuna) (1.5f * keyOpacity).dp else 1.5.dp,
                shape = KeyCornerShape,
                ambientColor = colors.keyShadow,
                spotColor = colors.keyShadow,
            )
            .clip(KeyCornerShape)
            .then(
                if (colors.keyBorderAccent.alpha > 0f) {
                    Modifier.border(0.65.dp, colors.keyBorderAccent, KeyCornerShape)
                } else {
                    Modifier
                }
            )
            .drawBehind {
                val p = pressAnim.value.coerceIn(0f, 1f)
                val bg = if (p <= 0.005f) {
                    baseBackgroundColor
                } else {
                    lerp(baseBackgroundColor, pressedBackgroundColor, p)
                }
                drawRect(color = bg)
                if (p > 0.01f) {
                    if (isExclusiveLuna) {
                        drawGoddessKeyRipple(
                            center = size.toCenter(),
                            maxRadius = size.maxDimension * 0.85f,
                            primaryGlow = colors.glowAccent,
                            secondaryGlow = colors.secondaryGlowAccent,
                            pressFraction = p,
                        )
                    } else {
                        drawRoundedKeyGlow(
                            center = size.toCenter(),
                            radius = size.maxDimension * 0.72f,
                            color = colors.glowAccent,
                            alpha = 0.42f * p,
                        )
                    }
                }
            }
            .onGloballyPositioned { keyCoordinates = it }
            .pointerInput(keySpec.let { if (it is KeySpec.CharKey) it.id else (it as KeySpec.ActionKey).id }) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    currentTapHaptic()

                    val boundsInRoot = computeBoundsInRoot(keyCoordinates, rootCoordinatesProvider())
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
                            delay(360L)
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
                        waitForUpOrCancellation()
                        timerJob.cancel()
                        isPressed = false
                    } else {
                        var releasedCleanly = false
                        var spaceSlideStepsEmitted = 0
                        val spaceSlideThresholdPx = with(density) { 18.dp.toPx() }
                        val spaceStepPx = with(density) { 14.dp.toPx() }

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
                if (!keySpec.hint.isNullOrEmpty()) {
                    Text(
                        text = keySpec.hint,
                        color = colors.keyHintText,
                        fontFamily = InterFontFamily,
                        fontSize = 9.sp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 3.dp, end = 4.dp),
                    )
                }
                Text(
                    text = displayLabel,
                    color = colors.keyText,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = if (isNumberRow) FontWeight.Medium else FontWeight.Normal,
                    fontSize = if (isNumberRow) 17.sp else 20.sp,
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
                        modifier = Modifier.size(21.dp),
                    )
                    SpecialKeyType.BACKSPACE -> Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        tint = colors.modifierKeyText,
                        modifier = Modifier.size(20.dp),
                    )
                    SpecialKeyType.EMOJI -> Icon(
                        imageVector = Icons.Filled.EmojiEmotions,
                        contentDescription = stringResource(R.string.cd_emoji),
                        tint = colors.modifierKeyText,
                        modifier = Modifier.size(20.dp),
                    )
                    SpecialKeyType.GLOBE -> Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = stringResource(R.string.cd_globe),
                        tint = colors.modifierKeyText,
                        modifier = Modifier.size(20.dp),
                    )
                    SpecialKeyType.SPACE -> Text(
                        text = when {
                            isSpaceSliding -> "◄  Move cursor  ►"
                            isExclusiveLuna -> "☾  Goddess Luna  ☽"
                            else -> "Luna • EN"
                        },
                        color = if (isSpaceSliding) colors.accentKeyBackground else colors.spacebarLabel,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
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
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    SpecialKeyType.SYMBOLS_PRIMARY,
                    SpecialKeyType.SYMBOLS_SECONDARY,
                    SpecialKeyType.ABC -> Text(
                        text = keySpec.label,
                        color = colors.modifierKeyText,
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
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
