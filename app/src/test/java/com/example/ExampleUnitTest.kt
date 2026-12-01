package com.example

import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
import com.example.ime.gif.AnimeGifCatalog
import com.example.ime.model.EmojiCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun animated_themes_and_auto_fullscreen_defaults() {
    val prefs = KeyboardPreferences()
    assertTrue(prefs.autoFullscreen)
    assertFalse(LunaThemeMode.AUTO.isAnimated)
    assertFalse(LunaThemeMode.DARK.isAnimated)
    assertFalse(LunaThemeMode.LIGHT.isAnimated)
    assertTrue(LunaThemeMode.GODDESS_LUNA.isAnimated)
    assertTrue(LunaThemeMode.AURORA.isAnimated)
    assertTrue(LunaThemeMode.NEBULA.isAnimated)
    assertTrue(LunaThemeMode.OCEAN.isAnimated)
    assertTrue(LunaThemeMode.SAKURA.isAnimated)
  }

  @Test
  fun goddess_luna_is_pinned_first_and_exclusive() {
    val prefs = KeyboardPreferences()
    assertEquals(LunaThemeMode.GODDESS_LUNA, LunaThemeMode.entries.first())
    assertTrue(LunaThemeMode.GODDESS_LUNA.isPinned)
    assertTrue(LunaThemeMode.GODDESS_LUNA.isExclusive)
    assertFalse(LunaThemeMode.AURORA.isExclusive)
    assertFalse(LunaThemeMode.AURORA.isPinned)
    assertEquals(0f, prefs.goddessOffsetX, 0.0001f)
    assertEquals(-0.10f, prefs.goddessOffsetY, 0.0001f)
    assertEquals(1.08f, prefs.goddessScale, 0.0001f)
    assertEquals(0.58f, prefs.goddessKeyOpacity, 0.0001f)
    assertTrue(EmojiCatalog.goddessExclusiveEmojis.any { it.contains("🌙") || it.contains("☾") })
  }

  @Test
  fun anime_gif_catalog_has_trending_love_and_mood_categories() {
    val ids = AnimeGifCatalog.categories.map { it.id }
    assertTrue(ids.containsAll(listOf("trending", "love", "happy", "cute", "mood")))
    val loveCategory = AnimeGifCatalog.categories.first { it.id == "love" }
    assertTrue(loveCategory.tags.contains("hug"))
    assertTrue(loveCategory.tags.contains("kiss"))
  }
}
