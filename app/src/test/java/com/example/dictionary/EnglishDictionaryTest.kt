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
}
