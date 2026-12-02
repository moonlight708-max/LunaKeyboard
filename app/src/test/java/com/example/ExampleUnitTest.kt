package com.example

import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
import com.example.ime.gif.AnimeGifCatalog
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
    assertTrue(LunaThemeMode.AURORA.isAnimated)
    assertTrue(LunaThemeMode.NEBULA.isAnimated)
    assertTrue(LunaThemeMode.OCEAN.isAnimated)
    assertTrue(LunaThemeMode.SAKURA.isAnimated)
    assertEquals(7, LunaThemeMode.entries.size)
  }

  @Test
  fun keyboard_height_one_handed_and_shortcut_defaults() {
    val prefs = KeyboardPreferences()
    assertEquals(1.0f, prefs.keyboardHeightScale, 0.0001f)
    assertEquals(com.example.data.OneHandedMode.OFF, prefs.oneHandedMode)
    assertTrue(prefs.textShortcuts.isEmpty())
    assertFalse(com.example.ime.model.EmojiCatalog.categories.isEmpty())
  }

  @Test
  fun anime_gif_catalog_has_categories_and_offline_fallback_pack() {
    val ids = AnimeGifCatalog.categories.map { it.id }
    assertTrue(ids.containsAll(listOf("trending", "love", "happy", "cute", "mood")))
    val loveCategory = AnimeGifCatalog.categories.first { it.id == "love" }
    assertTrue(loveCategory.tags.contains("hug"))
    assertTrue(loveCategory.tags.contains("kiss"))
    assertEquals(10, AnimeGifCatalog.offlinePack.size)
    AnimeGifCatalog.categories.forEach { category ->
      val fallback = AnimeGifCatalog.offlineItemsFor(category, selectedTag = null)
      assertTrue("Offline fallback for ${category.id} should not be empty", fallback.isNotEmpty())
      assertTrue(fallback.all { it.isLocalAsset })
    }
  }
}
