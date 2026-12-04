package com.example.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.example.data.KeyboardPreferences
import com.example.dictionary.EnglishDictionary
import com.example.ime.gif.AnimeGifItem
import com.example.ime.model.ImeActionType
import com.example.ime.model.KeySpec
import com.example.ime.model.KeyboardLayouts
import com.example.ime.model.KeyboardPage
import com.example.ime.model.ShiftState
import com.example.ime.model.SpecialKeyType
import com.example.ime.model.TextEditAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeImeConnection : ImeConnection {
    val buffer = StringBuilder()
    var composing = ""
    var lastPerformedAction: Int? = null
    val performedTextActions = mutableListOf<TextEditAction>()

    override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean {
        if (composing.isNotEmpty()) {
            val start = buffer.length - composing.length
            if (start >= 0) buffer.delete(start, buffer.length)
            composing = ""
        }
        buffer.append(text)
        return true
    }

    override fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean {
        if (composing.isNotEmpty()) {
            val start = buffer.length - composing.length
            if (start >= 0) buffer.delete(start, buffer.length)
        }
        composing = text.toString()
        buffer.append(composing)
        return true
    }

    override fun finishComposingText(): Boolean {
        composing = ""
        return true
    }

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean {
        val removeCount = beforeLength.coerceAtMost(buffer.length)
        buffer.delete(buffer.length - removeCount, buffer.length)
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

    override fun performEditorAction(editorAction: Int): Boolean {
        lastPerformedAction = editorAction
        return true
    }

    override fun sendEnterKeyEvent() {
        buffer.append('\n')
    }

    override fun sendCursorMove(steps: Int) = Unit

    override fun performTextEditAction(action: TextEditAction): Boolean {
        performedTextActions.add(action)
        return true
    }
}

class KeyboardControllerTest {

    private lateinit var dictionary: EnglishDictionary
    private lateinit var connection: FakeImeConnection
    private lateinit var controller: KeyboardController
    private var currentTime = 1000L

    @Before
    fun setup() {
        dictionary = EnglishDictionary().apply {
            loadLines(sequenceOf("the", "hello", "world", "luna", "keyboard"))
        }
        connection = FakeImeConnection()
        controller = KeyboardController(
            dictionary = dictionary,
            imeConnection = connection,
            timeProvider = { currentTime },
        )
        controller.updatePreferences(KeyboardPreferences(autoCapEnabled = false))
    }

    @Test
    fun `autocorrects typo on space and reverts on immediate backspace`() {
        "helo".forEach { controller.onCharTyped(it.toString()) }
        controller.onSpacePressed()
        assertEquals("hello ", connection.buffer.toString())

        // Immediate backspace restores original typo into composing buffer
        controller.onBackspacePressed(isRepeat = false)
        assertEquals("helo", connection.buffer.toString())
        assertEquals("helo", connection.composing)
    }

    @Test
    fun `double space converts trailing space to period and space`() {
        "hello".forEach { controller.onCharTyped(it.toString()) }
        currentTime = 1000L
        controller.onSpacePressed()
        currentTime = 1150L
        controller.onSpacePressed()
        assertEquals("hello. ", connection.buffer.toString())
    }

    @Test
    fun `password input disables suggestions and hides composing`() {
        val info = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            imeOptions = EditorInfo.IME_ACTION_DONE
        }
        controller.onStartInput(info, showGlobeKey = false)
        assertTrue(controller.uiState.value.isPasswordField)
        assertEquals(ImeActionType.DONE, controller.uiState.value.imeAction)

        controller.onCharTyped("a")
        assertTrue(controller.uiState.value.suggestions.isEmpty())
        assertEquals("a", connection.buffer.toString())
    }

    @Test
    fun `emoji selection commits emoji and updates recents`() {
        controller.onPageSelected(KeyboardPage.EMOJI)
        controller.onEmojiSelected("🌙")
        assertEquals("🌙", connection.buffer.toString())
        assertEquals("🌙", controller.uiState.value.recentEmojis.first())
    }

    @Test
    fun `double tap shift activates caps lock`() {
        currentTime = 1000L
        controller.onShiftPressed()
        assertEquals(ShiftState.ON_SINGLE, controller.uiState.value.shiftState)
        currentTime = 1200L
        controller.onShiftPressed()
        assertEquals(ShiftState.CAPS_LOCK, controller.uiState.value.shiftState)
    }

    @Test
    fun `clipboard copy triggers quick paste bar and supports paste, remove, and clear`() {
        controller.onClipboardCopied("Hello Luna")
        assertEquals("Hello Luna", controller.uiState.value.quickPasteClip)
        assertEquals(listOf("Hello Luna"), controller.uiState.value.clipboardHistory)

        controller.onQuickPastePressed()
        assertEquals("Hello Luna", connection.buffer.toString())
        assertNull(controller.uiState.value.quickPasteClip)

        controller.onClipboardCopied("Second clip")
        assertEquals("Second clip", controller.uiState.value.quickPasteClip)
        controller.onDismissQuickPaste()
        assertNull(controller.uiState.value.quickPasteClip)

        controller.onPageSelected(KeyboardPage.CLIPBOARD)
        controller.onClipboardItemSelected("Second clip")
        assertEquals("Hello LunaSecond clip", connection.buffer.toString())
        assertEquals(KeyboardPage.QWERTY, controller.uiState.value.currentPage)

        controller.onClipboardClipRemoved("Hello Luna")
        assertEquals(listOf("Second clip"), controller.uiState.value.clipboardHistory)

        controller.onClipboardCleared()
        assertTrue(controller.uiState.value.clipboardHistory.isEmpty())
    }

    @Test
    fun `keyboard key rows contain no duplicate emoji button`() {
        val allPages = listOf(
            KeyboardLayouts.qwertyRows(showNumberRow = true, showGlobeKey = true),
            KeyboardLayouts.qwertyRows(showNumberRow = false, showGlobeKey = false),
            KeyboardLayouts.symbolsPrimaryRows,
            KeyboardLayouts.symbolsSecondaryRows,
        )
        allPages.forEach { rows ->
            val hasEmojiActionKey = rows.flatten().any { spec ->
                spec is KeySpec.ActionKey && spec.type == SpecialKeyType.EMOJI
            }
            assertFalse(hasEmojiActionKey)
        }
    }

    @Test
    fun `gif selection updates recent anime gifs and status message`() {
        controller.onPageSelected(KeyboardPage.GIF)
        assertEquals(KeyboardPage.GIF, controller.uiState.value.currentPage)

        val loveGif = AnimeGifItem(
            url = "https://nekos.best/api/v2/hug/sample1.gif",
            tag = "hug",
            title = "Anime Hug",
        )
        val danceGif = AnimeGifItem(
            url = "https://nekos.best/api/v2/dance/sample2.gif",
            tag = "dance",
            title = "Anime Dance",
        )

        controller.onGifUsed(loveGif, "Sent anime GIF!")
        controller.onGifUsed(danceGif, "Sent anime GIF!")
        controller.onGifUsed(loveGif, "Sent anime GIF!")

        assertEquals(listOf(loveGif, danceGif), controller.uiState.value.recentGifs)
        assertEquals("Sent anime GIF!", controller.uiState.value.gifStatusMessage)
        assertNull(controller.uiState.value.gifFallbackLinkItem)

        controller.onGifUsed(
            danceGif,
            statusMessage = "GIF copied — tap Paste in chat",
            fallbackLinkItem = danceGif,
        )
        assertEquals(danceGif, controller.uiState.value.gifFallbackLinkItem)

        controller.onSendGifFallbackLink(danceGif)
        assertEquals(danceGif.url, connection.buffer.toString())
        assertNull(controller.uiState.value.gifFallbackLinkItem)
        assertEquals("Inserted GIF link", controller.uiState.value.gifStatusMessage)

        controller.onSetGifStatus(null)
        assertNull(controller.uiState.value.gifStatusMessage)
    }

    @Test
    fun `text shortcut suggests expansion, expands on space, and reverts on immediate backspace`() {
        controller.updatePreferences(
            KeyboardPreferences(
                autoCapEnabled = false,
                textShortcuts = mapOf("gm" to "Good morning!", "omw" to "On my way!"),
            ),
        )
        "gm".forEach { controller.onCharTyped(it.toString()) }
        val firstSuggestion = controller.uiState.value.suggestions.firstOrNull()
        assertTrue(firstSuggestion != null && firstSuggestion.isShortcut)
        assertEquals("Good morning!", firstSuggestion?.text)

        controller.onSpacePressed()
        assertEquals("Good morning! ", connection.buffer.toString())

        controller.onBackspacePressed(isRepeat = false)
        assertEquals("gm", connection.buffer.toString())
        assertEquals("gm", connection.composing)
    }

    @Test
    fun `delete word clears composing word or previous committed word`() {
        "hello ".forEach { controller.onCharTyped(it.toString()) }
        "luna".forEach { controller.onCharTyped(it.toString()) }
        assertEquals("hello luna", connection.buffer.toString())

        controller.onDeleteWord()
        assertEquals("hello ", connection.buffer.toString())

        controller.onDeleteWord()
        assertEquals("", connection.buffer.toString())
    }

    @Test
    fun `text edit action flushes composing word and delegates to connection`() {
        "luna".forEach { controller.onCharTyped(it.toString()) }
        controller.onTextEditAction(TextEditAction.SELECT_ALL)
        assertEquals("", connection.composing)
        assertEquals("luna", connection.buffer.toString())
        assertEquals(listOf(TextEditAction.SELECT_ALL), connection.performedTextActions)
    }

    @Test
    fun `incognito mode pauses clipboard capture and word learning`() {
        controller.updatePreferences(KeyboardPreferences(autoCapEnabled = false, incognitoMode = true))
        controller.onClipboardCopied("secret token")
        assertTrue(controller.uiState.value.clipboardHistory.isEmpty())
        assertNull(controller.uiState.value.quickPasteClip)

        "xyzcustom".forEach { controller.onCharTyped(it.toString()) }
        controller.onSpacePressed()
        assertFalse(dictionary.isKnownWord("xyzcustom"))
    }

    @Test
    fun `pinned clipboard clips stay at top and survive clear`() {
        controller.updatePreferences(
            KeyboardPreferences(
                autoCapEnabled = false,
                pinnedClipboardClips = setOf("Pinned Note"),
            ),
        )
        controller.onClipboardCopied("Pinned Note")
        controller.onClipboardCopied("Temp Clip")
        assertEquals(listOf("Pinned Note", "Temp Clip"), controller.uiState.value.clipboardHistory)

        controller.onClipboardCleared()
        assertEquals(listOf("Pinned Note"), controller.uiState.value.clipboardHistory)
    }

    @Test
    fun `undo and redo restore committed words and track session wpm`() {
        currentTime = 1000L
        "hello".forEach { controller.onCharTyped(it.toString()) }
        currentTime = 2500L
        controller.onSpacePressed()
        assertEquals("hello ", connection.buffer.toString())
        assertTrue(controller.uiState.value.canUndo)
        assertTrue(controller.uiState.value.sessionWpm > 0)

        controller.onUndoPressed()
        assertEquals("", connection.buffer.toString())
        assertTrue(controller.uiState.value.canRedo)

        controller.onRedoPressed()
        assertEquals("hello ", connection.buffer.toString())
    }

    @Test
    fun `case cycle and insert signature edit actions modify text cleanly`() {
        controller.updatePreferences(
            KeyboardPreferences(
                autoCapEnabled = false,
                customSignature = "-- Sent via Luna",
            ),
        )
        "hello".forEach { controller.onCharTyped(it.toString()) }
        controller.onTextEditAction(TextEditAction.CASE_CYCLE)
        assertEquals("Hello", connection.buffer.toString())

        controller.onTextEditAction(TextEditAction.CASE_CYCLE)
        assertEquals("HELLO", connection.buffer.toString())

        controller.onTextEditAction(TextEditAction.INSERT_SIGNATURE)
        assertEquals("HELLO-- Sent via Luna", connection.buffer.toString())
    }

    @Test
    fun `inline math expression produces suggestion and replaces expression on tap`() {
        "12+8=".forEach { controller.onCharTyped(it.toString()) }
        val mathSuggestion = controller.uiState.value.suggestions.firstOrNull()
        assertTrue(mathSuggestion != null && mathSuggestion.isMathResult)
        assertEquals("= 20", mathSuggestion?.text)

        controller.onSuggestionSelected(mathSuggestion!!)
        assertEquals("12+8=20", connection.buffer.toString())
    }
}
