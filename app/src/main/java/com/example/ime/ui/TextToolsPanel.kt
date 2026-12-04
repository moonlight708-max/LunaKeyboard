package com.example.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.dictionary.EnglishDictionary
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
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    sessionWpm: Int = 0,
    hasSignature: Boolean = false,
    onMoveCursor: (Int) -> Unit,
    onTextEditAction: (TextEditAction) -> Unit,
    onUndoPressed: () -> Unit = { onTextEditAction(TextEditAction.UNDO) },
    onRedoPressed: () -> Unit = { onTextEditAction(TextEditAction.REDO) },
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
    val density = LocalDensity.current
    val scale = heightScale.coerceIn(0.80f, 1.25f)
    val rimBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)
    var showCalculator by remember { mutableStateOf(false) }
    var calcExpression by remember { mutableStateOf("") }
    val calcResult = remember(calcExpression) {
        if (calcExpression.isBlank()) null else EnglishDictionary.evaluateMathExpression(calcExpression)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.deckBackground)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Row 1: Quick Clipboard & Selection Capsule Pills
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

        // Row 2: Undo/Redo + Mode Toggle + Transform Chips + Signature
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.modifierKeyBackground)
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .alpha(if (canUndo) 1f else 0.45f)
                    .clickable(enabled = canUndo) {
                        onTapFeedback()
                        onUndoPressed()
                    }
                    .padding(horizontal = 10.dp)
                    .testTag("tool_undo"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = stringResource(R.string.cd_undo),
                    tint = colors.accentKeyBackground,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Undo",
                    color = colors.modifierKeyText,
                    fontFamily = hintFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.modifierKeyBackground)
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .alpha(if (canRedo) 1f else 0.45f)
                    .clickable(enabled = canRedo) {
                        onTapFeedback()
                        onRedoPressed()
                    }
                    .padding(horizontal = 10.dp)
                    .testTag("tool_redo"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = stringResource(R.string.cd_redo),
                    tint = colors.accentKeyBackground,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Redo",
                    color = colors.modifierKeyText,
                    fontFamily = hintFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (showCalculator) colors.accentKeyBackground else colors.modifierKeyBackground
                    )
                    .border(
                        0.75.dp,
                        if (showCalculator) Color.White.copy(alpha = 0.35f) else rimBorder,
                        RoundedCornerShape(50),
                    )
                    .clickable {
                        onTapFeedback()
                        showCalculator = !showCalculator
                    }
                    .padding(horizontal = 11.dp)
                    .testTag("tool_calc_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Calculate,
                    contentDescription = "Quick calculator",
                    tint = if (showCalculator) colors.accentKeyText else colors.accentKeyBackground,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = if (showCalculator) "D-Pad" else "Calc",
                    color = if (showCalculator) colors.accentKeyText else colors.modifierKeyText,
                    fontFamily = hintFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }

            listOf(
                Triple("aA Cycle", TextEditAction.CASE_CYCLE, "tool_case_cycle"),
                Triple("Sign", TextEditAction.INSERT_SIGNATURE, "tool_insert_signature"),
                Triple("UPPER", TextEditAction.CASE_UPPER, "tool_case_upper"),
                Triple("lower", TextEditAction.CASE_LOWER, "tool_case_lower"),
                Triple("Title", TextEditAction.CASE_TITLE, "tool_case_title"),
                Triple("\"Wrap\"", TextEditAction.WRAP_QUOTES, "tool_wrap_quotes"),
                Triple("(Wrap)", TextEditAction.WRAP_PARENS, "tool_wrap_parens"),
                Triple("Dup Line", TextEditAction.DUPLICATE_LINE, "tool_duplicate_line"),
                Triple("Date", TextEditAction.INSERT_DATE, "tool_insert_date"),
                Triple("Time", TextEditAction.INSERT_TIME, "tool_insert_time"),
            ).forEach { (label, action, tag) ->
                val isSignature = action == TextEditAction.INSERT_SIGNATURE
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isSignature && hasSignature) {
                                colors.accentKeyBackground.copy(alpha = 0.22f)
                            } else {
                                colors.modifierKeyBackground
                            }
                        )
                        .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                        .clickable {
                            onTapFeedback()
                            onTextEditAction(action)
                        }
                        .padding(horizontal = 11.dp)
                        .testTag(tag),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = colors.modifierKeyText,
                        fontFamily = hintFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
            }
        }

        // Row 3: 1-Tap Quick Symbols & Personal Shortcuts Strip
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
                        .height(28.dp)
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
                        .height(28.dp)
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

        val centerHeight = (108.dp * scale).coerceIn(92.dp, 136.dp)
        if (showCalculator) {
            // Inline Quick Mini-Calculator Pad
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(centerHeight + 24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.keyBackground.copy(alpha = 0.85f))
                    .border(0.75.dp, rimBorder, RoundedCornerShape(16.dp))
                    .padding(6.dp)
                    .testTag("tool_calculator_pad"),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildString {
                            append(if (calcExpression.isEmpty()) "Enter expression…" else calcExpression)
                            if (calcResult != null) append(" = $calcResult")
                        },
                        color = if (calcResult != null) colors.accentKeyBackground else colors.keyText,
                        fontFamily = keyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (calcExpression.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .height(24.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.modifierKeyBackground)
                                .clickable {
                                    onTapFeedback()
                                    calcExpression = ""
                                }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("C", color = colors.modifierKeyText, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .height(24.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (calcResult != null) colors.accentKeyBackground else colors.modifierKeyBackground
                            )
                            .alpha(if (calcResult != null) 1f else 0.45f)
                            .clickable(enabled = calcResult != null) {
                                val value = calcResult ?: return@clickable
                                onTapFeedback()
                                onInsertSnippet(value)
                                calcExpression = value
                            }
                            .padding(horizontal = 10.dp)
                            .testTag("tool_calc_insert"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (calcResult != null) "Insert $calcResult" else "Insert",
                            color = if (calcResult != null) colors.accentKeyText else colors.modifierKeyText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }

                val calcRows = listOf(
                    listOf("7", "8", "9", "/", "("),
                    listOf("4", "5", "6", "*", ")"),
                    listOf("1", "2", "3", "-", "⌫"),
                    listOf("0", ".", "%", "+", "="),
                )
                calcRows.forEach { rowTokens ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        rowTokens.forEach { token ->
                            val isOp = token in listOf("/", "*", "-", "+", "%", "=", "(", ")")
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (token == "=") colors.accentKeyBackground
                                        else if (isOp) colors.modifierKeyBackground
                                        else colors.suggestionPillBackground
                                    )
                                    .clickable {
                                        onTapFeedback()
                                        when (token) {
                                            "⌫" -> if (calcExpression.isNotEmpty()) {
                                                calcExpression = calcExpression.dropLast(1)
                                            }
                                            "=" -> if (calcResult != null) {
                                                calcExpression = calcResult
                                            }
                                            else -> calcExpression += token
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = when (token) {
                                        "*" -> "×"
                                        "/" -> "÷"
                                        else -> token
                                    },
                                    color = if (token == "=") colors.accentKeyText else colors.keyText,
                                    fontFamily = keyFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Precision 4-Way Cursor D-Pad + Interactive 2D Cursor Trackpad
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(centerHeight),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left column: Home & Delete Word
                Column(
                    modifier = Modifier.weight(0.24f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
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
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.modifierKeyBackground)
                            .border(0.75.dp, rimBorder, RoundedCornerShape(14.dp))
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
                            fontSize = 11.5.sp,
                            maxLines = 1,
                        )
                    }
                }

                // Center 4-way D-Pad
                Column(
                    modifier = Modifier.weight(0.38f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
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
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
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

                // Right column: Interactive 2D Touch Cursor Trackpad + End
                Column(
                    modifier = Modifier.weight(0.38f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    val stepPxX = with(density) { 12.dp.toPx() }
                    val stepPxY = with(density) { 24.dp.toPx() }
                    val currentMoveCursor by rememberUpdatedState(onMoveCursor)
                    val currentEditAction by rememberUpdatedState(onTextEditAction)
                    val currentFeedback by rememberUpdatedState(onTapFeedback)
                    var accumX by remember { mutableFloatStateOf(0f) }
                    var accumY by remember { mutableFloatStateOf(0f) }

                    Column(
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.suggestionPillBackground)
                            .border(0.75.dp, colors.accentKeyBackground.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = {
                                        accumX = 0f
                                        accumY = 0f
                                        currentFeedback()
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        accumX += dragAmount.x
                                        accumY += dragAmount.y
                                        val stepsX = (accumX / stepPxX).toInt()
                                        if (stepsX != 0) {
                                            currentMoveCursor(stepsX)
                                            accumX -= stepsX * stepPxX
                                        }
                                        val stepsY = (accumY / stepPxY).toInt()
                                        if (stepsY != 0) {
                                            val action = if (stepsY < 0) TextEditAction.CURSOR_UP else TextEditAction.CURSOR_DOWN
                                            repeat(kotlin.math.abs(stepsY)) { currentEditAction(action) }
                                            accumY -= stepsY * stepPxY
                                        }
                                    },
                                )
                            }
                            .testTag("tool_cursor_trackpad"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TouchApp,
                            contentDescription = "2D Cursor Trackpad",
                            tint = colors.accentKeyBackground,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "2D Trackpad",
                            color = colors.keyText,
                            fontFamily = hintFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }

                    CompactCursorButton(
                        icon = Icons.Filled.LastPage,
                        label = "End",
                        onClick = {
                            onTapFeedback()
                            onTextEditAction(TextEditAction.CURSOR_END)
                        },
                        testTag = "tool_cursor_end",
                        modifier = Modifier.weight(0.75f),
                    )
                }
            }
        }

        // Bottom Bar: ABC + Live WPM Badge + Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.modifierKeyBackground)
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .clickable {
                        onTapFeedback()
                        onReturnToAbc()
                    }
                    .padding(horizontal = 20.dp)
                    .testTag("text_tools_abc_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ABC",
                    color = colors.modifierKeyText,
                    fontFamily = keyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.suggestionPillBackground)
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("tool_wpm_badge"),
            ) {
                Text(
                    text = if (sessionWpm > 0) "$sessionWpm WPM" else "Typing Ready",
                    color = colors.keyHintText,
                    fontFamily = hintFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            val currentOnBackspace by rememberUpdatedState(onBackspace)
            val currentTapFeedback by rememberUpdatedState(onTapFeedback)
            var backspacePressed by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .height(42.dp)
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
                    .padding(horizontal = 20.dp)
                    .testTag("text_tools_backspace_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = colors.modifierKeyText,
                    modifier = Modifier.size(19.dp),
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
