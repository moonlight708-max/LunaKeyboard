package com.example

import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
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
  }
}
