package com.example.ui.companion

import android.net.Uri
import android.text.InputType
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwipeUp
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HapticProfile
import com.example.data.KeyShapeStyle
import com.example.data.KeySoundProfile
import com.example.data.KeyTapEffect
import com.example.data.KeyboardPreferences
import com.example.data.LunaFontStyle
import com.example.data.LunaThemeMode
import com.example.data.OneHandedMode
import com.example.dictionary.EnglishDictionary
import com.example.ime.ImeConnection
import com.example.ime.KeySoundHelper
import com.example.ime.KeyboardController
import com.example.ime.model.TextEditAction
import com.example.ime.ui.LunaKeyboardView
import com.example.ui.theme.LunaTheme
import kotlin.math.roundToInt

private class StudioPreviewConnection(
    private val onTextUpdated: (String) -> Unit,
) : ImeConnection {
    private val buffer = StringBuilder("Luna Keyboard ")
    private var composing = ""

    init {
        onTextUpdated(buffer.toString())
    }

    fun clear() {
        buffer.clear()
        composing = ""
        onTextUpdated("")
    }

    override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean {
        if (composing.isNotEmpty()) {
            val start = buffer.length - composing.length
            if (start >= 0) buffer.delete(start, buffer.length)
            composing = ""
        }
        buffer.append(text)
        onTextUpdated(buffer.toString())
        return true
    }

    override fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean {
        if (composing.isNotEmpty()) {
            val start = buffer.length - composing.length
            if (start >= 0) buffer.delete(start, buffer.length)
        }
        composing = text.toString()
        buffer.append(composing)
        onTextUpdated(buffer.toString())
        return true
    }

    override fun finishComposingText(): Boolean {
        composing = ""
        return true
    }

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean {
        val removeCount = beforeLength.coerceAtMost(buffer.length)
        if (removeCount > 0) {
            buffer.delete(buffer.length - removeCount, buffer.length)
            onTextUpdated(buffer.toString())
        }
        return true
    }

    override fun getTextBeforeCursor(n: Int, flags: Int): CharSequence {
        val start = (buffer.length - n).coerceAtLeast(0)
        return buffer.substring(start)
    }

    override fun getSelectedText(flags: Int): CharSequence? = null

    override fun getCursorCapsMode(reqModes: Int): Int {
        if ((reqModes and InputType.TYPE_TEXT_FLAG_CAP_SENTENCES) == 0) return 0
        val s = buffer.toString()
        return if (s.isEmpty() || s.endsWith(". ") || s.endsWith("\n")) {
            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        } else {
            0
        }
    }

    override fun performEditorAction(editorAction: Int): Boolean = true

    override fun sendEnterKeyEvent() {
        buffer.append('\n')
        onTextUpdated(buffer.toString())
    }

    override fun sendCursorMove(steps: Int) = Unit

    override fun performTextEditAction(action: TextEditAction): Boolean {
        return when (action) {
            TextEditAction.CUT -> {
                clear()
                true
            }
            TextEditAction.PASTE -> {
                commitText("Luna ", 1)
                true
            }
            else -> true
        }
    }
}

@Composable
fun StudioTab(
    preferences: KeyboardPreferences,
    dictionary: EnglishDictionary,
    onThemeModeChange: (LunaThemeMode) -> Unit,
    onFontStyleChange: (LunaFontStyle) -> Unit = {},
    onKeyShapeStyleChange: (KeyShapeStyle) -> Unit = {},
    onKeyBorderGlowChange: (Boolean) -> Unit = {},
    onKeyTapEffectChange: (KeyTapEffect) -> Unit = {},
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
    onKeyboardHeightScaleChange: (Float) -> Unit = {},
    onKeyboardBottomPaddingChange: (Int) -> Unit = {},
    onOneHandedModeChange: (OneHandedMode) -> Unit = {},
    onShowNumberRowChange: (Boolean) -> Unit,
    onShowKeyHintsChange: (Boolean) -> Unit = {},
    onSwipeUpForHintChange: (Boolean) -> Unit = {},
    onQuickEmojiBarChange: (Boolean) -> Unit = {},
    onLongPressDelayChange: (Int) -> Unit = {},
    onSpacebarCursorSensitivityChange: (Float) -> Unit = {},
    onKeyPopupChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onHapticStrengthChange: (Int) -> Unit,
    onHapticProfileChange: (HapticProfile) -> Unit = {},
    onAutoFullscreenChange: (Boolean) -> Unit = {},
    onUltraLowLagModeChange: (Boolean) -> Unit = {},
    onToolbarQuickUndoChange: (Boolean) -> Unit = {},
    onSpacebarShowWpmChange: (Boolean) -> Unit = {},
    onToggleFavoriteEmoji: (String) -> Unit = {},
    onToggleFavoriteGif: (String) -> Unit = {},
    onToggleIncognito: () -> Unit = {},
    onTestHaptic: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var previewText by remember { mutableStateOf("Luna Keyboard ") }
    var showClearPreviewConfirm by remember { mutableStateOf(false) }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onPickCustomBackgroundUri(uri)
            }
        },
    )

    val previewConnection = remember {
        StudioPreviewConnection { previewText = it }
    }
    val previewController = remember(dictionary) {
        KeyboardController(
            dictionary = dictionary,
            imeConnection = previewConnection,
        )
    }
    val keySoundHelper = remember { KeySoundHelper() }
    DisposableEffect(keySoundHelper) {
        onDispose { keySoundHelper.release() }
    }

    LaunchedEffect(preferences) {
        previewController.updatePreferences(preferences)
    }

    val previewUiState by previewController.uiState.collectAsState()
    val view = LocalView.current

    if (showClearPreviewConfirm) {
        AlertDialog(
            onDismissRequest = { showClearPreviewConfirm = false },
            title = { Text("Delete text?") },
            text = { Text("Are you sure you want to clear the preview text?") },
            dismissButton = {
                TextButton(onClick = { showClearPreviewConfirm = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearPreviewConfirm = false
                        previewConnection.clear()
                    },
                ) {
                    Text("Delete", color = colorScheme.error)
                }
            },
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Live Interactive Keyboard Preview Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Interactive Keyboard Preview",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = previewText.ifEmpty { "Tap keys below to preview…" },
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.primary,
                            maxLines = 1,
                        )
                    }
                    if (previewText.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearPreviewConfirm = true },
                            modifier = Modifier.testTag("studio_clear_preview"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Clear preview",
                                tint = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)),
                ) {
                    LunaTheme(
                        themeMode = preferences.themeMode,
                        fontStyle = preferences.fontStyle,
                    ) {
                        LunaKeyboardView(
                            uiState = previewUiState,
                            preferences = preferences,
                            onCharTyped = previewController::onCharTyped,
                            onSpacePressed = previewController::onSpacePressed,
                            onBackspacePressed = previewController::onBackspacePressed,
                            onShiftPressed = previewController::onShiftPressed,
                            onEnterPressed = previewController::onEnterPressed,
                            onSuggestionSelected = previewController::onSuggestionSelected,
                            onPageSelected = previewController::onPageSelected,
                            onEmojiSelected = previewController::onEmojiSelected,
                            onGifSelected = { gif ->
                                previewController.onGifUsed(
                                    gif = gif,
                                    statusMessage = "Preview ready • Sends GIF in chat apps",
                                )
                            },
                            onQuickPastePressed = previewController::onQuickPastePressed,
                            onDismissQuickPaste = previewController::onDismissQuickPaste,
                            onClipboardItemSelected = previewController::onClipboardItemSelected,
                            onDeleteClipboardClip = previewController::onClipboardClipRemoved,
                            onClearClipboardHistory = previewController::onClipboardCleared,
                            onMoveCursor = previewController::onMoveCursor,
                            onTextEditAction = previewController::onTextEditAction,
                            onDeleteWord = previewController::onDeleteWord,
                            onUndoPressed = previewController::onUndoPressed,
                            onRedoPressed = previewController::onRedoPressed,
                            onCommitCalculatedResult = previewController::onCommitCalculatedResult,
                            onToggleFavoriteEmoji = onToggleFavoriteEmoji,
                            onToggleFavoriteGif = { gif -> onToggleFavoriteGif(gif.url) },
                            onToggleUltraLowLag = {
                                onUltraLowLagModeChange(!preferences.ultraLowLagMode)
                            },
                            onToggleVideoAudio = {
                                onCustomVideoAudioEnabledChange(!preferences.customVideoAudioEnabled)
                            },
                            onToggleIncognito = onToggleIncognito,
                            onGlobePressed = {},
                            onSettingsPressed = {},
                            onOneHandedModeChange = onOneHandedModeChange,
                            onTapHaptic = {
                                if (preferences.hapticEnabled) onTestHaptic()
                                keySoundHelper.playKeyTap(
                                    enabled = preferences.keySoundEnabled,
                                    volume = preferences.keySoundVolume,
                                    profile = preferences.keySoundProfile,
                                    isSpecialKey = false,
                                )
                            },
                            onLongPressHaptic = {
                                if (preferences.hapticEnabled) {
                                    view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                                }
                                keySoundHelper.playKeyTap(
                                    enabled = preferences.keySoundEnabled,
                                    volume = preferences.keySoundVolume,
                                    profile = preferences.keySoundProfile,
                                    isSpecialKey = true,
                                )
                            },
                            applyNavigationBarsPadding = false,
                        )
                    }
                }
            }
        }

        // Visual Theme Swatches, 120fps Control, Key Shapes, Tap FX & Custom Photo/Video Background
        StudioAppearanceCard(
            selectedTheme = preferences.themeMode,
            selectedFontStyle = preferences.fontStyle,
            selectedKeyShape = preferences.keyShapeStyle,
            keyBorderGlowEnabled = preferences.keyBorderGlowEnabled,
            selectedTapEffect = preferences.keyTapEffect,
            targetFps = preferences.animationTargetFps,
            ultraLowLagMode = preferences.ultraLowLagMode,
            customBackgroundType = preferences.customBackgroundType,
            customBackgroundDim = preferences.customBackgroundDim,
            customKeyAlpha = preferences.customKeyAlpha,
            customTextAlpha = preferences.customTextAlpha,
            customVideoAudioEnabled = preferences.customVideoAudioEnabled,
            customVideoVolume = preferences.customVideoVolume,
            onThemeModeChange = { mode ->
                onClearCustomBackground()
                onThemeModeChange(mode)
            },
            onFontStyleChange = onFontStyleChange,
            onKeyShapeStyleChange = onKeyShapeStyleChange,
            onKeyBorderGlowChange = onKeyBorderGlowChange,
            onKeyTapEffectChange = onKeyTapEffectChange,
            onTargetFpsChange = onAnimationTargetFpsChange,
            onPickCustomBackground = {
                mediaPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
            },
            onClearCustomBackground = onClearCustomBackground,
            onCustomBackgroundDimChange = onCustomBackgroundDimChange,
            onCustomKeyAlphaChange = onCustomKeyAlphaChange,
            onCustomTextAlphaChange = onCustomTextAlphaChange,
            onCustomVideoAudioEnabledChange = onCustomVideoAudioEnabledChange,
            onCustomVideoVolumeChange = onCustomVideoVolumeChange,
        )

        // Layout & Tactile Feedback Controls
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Keyboard Height Scale Slider (80% – 125%)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val percent = (preferences.keyboardHeightScale * 100f).roundToInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Height,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(
                                    text = "Keyboard Height",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colorScheme.onSurface,
                                )
                                Text(
                                    text = "Scale key rows to $percent% for reachability or tall keys",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (percent != 100) {
                            TextButton(
                                onClick = { onKeyboardHeightScaleChange(1.0f) },
                                modifier = Modifier.testTag("reset_keyboard_height_button"),
                            ) {
                                Text("Reset", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    Slider(
                        value = preferences.keyboardHeightScale,
                        onValueChange = { raw ->
                            val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.80f, 1.25f)
                            onKeyboardHeightScaleChange(snapped)
                        },
                        valueRange = 0.80f..1.25f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp)
                            .testTag("slider_keyboard_height"),
                    )
                }

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                // Bottom Gesture Lift (0 - 36 dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenWith,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text(
                                text = "Bottom Gesture Lift",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = "Raise keys by ${preferences.keyboardBottomPaddingDp} dp above the gesture bar",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Slider(
                        value = preferences.keyboardBottomPaddingDp.toFloat(),
                        onValueChange = { raw ->
                            val snapped = ((raw / 2f).roundToInt() * 2).coerceIn(0, 36)
                            onKeyboardBottomPaddingChange(snapped)
                        },
                        valueRange = 0f..36f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp)
                            .testTag("slider_bottom_padding"),
                    )
                }

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                // One-Handed Mode Segmented Selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Smartphone,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text(
                                text = "One-Handed Mode",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = "Compact keyboard to thumb side with quick swap dock",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            Triple(OneHandedMode.OFF, "Full", "one_handed_off"),
                            Triple(OneHandedMode.LEFT, "Left Hand", "one_handed_left"),
                            Triple(OneHandedMode.RIGHT, "Right Hand", "one_handed_right"),
                        ).forEach { (mode, label, tag) ->
                            val selected = preferences.oneHandedMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onOneHandedModeChange(mode) }
                                    .testTag(tag),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                // Performance Profile Presets + Ultra Zero-Lag Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text(
                                text = "Performance Profile Presets",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = "Balance instant zero-latency input vs 120fps backdrop shaders",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val isComp = preferences.ultraLowLagMode
                        val isBal = !preferences.ultraLowLagMode && preferences.animationTargetFps < 120
                        val isUltra = !preferences.ultraLowLagMode && preferences.animationTargetFps >= 120
                        listOf(
                            Triple("0-Lag Turbo", isComp, "perf_preset_turbo") to {
                                onUltraLowLagModeChange(true)
                                onAnimationTargetFpsChange(60)
                            },
                            Triple("Balanced 90", isBal, "perf_preset_balanced") to {
                                onUltraLowLagModeChange(false)
                                onAnimationTargetFpsChange(90)
                            },
                            Triple("Ultra 120fps", isUltra, "perf_preset_ultra") to {
                                onUltraLowLagModeChange(false)
                                onAnimationTargetFpsChange(120)
                            },
                        ).forEach { (meta, action) ->
                            val (label, selected, tag) = meta
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable(onClick = action)
                                    .padding(horizontal = 6.dp, vertical = 8.dp)
                                    .testTag(tag),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                PreferenceToggleItem(
                    icon = Icons.Filled.Bolt,
                    title = "Zero-Lag Turbo Mode",
                    subtitle = "Skip key press animations, backdrop motion & panel crossfades",
                    checked = preferences.ultraLowLagMode,
                    onCheckedChange = onUltraLowLagModeChange,
                    testTag = "switch_ultra_low_lag",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.AutoMirrored.Filled.Undo,
                    title = "Toolbar Quick Undo Pill",
                    subtitle = "Show 1-tap Undo directly in the suggestion toolbar strip",
                    checked = preferences.toolbarQuickUndoEnabled,
                    onCheckedChange = onToolbarQuickUndoChange,
                    testTag = "switch_toolbar_undo",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.Speed,
                    title = "Live WPM on Spacebar",
                    subtitle = "Display live words-per-minute speed badge on Spacebar",
                    checked = preferences.spacebarShowWpm,
                    onCheckedChange = onSpacebarShowWpmChange,
                    testTag = "switch_spacebar_wpm",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.Fullscreen,
                    title = "Auto Fullscreen Mode",
                    subtitle = "Hide the 3-button nav bar when using Luna app",
                    checked = preferences.autoFullscreen,
                    onCheckedChange = onAutoFullscreenChange,
                    testTag = "switch_auto_fullscreen",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.Dialpad,
                    title = "Top Number Row",
                    subtitle = "Always show digits 1–0 above QWERTY keys",
                    checked = preferences.showNumberRow,
                    onCheckedChange = onShowNumberRowChange,
                    testTag = "switch_number_row",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.Info,
                    title = "Keycap Secondary Hints",
                    subtitle = "Display subtle corner symbol labels on letter keys",
                    checked = preferences.showKeyHints,
                    onCheckedChange = onShowKeyHintsChange,
                    testTag = "switch_key_hints",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.SwipeUp,
                    title = "Swipe Up for Symbol Hints",
                    subtitle = "Flick a letter upward to enter its top symbol or digit fast",
                    checked = preferences.swipeUpForHintEnabled,
                    onCheckedChange = onSwipeUpForHintChange,
                    testTag = "switch_swipe_up_hints",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.EmojiEmotions,
                    title = "Quick Emoji Row",
                    subtitle = "Pin a 1-tap recent emoji ribbon directly above keys",
                    checked = preferences.quickEmojiBarEnabled,
                    onCheckedChange = onQuickEmojiBarChange,
                    testTag = "switch_quick_emoji_bar",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.TouchApp,
                    title = "Key Preview Popup",
                    subtitle = "Show magnified popup bubble above pressed keys",
                    checked = preferences.keyPopupEnabled,
                    onCheckedChange = onKeyPopupChange,
                    testTag = "switch_key_popup",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(
                                    text = "Long-Press Delay",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colorScheme.onSurface,
                                )
                                Text(
                                    text = "Hold ${preferences.longPressDelayMs} ms for accents & alternate symbols",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Slider(
                        value = preferences.longPressDelayMs.toFloat(),
                        onValueChange = { raw ->
                            val snapped = ((raw / 20f).roundToInt() * 20).coerceIn(200, 560)
                            onLongPressDelayChange(snapped)
                        },
                        valueRange = 200f..560f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp)
                            .testTag("slider_long_press_delay"),
                    )
                }

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    val sensRounded = (preferences.spacebarCursorSensitivity * 10f).roundToInt() / 10f
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SpaceBar,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text(
                                text = "Spacebar Cursor Speed",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = "Trackpad glide sensitivity: ${sensRounded}x",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Slider(
                        value = preferences.spacebarCursorSensitivity,
                        onValueChange = { raw ->
                            val snapped = ((raw * 10f).roundToInt() / 10f).coerceIn(0.6f, 2.0f)
                            onSpacebarCursorSensitivityChange(snapped)
                        },
                        valueRange = 0.6f..2.0f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp)
                            .testTag("slider_spacebar_sensitivity"),
                    )
                }

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.Vibration,
                    title = "Haptic Vibration",
                    subtitle = "Crisp tactile feedback on every key tap",
                    checked = preferences.hapticEnabled,
                    onCheckedChange = onHapticEnabledChange,
                    testTag = "switch_haptic",
                )

                AnimatedVisibility(visible = preferences.hapticEnabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Vibration Strength: ${preferences.hapticStrengthMs} ms",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                            FilledTonalButton(
                                onClick = onTestHaptic,
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("test_haptic_button"),
                            ) {
                                Text("Test", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Slider(
                            value = preferences.hapticStrengthMs.toFloat(),
                            onValueChange = { onHapticStrengthChange(it.roundToInt()) },
                            valueRange = 8f..40f,
                            modifier = Modifier.testTag("slider_haptic_strength"),
                        )
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(HapticProfile.entries) { profile ->
                                val selected = preferences.hapticProfile == profile
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable {
                                            onHapticProfileChange(profile)
                                            onTestHaptic()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("haptic_profile_${profile.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = profile.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.GraphicEq,
                    title = "Keypress Sound Effects",
                    subtitle = "Play crisp synthesized audio clicks on every key press",
                    checked = preferences.keySoundEnabled,
                    onCheckedChange = onKeySoundEnabledChange,
                    testTag = "switch_key_sound",
                )

                AnimatedVisibility(visible = preferences.keySoundEnabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Key Sound Volume: ${(preferences.keySoundVolume * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                            FilledTonalButton(
                                onClick = {
                                    keySoundHelper.playKeyTap(
                                        enabled = true,
                                        volume = preferences.keySoundVolume,
                                        profile = preferences.keySoundProfile,
                                        isSpecialKey = false,
                                    )
                                },
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("test_key_sound_button"),
                            ) {
                                Text("Test Sound", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Slider(
                            value = preferences.keySoundVolume,
                            onValueChange = onKeySoundVolumeChange,
                            valueRange = 0.05f..1.0f,
                            modifier = Modifier.testTag("slider_key_sound_volume"),
                        )
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(KeySoundProfile.entries) { profile ->
                                val selected = preferences.keySoundProfile == profile
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable {
                                            onKeySoundProfileChange(profile)
                                            keySoundHelper.playKeyTap(
                                                enabled = true,
                                                volume = preferences.keySoundVolume,
                                                profile = profile,
                                                isSpecialKey = false,
                                            )
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("sound_profile_${profile.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = profile.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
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
