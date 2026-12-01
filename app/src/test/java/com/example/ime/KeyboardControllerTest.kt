package com.example.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.example.data.KeyboardPreferences
import com.example.dictionary.EnglishDictionary
import com.example.ime.model.ImeActionType
import com.example.ime.model.KeyboardPage
import com.example.ime.model.ShiftState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeImeConnection : ImeConnection {
    val buffer = StringBuilder()
    var composing = ""
    var lastPerformedAction: Int? = null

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
}
