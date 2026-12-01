package com.example.ui.companion

import android.text.InputType
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
import com.example.dictionary.EnglishDictionary
import com.example.ime.ImeConnection
import com.example.ime.KeyboardController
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
}

@Composable
fun StudioTab(
    preferences: KeyboardPreferences,
    dictionary: EnglishDictionary,
    onThemeModeChange: (LunaThemeMode) -> Unit,
    onShowNumberRowChange: (Boolean) -> Unit,
    onKeyPopupChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onHapticStrengthChange: (Int) -> Unit,
    onTestHaptic: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var previewText by remember { mutableStateOf("Luna Keyboard ") }
    var showClearPreviewConfirm by remember { mutableStateOf(false) }

    val previewConnection = remember {
        StudioPreviewConnection { previewText = it }
    }
    val previewController = remember(dictionary) {
        KeyboardController(
            dictionary = dictionary,
            imeConnection = previewConnection,
        )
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
                    LunaTheme(themeMode = preferences.themeMode) {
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
                            onQuickPastePressed = previewController::onQuickPastePressed,
                            onDismissQuickPaste = previewController::onDismissQuickPaste,
                            onClipboardItemSelected = previewController::onClipboardItemSelected,
                            onDeleteClipboardClip = previewController::onClipboardClipRemoved,
                            onClearClipboardHistory = previewController::onClipboardCleared,
                            onMoveCursor = previewController::onMoveCursor,
                            onGlobePressed = {},
                            onSettingsPressed = {},
                            onTapHaptic = {
                                if (preferences.hapticEnabled) onTestHaptic()
                            },
                            onLongPressHaptic = {
                                if (preferences.hapticEnabled) {
                                    view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                                }
                            },
                            applyNavigationBarsPadding = false,
                        )
                    }
                }
            }
        }

        // Visual Theme Swatches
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
                            text = "Auto follows system dark & light mode",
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
                        selected = preferences.themeMode == LunaThemeMode.AUTO,
                        onClick = { onThemeModeChange(LunaThemeMode.AUTO) },
                        testTag = "theme_auto",
                        modifier = Modifier.weight(1f),
                    )
                    ThemeSwatchCard(
                        label = "Midnight",
                        deckColor = Color(0xFF0D111A),
                        keyColor = Color(0xFF1E2638),
                        selected = preferences.themeMode == LunaThemeMode.DARK,
                        onClick = { onThemeModeChange(LunaThemeMode.DARK) },
                        testTag = "theme_dark",
                        modifier = Modifier.weight(1f),
                    )
                    ThemeSwatchCard(
                        label = "Daylight",
                        deckColor = Color(0xFFE6ECF5),
                        keyColor = Color(0xFFFFFFFF),
                        selected = preferences.themeMode == LunaThemeMode.LIGHT,
                        onClick = { onThemeModeChange(LunaThemeMode.LIGHT) },
                        testTag = "theme_light",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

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
                    icon = Icons.Filled.TouchApp,
                    title = "Key Preview Popup",
                    subtitle = "Show magnified popup bubble above pressed keys",
                    checked = preferences.keyPopupEnabled,
                    onCheckedChange = onKeyPopupChange,
                    testTag = "switch_key_popup",
                )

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

    Column(
        modifier = modifier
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
