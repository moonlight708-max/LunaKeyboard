package com.example.dictionary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EnglishDictionaryTest {

    private lateinit var dictionary: EnglishDictionary

    @Before
    fun setup() {
        dictionary = EnglishDictionary()
        dictionary.loadLines(
            sequenceOf(
                "the", "I", "he", "hello", "world", "happy", "help", "keyboard",
                "tomorrow", "definitely", "because", "don't", "I'm",
            )
        )
    }

    @Test
    fun `blank input returns no starter suggestions`() {
        val emptyResult = dictionary.suggest("")
        assertTrue(emptyResult.suggestions.isEmpty())
        assertNull(emptyResult.autoCorrectWord)

        val spaceResult = dictionary.suggest("   ")
        assertTrue(spaceResult.suggestions.isEmpty())
        assertNull(spaceResult.autoCorrectWord)
    }

    @Test
    fun `prefix suggestions rank frequent words first`() {
        val result = dictionary.suggest("he")
        assertEquals("he", result.suggestions[0].text)
        assertEquals("hello", result.suggestions[1].text)
        assertEquals("help", result.suggestions[2].text)
    }

    @Test
    fun `autocorrects common english typos and contractions`() {
        val helo = dictionary.suggest("helo")
        assertEquals("hello", helo.autoCorrectWord)

        val im = dictionary.suggest("im")
        assertEquals("I'm", im.autoCorrectWord)

        val dont = dictionary.suggest("dont")
        assertEquals("don't", dont.autoCorrectWord)
    }

    @Test
    fun `preserves initial capitalization on autocorrect`() {
        val result = dictionary.suggest("Helo")
        assertEquals("Hello", result.autoCorrectWord)
    }

    @Test
    fun `lowercase standalone i suggests uppercase I`() {
        val result = dictionary.suggest("i")
        assertNotNull(result.autoCorrectWord)
        assertEquals("I", result.autoCorrectWord)
    }

    @Test
    fun `evaluates inline math expressions cleanly`() {
        assertEquals("20", EnglishDictionary.evaluateMathExpression("12+8="))
        assertEquals("100", EnglishDictionary.evaluateMathExpression("25*4"))
        assertEquals("30", EnglishDictionary.evaluateMathExpression("(10+5)*2"))
        assertEquals("2.5", EnglishDictionary.evaluateMathExpression("5/2"))
        assertNull(EnglishDictionary.evaluateMathExpression("10/0"))
        assertNull(EnglishDictionary.evaluateMathExpression("hello"))
    }

    @Test
    fun `learns and clears custom runtime words`() {
        dictionary.learnWord("Lunaverse")
        assertTrue(dictionary.getLearnedWords().contains("Lunaverse"))
        dictionary.clearLearnedWords()
        assertTrue(dictionary.getLearnedWords().isEmpty())
    }
}
