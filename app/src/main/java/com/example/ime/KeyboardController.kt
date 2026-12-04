package com.example.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.Immutable
import com.example.data.KeyboardPreferences
import com.example.dictionary.EnglishDictionary
import com.example.dictionary.SuggestionItem
import com.example.ime.gif.AnimeGifItem
import com.example.ime.model.EmojiCatalog
import com.example.ime.model.ImeActionType
import com.example.ime.model.KeyboardPage
import com.example.ime.model.ShiftState
import com.example.ime.model.TextEditAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

interface ImeConnection {
    fun commitText(text: CharSequence, newCursorPosition: Int): Boolean
    fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean
    fun finishComposingText(): Boolean
    fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean
    fun getTextBeforeCursor(n: Int, flags: Int): CharSequence?
    fun getSelectedText(flags: Int): CharSequence?
    fun getCursorCapsMode(reqModes: Int): Int
    fun performEditorAction(editorAction: Int): Boolean
    fun sendEnterKeyEvent()
    fun sendCursorMove(steps: Int)
    fun performTextEditAction(action: TextEditAction): Boolean = false
}

class AndroidImeConnection(
    private val inputConnectionProvider: () -> InputConnection?,
    private val sendEnterFallback: () -> Unit,
    private val sendDpadMove: (Int) -> Unit,
    private val sendEditKeyEvent: (Int) -> Unit = {},
) : ImeConnection {
    override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean =
        inputConnectionProvider()?.commitText(text, newCursorPosition) ?: false

    override fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean =
        inputConnectionProvider()?.setComposingText(text, newCursorPosition) ?: false

    override fun finishComposingText(): Boolean =
        inputConnectionProvider()?.finishComposingText() ?: false

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean =
        inputConnectionProvider()?.deleteSurroundingTextInCodePoints(beforeLength, afterLength) ?: false

    override fun getTextBeforeCursor(n: Int, flags: Int): CharSequence? =
        inputConnectionProvider()?.getTextBeforeCursor(n, flags)

    override fun getSelectedText(flags: Int): CharSequence? =
        inputConnectionProvider()?.getSelectedText(flags)

    override fun getCursorCapsMode(reqModes: Int): Int =
        inputConnectionProvider()?.getCursorCapsMode(reqModes) ?: 0

    override fun performEditorAction(editorAction: Int): Boolean =
        inputConnectionProvider()?.performEditorAction(editorAction) ?: false

    override fun sendEnterKeyEvent() {
        sendEnterFallback()
    }

    override fun sendCursorMove(steps: Int) {
        sendDpadMove(steps)
    }

    override fun performTextEditAction(action: TextEditAction): Boolean {
        val ic = inputConnectionProvider() ?: return false
        return when (action) {
            TextEditAction.SELECT_ALL -> ic.performContextMenuAction(android.R.id.selectAll)
            TextEditAction.COPY -> ic.performContextMenuAction(android.R.id.copy)
            TextEditAction.CUT -> ic.performContextMenuAction(android.R.id.cut)
            TextEditAction.PASTE -> ic.performContextMenuAction(android.R.id.paste)
            TextEditAction.CURSOR_UP -> {
                sendEditKeyEvent(android.view.KeyEvent.KEYCODE_DPAD_UP)
                true
            }
            TextEditAction.CURSOR_DOWN -> {
                sendEditKeyEvent(android.view.KeyEvent.KEYCODE_DPAD_DOWN)
                true
            }
            TextEditAction.CURSOR_HOME -> {
                sendEditKeyEvent(android.view.KeyEvent.KEYCODE_MOVE_HOME)
                true
            }
            TextEditAction.CURSOR_END -> {
                sendEditKeyEvent(android.view.KeyEvent.KEYCODE_MOVE_END)
                true
            }
            TextEditAction.CASE_UPPER,
            TextEditAction.CASE_LOWER,
            TextEditAction.CASE_TITLE,
            TextEditAction.CASE_CYCLE,
            TextEditAction.INSERT_DATE,
            TextEditAction.INSERT_TIME,
            TextEditAction.INSERT_SIGNATURE,
            TextEditAction.WRAP_QUOTES,
            TextEditAction.WRAP_PARENS,
            TextEditAction.DUPLICATE_LINE,
            TextEditAction.UNDO,
            TextEditAction.REDO -> false
        }
    }
}

private data class AutoCorrectionRecord(
    val original: String,
    val corrected: String,
    val trailing: String,
)

private data class TypingUndoEntry(
    val removedFromBefore: String,
    val addedToBefore: String,
)

@Immutable
data class KeyboardUiState(
    val currentPage: KeyboardPage = KeyboardPage.QWERTY,
    val shiftState: ShiftState = ShiftState.OFF,
    val suggestions: List<SuggestionItem> = emptyList(),
    val recentEmojis: List<String> = EmojiCatalog.defaultRecent,
    val recentGifs: List<AnimeGifItem> = emptyList(),
    val gifStatusMessage: String? = null,
    val gifFallbackLinkItem: AnimeGifItem? = null,
    val clipboardHistory: List<String> = emptyList(),
    val quickPasteClip: String? = null,
    val imeAction: ImeActionType = ImeActionType.ENTER,
    val isPasswordField: Boolean = false,
    val showGlobeKey: Boolean = false,
    val composingWord: String = "",
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val sessionWpm: Int = 0,
)

class KeyboardController(
    private val dictionary: EnglishDictionary,
    private val imeConnection: ImeConnection,
    private val onSwitchIme: () -> Unit = {},
    private val onOpenSettings: () -> Unit = {},
    private val onWordCommitted: (Int) -> Unit = {},
    private val timeProvider: () -> Long = { System.currentTimeMillis() },
) {
    private val _uiState = MutableStateFlow(KeyboardUiState())
    val uiState: StateFlow<KeyboardUiState> = _uiState.asStateFlow()

    private var preferences = KeyboardPreferences()
    private var currentEditorInfo: EditorInfo? = null
    private var composingWord = StringBuilder()
    private var currentAutoCorrectWord: String? = null
    private var lastAutoCorrection: AutoCorrectionRecord? = null
    private var lastShiftTapTimeMs: Long = 0L
    private var lastSpaceTapTimeMs: Long = 0L
    private val undoStack = ArrayDeque<TypingUndoEntry>()
    private val redoStack = ArrayDeque<TypingUndoEntry>()
    private var sessionStartMs: Long = 0L
    private var sessionWordCount: Int = 0
    private var pendingMathMatch: Pair<String, String>? = null

    fun updatePreferences(newPreferences: KeyboardPreferences) {
        preferences = newPreferences
        dictionary.syncCustomWords(newPreferences.customWords)
        _uiState.update { it.copy(clipboardHistory = newPreferences.clipboardHistory) }
        refreshSuggestions()
    }

    fun onStartInput(editorInfo: EditorInfo?, showGlobeKey: Boolean) {
        currentEditorInfo = editorInfo
        composingWord.clear()
        currentAutoCorrectWord = null
        lastAutoCorrection = null
        undoStack.clear()
        redoStack.clear()
        sessionStartMs = 0L
        sessionWordCount = 0
        pendingMathMatch = null

        val inputType = editorInfo?.inputType ?: InputType.TYPE_CLASS_TEXT
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        val isPassword = (inputClass == InputType.TYPE_CLASS_TEXT &&
            (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)) ||
            (inputClass == InputType.TYPE_CLASS_NUMBER &&
                variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)

        val startPage = when (inputClass) {
            InputType.TYPE_CLASS_NUMBER,
            InputType.TYPE_CLASS_PHONE,
            InputType.TYPE_CLASS_DATETIME -> KeyboardPage.SYMBOLS_PRIMARY
            else -> KeyboardPage.QWERTY
        }

        val imeAction = resolveImeAction(editorInfo)

        _uiState.update { state ->
            state.copy(
                currentPage = startPage,
                isPasswordField = isPassword,
                imeAction = imeAction,
                showGlobeKey = showGlobeKey,
                composingWord = "",
                canUndo = false,
                canRedo = false,
                sessionWpm = 0,
            )
        }

        evaluateAutoCap()
        refreshSuggestions()
    }

    fun onFinishInput() {
        composingWord.clear()
        currentAutoCorrectWord = null
        lastAutoCorrection = null
        pendingMathMatch = null
        _uiState.update { it.copy(composingWord = "", suggestions = emptyList()) }
    }

    fun onCharTyped(rawChar: String) {
        if (rawChar.isEmpty()) return
        lastAutoCorrection = null

        val state = _uiState.value
        val outputChar = if (
            state.currentPage == KeyboardPage.QWERTY &&
            state.shiftState != ShiftState.OFF &&
            rawChar.length == 1 &&
            rawChar[0].isLetter()
        ) {
            rawChar.uppercase()
        } else {
            rawChar
        }

        val isWordChar = outputChar.length == 1 &&
            (outputChar[0].isLetter() || (outputChar[0] == '\'' && composingWord.isNotEmpty()))

        if (isWordChar && !state.isPasswordField) {
            composingWord.append(outputChar)
            imeConnection.setComposingText(composingWord.toString(), 1)
            refreshSuggestions()
        } else {
            val isPunctuationBoundary = outputChar in setOf(".", ",", "!", "?", ";", ":")
            val prevBefore = if (isPunctuationBoundary && composingWord.isEmpty()) {
                imeConnection.getTextBeforeCursor(2, 0)?.toString().orEmpty()
            } else {
                ""
            }
            val precededByDigit = if (composingWord.isNotEmpty()) {
                composingWord.lastOrNull()?.isDigit() == true
            } else {
                prevBefore.lastOrNull()?.isDigit() == true
            }
            val shouldAutoSpace = preferences.autoSpaceAfterPunctuation &&
                isPunctuationBoundary &&
                !state.isPasswordField &&
                !precededByDigit

            val suffix = if (shouldAutoSpace) "$outputChar " else outputChar

            if (composingWord.isNotEmpty()) {
                val original = composingWord.toString()
                val correction = if (
                    isPunctuationBoundary &&
                    preferences.autoCorrectEnabled &&
                    !state.isPasswordField
                ) {
                    currentAutoCorrectWord
                } else {
                    null
                }

                val finalCommit = if (correction != null && correction != original) {
                    lastAutoCorrection = AutoCorrectionRecord(original, correction, suffix)
                    correction + suffix
                } else {
                    original + suffix
                }
                imeConnection.commitText(finalCommit, 1)
                pushUndoEntry(removedFromBefore = "", addedToBefore = finalCommit)
                recordWordCommitted()
                composingWord.clear()
                currentAutoCorrectWord = null
                refreshSuggestions()
            } else {
                imeConnection.commitText(suffix, 1)
                pushUndoEntry(removedFromBefore = "", addedToBefore = suffix)
                refreshSuggestions()
            }
        }

        if (state.currentPage == KeyboardPage.QWERTY && state.shiftState == ShiftState.ON_SINGLE) {
            _uiState.update { it.copy(shiftState = ShiftState.OFF) }
        } else if (!isWordChar) {
            evaluateAutoCap()
        }
    }

    fun onSpacePressed() {
        val now = timeProvider()
        val state = _uiState.value

        if (composingWord.isNotEmpty()) {
            val original = composingWord.toString()
            val shortcutExpansion = if (!state.isPasswordField) {
                preferences.textShortcuts[original.lowercase(Locale.US)]
            } else {
                null
            }
            val correction = shortcutExpansion ?: if (preferences.autoCorrectEnabled && !state.isPasswordField) {
                currentAutoCorrectWord
            } else {
                null
            }

            val committed = if (correction != null && correction != original) {
                lastAutoCorrection = AutoCorrectionRecord(original, correction, " ")
                "$correction "
            } else {
                lastAutoCorrection = null
                "$original "
            }
            imeConnection.commitText(committed, 1)
            pushUndoEntry(removedFromBefore = "", addedToBefore = committed)
            recordWordCommitted()
            composingWord.clear()
            currentAutoCorrectWord = null
            refreshSuggestions()
            lastSpaceTapTimeMs = now
            evaluateAutoCap()
            return
        }

        lastAutoCorrection = null

        // Double-space-to-period shortcut
        if (
            preferences.doubleSpacePeriod &&
            !state.isPasswordField &&
            now - lastSpaceTapTimeMs <= 420L
        ) {
            val before = imeConnection.getTextBeforeCursor(3, 0)?.toString().orEmpty()
            if (before.length >= 2 && before.endsWith(" ") && before[before.length - 2].isLetterOrDigit()) {
                imeConnection.deleteSurroundingTextInCodePoints(1, 0)
                imeConnection.commitText(". ", 1)
                pushUndoEntry(removedFromBefore = " ", addedToBefore = ". ")
                lastSpaceTapTimeMs = 0L
                evaluateAutoCap()
                return
            }
        }

        imeConnection.commitText(" ", 1)
        pushUndoEntry(removedFromBefore = "", addedToBefore = " ")
        lastSpaceTapTimeMs = now
        evaluateAutoCap()
    }

    fun onBackspacePressed(isRepeat: Boolean) {
        val state = _uiState.value

        // Revert immediate autocorrection on single backspace tap
        val correction = lastAutoCorrection
        if (!isRepeat && correction != null) {
            val targetTail = correction.corrected + correction.trailing
            val before = imeConnection.getTextBeforeCursor(targetTail.length, 0)?.toString()
            if (before == targetTail) {
                imeConnection.deleteSurroundingTextInCodePoints(targetTail.length, 0)
                composingWord.clear()
                composingWord.append(correction.original)
                imeConnection.setComposingText(correction.original, 1)
                if (!preferences.incognitoMode) {
                    dictionary.learnWord(correction.original)
                }
                lastAutoCorrection = null
                refreshSuggestions()
                return
            }
        }
        lastAutoCorrection = null

        if (composingWord.isNotEmpty()) {
            composingWord.deleteCharAt(composingWord.length - 1)
            if (composingWord.isNotEmpty()) {
                imeConnection.setComposingText(composingWord.toString(), 1)
            } else {
                imeConnection.setComposingText("", 1)
                imeConnection.finishComposingText()
                evaluateAutoCap()
            }
            refreshSuggestions()
            return
        }

        val selected = imeConnection.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            val selStr = selected.toString()
            imeConnection.commitText("", 1)
            pushUndoEntry(removedFromBefore = selStr, addedToBefore = "")
        } else {
            val charBefore = imeConnection.getTextBeforeCursor(1, 0)?.toString().orEmpty()
            imeConnection.deleteSurroundingTextInCodePoints(1, 0)
            if (charBefore.isNotEmpty() && !isRepeat) {
                pushUndoEntry(removedFromBefore = charBefore, addedToBefore = "")
            }
        }

        if (state.currentPage == KeyboardPage.QWERTY) {
            evaluateAutoCap()
            refreshSuggestions()
        }
    }

    fun onDeleteWord() {
        lastAutoCorrection = null
        if (composingWord.isNotEmpty()) {
            composingWord.clear()
            currentAutoCorrectWord = null
            imeConnection.setComposingText("", 1)
            imeConnection.finishComposingText()
            refreshSuggestions()
            evaluateAutoCap()
            return
        }

        val selected = imeConnection.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            val selStr = selected.toString()
            imeConnection.commitText("", 1)
            pushUndoEntry(removedFromBefore = selStr, addedToBefore = "")
            evaluateAutoCap()
            return
        }

        val before = imeConnection.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        if (before.isEmpty()) return

        var idx = before.length
        while (idx > 0 && before[idx - 1].isWhitespace() && before[idx - 1] != '\n') {
            idx--
        }
        if (idx > 0 && before[idx - 1] == '\n') {
            if (idx == before.length) idx--
        } else {
            val isWordChar = idx > 0 && (before[idx - 1].isLetterOrDigit() || before[idx - 1] == '\'')
            if (isWordChar) {
                while (idx > 0 && (before[idx - 1].isLetterOrDigit() || before[idx - 1] == '\'')) {
                    idx--
                }
            } else if (idx > 0) {
                while (idx > 0 && !before[idx - 1].isWhitespace() && !before[idx - 1].isLetterOrDigit()) {
                    idx--
                }
            }
        }
        val deleteCount = (before.length - idx).coerceAtLeast(1)
        val deletedSlice = before.takeLast(deleteCount)
        imeConnection.deleteSurroundingTextInCodePoints(deleteCount, 0)
        pushUndoEntry(removedFromBefore = deletedSlice, addedToBefore = "")
        evaluateAutoCap()
        refreshSuggestions()
    }

    fun onShiftPressed() {
        val now = timeProvider()
        val state = _uiState.value
        val nextShift = when {
            state.shiftState == ShiftState.CAPS_LOCK -> ShiftState.OFF
            state.shiftState == ShiftState.ON_SINGLE && (now - lastShiftTapTimeMs <= 360L) -> ShiftState.CAPS_LOCK
            state.shiftState == ShiftState.ON_SINGLE -> ShiftState.OFF
            else -> ShiftState.ON_SINGLE
        }
        lastShiftTapTimeMs = now
        _uiState.update { it.copy(shiftState = nextShift) }
    }

    fun onEnterPressed() {
        lastAutoCorrection = null
        if (composingWord.isNotEmpty()) {
            val text = composingWord.toString()
            imeConnection.commitText(text, 1)
            pushUndoEntry(removedFromBefore = "", addedToBefore = text)
            recordWordCommitted()
            composingWord.clear()
            currentAutoCorrectWord = null
            refreshSuggestions()
        }

        val info = currentEditorInfo
        val isMultiline = ((info?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val noEnterAction = ((info?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        val actionId = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION

        if (!isMultiline && !noEnterAction && actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED) {
            if (!imeConnection.performEditorAction(actionId)) {
                imeConnection.sendEnterKeyEvent()
            }
        } else {
            imeConnection.commitText("\n", 1)
            pushUndoEntry(removedFromBefore = "", addedToBefore = "\n")
            evaluateAutoCap()
        }
    }

    fun onSuggestionSelected(item: SuggestionItem) {
        lastAutoCorrection = null
        if (item.isMathResult) {
            val match = pendingMathMatch
            val rawResult = item.text.removePrefix("=").trim()
            if (match != null) {
                val (expr, _) = match
                if (expr.endsWith("=")) {
                    imeConnection.commitText(rawResult, 1)
                    pushUndoEntry(removedFromBefore = "", addedToBefore = rawResult)
                } else {
                    val before = imeConnection.getTextBeforeCursor(expr.length, 0)?.toString().orEmpty()
                    if (before == expr) {
                        imeConnection.deleteSurroundingTextInCodePoints(expr.length, 0)
                        imeConnection.commitText(rawResult, 1)
                        pushUndoEntry(removedFromBefore = expr, addedToBefore = rawResult)
                    } else {
                        imeConnection.commitText(rawResult, 1)
                        pushUndoEntry(removedFromBefore = "", addedToBefore = rawResult)
                    }
                }
            } else {
                imeConnection.commitText(rawResult, 1)
                pushUndoEntry(removedFromBefore = "", addedToBefore = rawResult)
            }
            pendingMathMatch = null
            refreshSuggestions()
            return
        }

        if (item.isRawKeep && !preferences.incognitoMode) {
            dictionary.learnWord(item.text)
        }

        val committed = "${item.text} "
        if (composingWord.isNotEmpty()) {
            imeConnection.commitText(committed, 1)
            composingWord.clear()
            currentAutoCorrectWord = null
        } else {
            imeConnection.commitText(committed, 1)
        }
        pushUndoEntry(removedFromBefore = "", addedToBefore = committed)
        recordWordCommitted()

        refreshSuggestions()
        evaluateAutoCap()
    }

    fun onPageSelected(page: KeyboardPage) {
        if (page != KeyboardPage.QWERTY && composingWord.isNotEmpty()) {
            imeConnection.commitText(composingWord.toString(), 1)
            composingWord.clear()
            currentAutoCorrectWord = null
            refreshSuggestions()
        }
        _uiState.update { it.copy(currentPage = page) }
    }

    fun onEmojiSelected(emoji: String) {
        lastAutoCorrection = null
        if (composingWord.isNotEmpty()) {
            imeConnection.commitText(composingWord.toString(), 1)
            composingWord.clear()
            currentAutoCorrectWord = null
            refreshSuggestions()
        }
        imeConnection.commitText(emoji, 1)
        _uiState.update { state ->
            val updatedRecents = (listOf(emoji) + state.recentEmojis.filter { it != emoji }).take(16)
            state.copy(recentEmojis = updatedRecents)
        }
    }

    fun flushComposingWordForMedia() {
        lastAutoCorrection = null
        if (composingWord.isNotEmpty()) {
            imeConnection.commitText(composingWord.toString(), 1)
            composingWord.clear()
            currentAutoCorrectWord = null
            refreshSuggestions()
        } else {
            imeConnection.finishComposingText()
        }
    }

    fun onGifUsed(
        gif: AnimeGifItem,
        statusMessage: String? = null,
        fallbackLinkItem: AnimeGifItem? = null,
    ) {
        flushComposingWordForMedia()
        _uiState.update { state ->
            val updatedRecents = (listOf(gif) + state.recentGifs.filter { it.url != gif.url }).take(16)
            state.copy(
                recentGifs = updatedRecents,
                gifStatusMessage = statusMessage,
                gifFallbackLinkItem = fallbackLinkItem,
            )
        }
    }

    fun onSendGifFallbackLink(gif: AnimeGifItem) {
        flushComposingWordForMedia()
        imeConnection.commitText(gif.url, 1)
        _uiState.update { state ->
            val updatedRecents = (listOf(gif) + state.recentGifs.filter { it.url != gif.url }).take(16)
            state.copy(
                recentGifs = updatedRecents,
                gifStatusMessage = "Inserted GIF link",
                gifFallbackLinkItem = null,
            )
        }
    }

    fun onSetGifStatus(
        message: String?,
        fallbackLinkItem: AnimeGifItem? = null,
    ) {
        _uiState.update {
            it.copy(
                gifStatusMessage = message,
                gifFallbackLinkItem = fallbackLinkItem,
            )
        }
    }

    fun onClipboardCopied(text: String) {
        if (text.isBlank() || preferences.incognitoMode) return
        _uiState.update { state ->
            val pinned = preferences.pinnedClipboardClips
            val pinnedItems = state.clipboardHistory.filter { it in pinned && it != text }
            val unpinnedItems = state.clipboardHistory.filter { it !in pinned && it != text }
            val updated = if (text in pinned) {
                listOf(text) + pinnedItems + unpinnedItems.take(20)
            } else {
                pinnedItems + (listOf(text) + unpinnedItems).take(20)
            }
            state.copy(
                clipboardHistory = updated,
                quickPasteClip = text,
            )
        }
    }

    fun onQuickPastePressed() {
        val clip = _uiState.value.quickPasteClip ?: return
        pasteText(clip)
        _uiState.update { it.copy(quickPasteClip = null) }
    }

    fun onDismissQuickPaste() {
        _uiState.update { it.copy(quickPasteClip = null) }
    }

    fun onClipboardItemSelected(text: String) {
        pasteText(text)
        _uiState.update {
            it.copy(
                quickPasteClip = null,
                currentPage = KeyboardPage.QWERTY,
            )
        }
    }

    fun onClipboardClipRemoved(text: String) {
        _uiState.update { state ->
            state.copy(
                clipboardHistory = state.clipboardHistory.filter { it != text },
                quickPasteClip = if (state.quickPasteClip == text) null else state.quickPasteClip,
            )
        }
    }

    fun onClipboardCleared() {
        val pinned = preferences.pinnedClipboardClips
        _uiState.update { state ->
            val keptPinned = state.clipboardHistory.filter { it in pinned }
            state.copy(
                clipboardHistory = keptPinned,
                quickPasteClip = if (state.quickPasteClip in pinned) state.quickPasteClip else null,
            )
        }
    }

    private fun pasteText(text: String) {
        lastAutoCorrection = null
        if (composingWord.isNotEmpty()) {
            val comp = composingWord.toString()
            imeConnection.commitText(comp, 1)
            pushUndoEntry(removedFromBefore = "", addedToBefore = comp)
            composingWord.clear()
            currentAutoCorrectWord = null
            refreshSuggestions()
        }
        imeConnection.commitText(text, 1)
        pushUndoEntry(removedFromBefore = "", addedToBefore = text)
        evaluateAutoCap()
    }

    fun onMoveCursor(steps: Int) {
        if (steps == 0) return
        lastAutoCorrection = null
        if (composingWord.isNotEmpty()) {
            imeConnection.commitText(composingWord.toString(), 1)
            composingWord.clear()
            currentAutoCorrectWord = null
            refreshSuggestions()
        }
        imeConnection.sendCursorMove(steps)
    }

    fun onUndoPressed() {
        lastAutoCorrection = null
        if (composingWord.isNotEmpty()) {
            composingWord.clear()
            currentAutoCorrectWord = null
            imeConnection.setComposingText("", 1)
            imeConnection.finishComposingText()
            refreshSuggestions()
            return
        }
        val entry = undoStack.removeLastOrNull() ?: return
        if (entry.addedToBefore.isNotEmpty()) {
            val currentBefore = imeConnection.getTextBeforeCursor(entry.addedToBefore.length, 0)?.toString().orEmpty()
            if (currentBefore == entry.addedToBefore) {
                imeConnection.deleteSurroundingTextInCodePoints(entry.addedToBefore.length, 0)
            } else {
                syncUndoRedoFlags()
                return
            }
        }
        if (entry.removedFromBefore.isNotEmpty()) {
            imeConnection.commitText(entry.removedFromBefore, 1)
        }
        redoStack.addLast(entry)
        if (redoStack.size > MAX_UNDO_STEPS) redoStack.removeFirst()
        syncUndoRedoFlags()
        evaluateAutoCap()
        refreshSuggestions()
    }

    fun onRedoPressed() {
        lastAutoCorrection = null
        val entry = redoStack.removeLastOrNull() ?: return
        if (entry.removedFromBefore.isNotEmpty()) {
            val currentBefore = imeConnection.getTextBeforeCursor(entry.removedFromBefore.length, 0)?.toString().orEmpty()
            if (currentBefore == entry.removedFromBefore) {
                imeConnection.deleteSurroundingTextInCodePoints(entry.removedFromBefore.length, 0)
            } else {
                syncUndoRedoFlags()
                return
            }
        }
        if (entry.addedToBefore.isNotEmpty()) {
            imeConnection.commitText(entry.addedToBefore, 1)
        }
        undoStack.addLast(entry)
        if (undoStack.size > MAX_UNDO_STEPS) undoStack.removeFirst()
        syncUndoRedoFlags()
        evaluateAutoCap()
        refreshSuggestions()
    }

    fun onCommitCalculatedResult(text: String) {
        if (text.isBlank()) return
        pasteText(text)
    }

    fun onTextEditAction(action: TextEditAction) {
        lastAutoCorrection = null
        if (composingWord.isNotEmpty()) {
            val comp = composingWord.toString()
            imeConnection.commitText(comp, 1)
            pushUndoEntry(removedFromBefore = "", addedToBefore = comp)
            composingWord.clear()
            currentAutoCorrectWord = null
            refreshSuggestions()
        }
        when (action) {
            TextEditAction.UNDO -> onUndoPressed()
            TextEditAction.REDO -> onRedoPressed()
            TextEditAction.CASE_UPPER,
            TextEditAction.CASE_LOWER,
            TextEditAction.CASE_TITLE,
            TextEditAction.CASE_CYCLE -> applyCaseTransform(action)
            TextEditAction.INSERT_DATE -> {
                val formatted = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timeProvider()))
                imeConnection.commitText(formatted, 1)
                pushUndoEntry(removedFromBefore = "", addedToBefore = formatted)
            }
            TextEditAction.INSERT_TIME -> {
                val formatted = SimpleDateFormat("HH:mm", Locale.US).format(Date(timeProvider()))
                imeConnection.commitText(formatted, 1)
                pushUndoEntry(removedFromBefore = "", addedToBefore = formatted)
            }
            TextEditAction.INSERT_SIGNATURE -> {
                val sig = preferences.customSignature.trim()
                if (sig.isNotEmpty()) {
                    imeConnection.commitText(sig, 1)
                    pushUndoEntry(removedFromBefore = "", addedToBefore = sig)
                }
            }
            TextEditAction.WRAP_QUOTES -> applyPairWrap("\"", "\"")
            TextEditAction.WRAP_PARENS -> applyPairWrap("(", ")")
            TextEditAction.DUPLICATE_LINE -> duplicateCurrentLine()
            else -> imeConnection.performTextEditAction(action)
        }
    }

    private fun applyPairWrap(open: String, close: String) {
        val selected = imeConnection.getSelectedText(0)?.toString()
        if (!selected.isNullOrEmpty()) {
            imeConnection.commitText("$open$selected$close", 1)
            return
        }
        val before = imeConnection.getTextBeforeCursor(40, 0)?.toString().orEmpty()
        var end = before.length
        while (end > 0 && before[end - 1].isWhitespace()) {
            end--
        }
        var start = end
        while (start > 0 && !before[start - 1].isWhitespace()) {
            start--
        }
        if (end > start && end == before.length) {
            val word = before.substring(start, end)
            imeConnection.deleteSurroundingTextInCodePoints(before.length - start, 0)
            imeConnection.commitText("$open$word$close", 1)
        } else {
            imeConnection.commitText("$open$close", 1)
            imeConnection.sendCursorMove(-1)
        }
    }

    private fun duplicateCurrentLine() {
        val selected = imeConnection.getSelectedText(0)?.toString()
        if (!selected.isNullOrEmpty()) {
            imeConnection.commitText("$selected\n$selected", 1)
            return
        }
        val before = imeConnection.getTextBeforeCursor(160, 0)?.toString().orEmpty()
        if (before.isEmpty()) return
        val lastNewline = before.lastIndexOf('\n')
        val line = if (lastNewline >= 0) before.substring(lastNewline + 1) else before
        if (line.isNotEmpty()) {
            imeConnection.commitText("\n$line", 1)
        }
    }

    private fun applyCaseTransform(action: TextEditAction) {
        val selected = imeConnection.getSelectedText(0)?.toString()
        if (!selected.isNullOrEmpty()) {
            imeConnection.commitText(transformCase(selected, action), 1)
            return
        }
        val before = imeConnection.getTextBeforeCursor(40, 0)?.toString().orEmpty()
        if (before.isEmpty()) return

        var end = before.length
        while (end > 0 && before[end - 1].isWhitespace()) {
            end--
        }
        var start = end
        while (start > 0 && !before[start - 1].isWhitespace()) {
            start--
        }
        if (end <= start) return
        val word = before.substring(start, end)
        val trailingSpaces = before.substring(end)
        val deleteCount = before.length - start
        imeConnection.deleteSurroundingTextInCodePoints(deleteCount, 0)
        imeConnection.commitText(transformCase(word, action) + trailingSpaces, 1)
    }

    private fun transformCase(text: String, action: TextEditAction): String {
        return when (action) {
            TextEditAction.CASE_UPPER -> text.uppercase(Locale.US)
            TextEditAction.CASE_LOWER -> text.lowercase(Locale.US)
            TextEditAction.CASE_TITLE -> toTitleCase(text)
            TextEditAction.CASE_CYCLE -> when {
                text == text.lowercase(Locale.US) -> toTitleCase(text)
                text == text.uppercase(Locale.US) -> text.lowercase(Locale.US)
                else -> text.uppercase(Locale.US)
            }
            else -> text
        }
    }

    private fun toTitleCase(text: String): String =
        text.split(Regex("(\\s+)")).joinToString("") { part ->
            if (part.isBlank()) {
                part
            } else {
                part.lowercase(Locale.US).replaceFirstChar { ch ->
                    if (ch.isLowerCase()) ch.titlecase(Locale.US) else ch.toString()
                }
            }
        }

    fun onGlobePressed() {
        onSwitchIme()
    }

    fun onSettingsPressed() {
        onOpenSettings()
    }

    private fun recordWordCommitted() {
        val now = timeProvider()
        if (sessionStartMs == 0L) {
            sessionStartMs = now
        }
        sessionWordCount++
        val elapsedMs = (now - sessionStartMs).coerceAtLeast(1500L)
        val computedWpm = ((sessionWordCount * 60_000f) / elapsedMs).roundToInt().coerceIn(1, 240)
        _uiState.update { it.copy(sessionWpm = computedWpm) }
        if (!preferences.incognitoMode && !_uiState.value.isPasswordField) {
            onWordCommitted(1)
        }
    }

    private fun pushUndoEntry(removedFromBefore: String, addedToBefore: String) {
        if (removedFromBefore.isEmpty() && addedToBefore.isEmpty()) return
        undoStack.addLast(TypingUndoEntry(removedFromBefore, addedToBefore))
        while (undoStack.size > MAX_UNDO_STEPS) {
            undoStack.removeFirst()
        }
        redoStack.clear()
        syncUndoRedoFlags()
    }

    private fun syncUndoRedoFlags() {
        _uiState.update {
            it.copy(
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
            )
        }
    }

    private fun refreshSuggestions() {
        val word = composingWord.toString()
        val isPassword = _uiState.value.isPasswordField
        if (isPassword) {
            currentAutoCorrectWord = null
            pendingMathMatch = null
            _uiState.update { it.copy(composingWord = word, suggestions = emptyList()) }
            return
        }

        if (word.isEmpty()) {
            val tail = imeConnection.getTextBeforeCursor(32, 0)?.toString().orEmpty()
            val mathExpr = tail.takeLastWhile { !it.isWhitespace() }
            val evaluated = if (mathExpr.isNotEmpty()) EnglishDictionary.evaluateMathExpression(mathExpr) else null
            if (evaluated != null) {
                pendingMathMatch = mathExpr to evaluated
                currentAutoCorrectWord = null
                _uiState.update {
                    it.copy(
                        composingWord = "",
                        suggestions = listOf(
                            SuggestionItem(
                                text = "= $evaluated",
                                isMathResult = true,
                            )
                        ),
                    )
                }
                return
            }
        }
        pendingMathMatch = null

        val result = dictionary.suggest(
            rawInput = word,
            maxResults = 3,
            sensitivity = preferences.autoCorrectSensitivity,
        )
        val shortcutExpansion = if (word.isNotEmpty()) {
            preferences.textShortcuts[word.lowercase(Locale.US)]
        } else {
            null
        }
        currentAutoCorrectWord = shortcutExpansion ?: if (preferences.autoCorrectEnabled) result.autoCorrectWord else null
        val baseSuggestions = if (preferences.autoCorrectEnabled) {
            result.suggestions
        } else {
            result.suggestions.map { it.copy(isAutoCorrect = false) }
        }
        val adjustedSuggestions = if (shortcutExpansion != null) {
            (listOf(
                SuggestionItem(
                    text = shortcutExpansion,
                    isAutoCorrect = true,
                    isShortcut = true,
                )
            ) + baseSuggestions.filterNot { it.text == shortcutExpansion }).take(3)
        } else {
            baseSuggestions
        }

        _uiState.update {
            it.copy(
                composingWord = word,
                suggestions = adjustedSuggestions,
            )
        }
    }

    companion object {
        private const val MAX_UNDO_STEPS = 25
    }

    private fun evaluateAutoCap() {
        val state = _uiState.value
        if (state.shiftState == ShiftState.CAPS_LOCK) return
        if (!preferences.autoCapEnabled || state.isPasswordField) {
            if (state.shiftState != ShiftState.OFF) {
                _uiState.update { it.copy(shiftState = ShiftState.OFF) }
            }
            return
        }

        val info = currentEditorInfo
        val inputType = info?.inputType ?: InputType.TYPE_CLASS_TEXT
        val capMode = imeConnection.getCursorCapsMode(inputType)

        val shouldCapFromText = if (capMode == 0 && (inputType and InputType.TYPE_TEXT_FLAG_CAP_SENTENCES) != 0) {
            val before = imeConnection.getTextBeforeCursor(4, 0)?.toString()
            before.isNullOrEmpty() || before.endsWith(". ") || before.endsWith("! ") || before.endsWith("? ") || before.endsWith("\n")
        } else {
            false
        }

        val shouldCap = capMode != 0 || shouldCapFromText
        _uiState.update {
            it.copy(shiftState = if (shouldCap) ShiftState.ON_SINGLE else ShiftState.OFF)
        }
    }

    private fun resolveImeAction(info: EditorInfo?): ImeActionType {
        if (info == null) return ImeActionType.ENTER
        val isMultiline = (info.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val noEnterAction = (info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (isMultiline || noEnterAction) return ImeActionType.ENTER

        return when (info.imeOptions and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_GO -> ImeActionType.GO
            EditorInfo.IME_ACTION_SEARCH -> ImeActionType.SEARCH
            EditorInfo.IME_ACTION_SEND -> ImeActionType.SEND
            EditorInfo.IME_ACTION_NEXT -> ImeActionType.NEXT
            EditorInfo.IME_ACTION_DONE -> ImeActionType.DONE
            else -> ImeActionType.ENTER
        }
    }
}
