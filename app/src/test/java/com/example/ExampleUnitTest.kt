package com.example

import com.example.data.CustomBackgroundType
import com.example.data.KeyboardPreferences
import com.example.data.LunaFontStyle
import com.example.data.LunaThemeMode
import com.example.data.OneHandedMode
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
  fun animated_themes_90fps_and_auto_fullscreen_defaults() {
    val prefs = KeyboardPreferences()
    assertTrue(prefs.autoFullscreen)
    assertEquals(90, prefs.animationTargetFps)
    assertEquals(LunaFontStyle.MODERN, prefs.fontStyle)
    assertEquals(5, LunaFontStyle.entries.size)
    assertFalse(LunaThemeMode.AUTO.isAnimated)
    assertFalse(LunaThemeMode.DARK.isAnimated)
    assertFalse(LunaThemeMode.LIGHT.isAnimated)
    assertTrue(LunaThemeMode.AURORA.isAnimated)
    assertTrue(LunaThemeMode.NEBULA.isAnimated)
    assertTrue(LunaThemeMode.OCEAN.isAnimated)
    assertTrue(LunaThemeMode.SAKURA.isAnimated)
    assertTrue(LunaThemeMode.CYBER_NEON.isAnimated)
    assertTrue(LunaThemeMode.GOLDEN_ECLIPSE.isAnimated)
    assertTrue(LunaThemeMode.CRIMSON_VELVET.isAnimated)
    assertEquals(LunaThemeMode.CHRISTMAS, prefs.themeMode)
    assertTrue(LunaThemeMode.CHRISTMAS.isAnimated)
    assertTrue(LunaThemeMode.EMERALD_MIST.isAnimated)
    assertEquals(12, LunaThemeMode.entries.size)
  }

  @Test
  fun custom_media_background_height_one_handed_and_shortcut_defaults() {
    val prefs = KeyboardPreferences()
    assertEquals(CustomBackgroundType.NONE, prefs.customBackgroundType)
    assertEquals("", prefs.customBackgroundPath)
    assertEquals(0.35f, prefs.customBackgroundDim, 0.0001f)
    assertEquals(0.48f, prefs.customKeyAlpha, 0.0001f)
    assertEquals(1.0f, prefs.customTextAlpha, 0.0001f)
    assertEquals(1.0f, prefs.keyboardHeightScale, 0.0001f)
    assertEquals(OneHandedMode.OFF, prefs.oneHandedMode)
    assertTrue(prefs.textShortcuts.isEmpty())
    assertFalse(EmojiCatalog.categories.isEmpty())
  }

  @Test
  fun anime_gif_catalog_has_all_online_categories_and_tags() {
    val ids = AnimeGifCatalog.categories.map { it.id }
    assertTrue(ids.containsAll(listOf("trending", "love", "happy", "cute", "mood")))
    val loveCategory = AnimeGifCatalog.categories.first { it.id == "love" }
    assertTrue(loveCategory.tags.contains("hug"))
    assertTrue(loveCategory.tags.contains("kiss"))
    AnimeGifCatalog.categories.forEach { category ->
      assertTrue(category.tags.isNotEmpty())
    }
  }
}
