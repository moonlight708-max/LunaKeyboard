package com.example.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.model.TextEditAction
import com.example.ui.theme.LocalLunaHintFontFamily
import com.example.ui.theme.LocalLunaKeyFontFamily
import com.example.ui.theme.LocalLunaKeyboardColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TextToolsPanel(
    heightScale: Float = 1.0f,
    textShortcuts: Map<String, String> = emptyMap(),
    onMoveCursor: (Int) -> Unit,
    onTextEditAction: (TextEditAction) -> Unit,
    onInsertSnippet: (String) -> Unit = {},
    onDeleteWord: () -> Unit,
    onBackspace: (Boolean) -> Unit,
    onReturnToAbc: () -> Unit,
    onTapFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val keyFont = LocalLunaKeyFontFamily.current
    val hintFont = LocalLunaHintFontFamily.current
    val scope = rememberCoroutineScope()
    val scale = heightScale.coerceIn(0.80f, 1.25f)
    val rimBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.deckBackground)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Quick Clipboard & Selection Capsule Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ToolActionTile(
                icon = Icons.Filled.SelectAll,
                label = "All",
                onClick = {
                    onTapFeedback()
                    onTextEditAction(TextEditAction.SELECT_ALL)
                },
                testTag = "tool_select_all",
                modifier = Modifier.weight(1f),
            )
            ToolActionTile(
                icon = Icons.Filled.ContentCopy,
                label = "Copy",
                onClick = {
                    onTapFeedback()
                    onTextEditAction(TextEditAction.COPY)
                },
                testTag = "tool_copy",
                modifier = Modifier.weight(1f),
            )
            ToolActionTile(
                icon = Icons.Filled.ContentPaste,
                label = "Paste",
                onClick = {
                    onTapFeedback()
                    onTextEditAction(TextEditAction.PASTE)
                },
                testTag = "tool_paste",
                modifier = Modifier.weight(1f),
            )
            ToolActionTile(
                icon = Icons.Filled.ContentCut,
                label = "Cut",
                onClick = {
                    onTapFeedback()
                    onTextEditAction(TextEditAction.CUT)
                },
                testTag = "tool_cut",
                modifier = Modifier.weight(1f),
            )
        }

        // Case Transform, Wrapping, Duplicate & Quick Date/Time Stamps
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                Triple("UPPER", TextEditAction.CASE_UPPER, "tool_case_upper"),
                Triple("lower", TextEditAction.CASE_LOWER, "tool_case_lower"),
                Triple("Title", TextEditAction.CASE_TITLE, "tool_case_title"),
                Triple("\"Wrap\"", TextEditAction.WRAP_QUOTES, "tool_wrap_quotes"),
                Triple("(Wrap)", TextEditAction.WRAP_PARENS, "tool_wrap_parens"),
                Triple("Dup Line", TextEditAction.DUPLICATE_LINE, "tool_duplicate_line"),
                Triple("Date", TextEditAction.INSERT_DATE, "tool_insert_date"),
                Triple("Time", TextEditAction.INSERT_TIME, "tool_insert_time"),
            ).forEach { (label, action, tag) ->
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.modifierKeyBackground)
                        .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                        .clickable {
                            onTapFeedback()
                            onTextEditAction(action)
                        }
                        .padding(horizontal = 12.dp)
                        .testTag(tag),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = colors.modifierKeyText,
                        fontFamily = hintFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                    )
                }
            }
        }

        // 1-Tap Quick Symbols & Personal Shortcuts Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("tool_quick_snippets_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            textShortcuts.entries.sortedBy { it.key }.forEach { (trigger, phrase) ->
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.accentKeyBackground.copy(alpha = 0.22f))
                        .border(0.75.dp, colors.accentKeyBackground.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clickable {
                            onTapFeedback()
                            onInsertSnippet("$phrase ")
                        }
                        .padding(horizontal = 10.dp)
                        .testTag("tool_shortcut_$trigger"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "⚡ $trigger",
                        color = colors.keyText,
                        fontFamily = hintFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
            }
            listOf("✨", "→", "★", "✓", "•", "—", "(✿◠‿◠)", "♡").forEachIndexed { idx, snippet ->
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.suggestionPillBackground)
                        .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                        .clickable {
                            onTapFeedback()
                            onInsertSnippet(snippet)
                        }
                        .padding(horizontal = 10.dp)
                        .testTag("tool_symbol_snippet_$idx"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = snippet,
                        color = colors.keyText,
                        fontFamily = hintFont,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }
        }

        // Precision 4-Way Cursor D-Pad + Home/End
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height((104.dp * scale).coerceIn(88.dp, 134.dp)),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left column: Home & Delete Word
            Column(
                modifier = Modifier.weight(0.28f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CompactCursorButton(
                    icon = Icons.Filled.FirstPage,
                    label = "Home",
                    onClick = {
                        onTapFeedback()
                        onTextEditAction(TextEditAction.CURSOR_HOME)
                    },
                    testTag = "tool_cursor_home",
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.modifierKeyBackground)
                        .border(0.75.dp, rimBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            onTapFeedback()
                            onDeleteWord()
                        }
                        .testTag("tool_delete_word"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Del Word",
                        color = colors.modifierKeyText,
                        fontFamily = hintFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                    )
                }
            }

            // Center 4-way D-Pad
            Column(
                modifier = Modifier.weight(0.44f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RepeatingCursorButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Move cursor left",
                        onStep = { onMoveCursor(-1) },
                        onTapFeedback = onTapFeedback,
                        testTag = "tool_cursor_left",
                        modifier = Modifier.weight(1f),
                    )
                    CompactCursorButton(
                        icon = Icons.Filled.KeyboardArrowUp,
                        label = null,
                        onClick = {
                            onTapFeedback()
                            onTextEditAction(TextEditAction.CURSOR_UP)
                        },
                        testTag = "tool_cursor_up",
                        modifier = Modifier.weight(1f),
                    )
                    RepeatingCursorButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Move cursor right",
                        onStep = { onMoveCursor(1) },
                        onTapFeedback = onTapFeedback,
                        testTag = "tool_cursor_right",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CompactCursorButton(
                        icon = Icons.Filled.KeyboardArrowDown,
                        label = null,
                        onClick = {
                            onTapFeedback()
                            onTextEditAction(TextEditAction.CURSOR_DOWN)
                        },
                        testTag = "tool_cursor_down",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Right column: End
            Column(
                modifier = Modifier.weight(0.28f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CompactCursorButton(
                    icon = Icons.Filled.LastPage,
                    label = "End",
                    onClick = {
                        onTapFeedback()
                        onTextEditAction(TextEditAction.CURSOR_END)
                    },
                    testTag = "tool_cursor_end",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Bottom Bar: ABC + Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.modifierKeyBackground)
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .clickable {
                        onTapFeedback()
                        onReturnToAbc()
                    }
                    .padding(horizontal = 22.dp)
                    .testTag("text_tools_abc_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ABC",
                    color = colors.modifierKeyText,
                    fontFamily = keyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
            }

            val currentOnBackspace by rememberUpdatedState(onBackspace)
            val currentTapFeedback by rememberUpdatedState(onTapFeedback)
            var backspacePressed by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (backspacePressed) colors.modifierKeyPressedBackground else colors.modifierKeyBackground
                    )
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            backspacePressed = true
                            currentTapFeedback()
                            currentOnBackspace(false)
                            val repeatJob = scope.launch {
                                delay(380L)
                                while (true) {
                                    currentOnBackspace(true)
                                    delay(55L)
                                }
                            }
                            waitForUpOrCancellation()
                            repeatJob.cancel()
                            backspacePressed = false
                        }
                    }
                    .padding(horizontal = 22.dp)
                    .testTag("text_tools_backspace_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = colors.modifierKeyText,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ToolActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val hintFont = LocalLunaHintFontFamily.current
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .background(colors.modifierKeyBackground)
            .border(0.75.dp, colors.keyBorderAccent, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.accentKeyBackground,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            color = colors.modifierKeyText,
            fontFamily = hintFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun CompactCursorButton(
    icon: ImageVector,
    label: String?,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val hintFont = LocalLunaHintFontFamily.current
    val rimBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.keyBackground)
            .border(0.75.dp, rimBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.keyText,
            modifier = Modifier.size(20.dp),
        )
        if (label != null) {
            Text(
                text = label,
                color = colors.keyText,
                fontFamily = hintFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun RepeatingCursorButton(
    icon: ImageVector,
    contentDescription: String,
    onStep: () -> Unit,
    onTapFeedback: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val scope = rememberCoroutineScope()
    val currentStep by rememberUpdatedState(onStep)
    val currentFeedback by rememberUpdatedState(onTapFeedback)
    var pressed by remember { mutableStateOf(false) }
    val rimBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (pressed) colors.keyPressedBackground else colors.keyBackground)
            .border(0.75.dp, rimBorder, RoundedCornerShape(16.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    currentFeedback()
                    currentStep()
                    val repeatJob = scope.launch {
                        delay(320L)
                        while (true) {
                            currentStep()
                            delay(65L)
                        }
                    }
                    waitForUpOrCancellation()
                    repeatJob.cancel()
                    pressed = false
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.keyText,
            modifier = Modifier.size(22.dp),
        )
    }
}
