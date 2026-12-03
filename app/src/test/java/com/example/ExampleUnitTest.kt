package com.example

import com.example.data.CustomBackgroundType
import com.example.data.GiftCodeManager
import com.example.data.GiftRedemptionOutcome
import com.example.data.KeyShapeStyle
import com.example.data.KeySoundProfile
import com.example.data.KeyTapEffect
import com.example.data.KeyboardPreferences
import com.example.data.LunaFontStyle
import com.example.data.LunaSettingsRepository
import com.example.data.LunaThemeMode
import com.example.data.OneHandedMode
import com.example.dictionary.EnglishDictionary
import com.example.ime.ImeConnection
import com.example.ime.KeyboardController
import com.example.ime.gif.AnimeGifCatalog
import com.example.ime.gif.DetectedImageFormat
import com.example.ime.gif.GifMediaMimeSupport
import com.example.ime.model.EmojiCatalog
import com.example.ime.model.TextEditAction
import com.example.ui.theme.effectiveThemeTargetFps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun v2_themes_effects_shapes_and_sounds_defaults() {
    val prefs = KeyboardPreferences()
    assertTrue(prefs.autoFullscreen)
    assertEquals(90, prefs.animationTargetFps)
    assertEquals(LunaFontStyle.MODERN, prefs.fontStyle)
    assertEquals(5, LunaFontStyle.entries.size)
    assertFalse(LunaThemeMode.AUTO.isAnimated)
    assertFalse(LunaThemeMode.DARK.isAnimated)
    assertFalse(LunaThemeMode.LIGHT.isAnimated)
    assertEquals(LunaThemeMode.STARLIGHT_PRISM, prefs.themeMode)
    assertTrue(LunaThemeMode.STARLIGHT_PRISM.isAnimated)
    assertTrue(LunaThemeMode.FROST_GLACIER.isAnimated)
    assertTrue(LunaThemeMode.SUNSET_VAPOR.isAnimated)
    assertTrue(LunaThemeMode.MIDNIGHT_GALAXY.isAnimated)
    assertTrue(LunaThemeMode.AURORA.isAnimated)
    assertTrue(LunaThemeMode.NEBULA.isAnimated)
    assertTrue(LunaThemeMode.OCEAN.isAnimated)
    assertTrue(LunaThemeMode.SAKURA.isAnimated)
    assertTrue(LunaThemeMode.CYBER_NEON.isAnimated)
    assertTrue(LunaThemeMode.GOLDEN_ECLIPSE.isAnimated)
    assertTrue(LunaThemeMode.CRIMSON_VELVET.isAnimated)
    assertTrue(LunaThemeMode.EMERALD_MIST.isAnimated)
    assertTrue(LunaThemeMode.CHRISTMAS_EVE.isAnimated)
    assertTrue(LunaThemeMode.CHRISTMAS_EVE.isGiftExclusive)
    assertEquals(16, LunaThemeMode.entries.size)

    assertEquals(KeyTapEffect.GLOW_PULSE, prefs.keyTapEffect)
    assertEquals(6, KeyTapEffect.entries.size)
    assertTrue(KeyTapEffect.SNOW_SPARKLE.isGiftExclusive)
    assertEquals(KeyShapeStyle.FLOATING_GLASS, prefs.keyShapeStyle)
    assertEquals(4, KeyShapeStyle.entries.size)
    assertEquals(KeySoundProfile.SOFT_POP, prefs.keySoundProfile)
    assertEquals(8, KeySoundProfile.entries.size)

    assertEquals(120, effectiveThemeTargetFps(LunaThemeMode.CHRISTMAS_EVE, 60))
    assertEquals(120, effectiveThemeTargetFps(LunaThemeMode.CHRISTMAS_EVE, 90))
    assertEquals(90, effectiveThemeTargetFps(LunaThemeMode.STARLIGHT_PRISM, 90))
    assertEquals(60, effectiveThemeTargetFps(LunaThemeMode.AURORA, 60))
  }

  @Test
  fun gift_code_manager_validates_launch_and_event_codes() {
    val first = GiftCodeManager.evaluateRedemption(" luna200 ", emptySet())
    assertTrue(first is GiftRedemptionOutcome.Success)
    assertEquals("v2.0 Pioneer", (first as GiftRedemptionOutcome.Success).reward.badgeLabel)

    val duplicate = GiftCodeManager.evaluateRedemption("LUNA200", setOf("LUNA200"))
    assertTrue(duplicate is GiftRedemptionOutcome.AlreadyRedeemed)

    val xmas = GiftCodeManager.evaluateRedemption("MerryChristmas2026", emptySet())
    assertTrue(xmas is GiftRedemptionOutcome.Success)
    val xmasReward = (xmas as GiftRedemptionOutcome.Success).reward
    assertEquals(LunaThemeMode.CHRISTMAS_EVE, xmasReward.themeMode)
    assertEquals(KeyTapEffect.SNOW_SPARKLE, xmasReward.tapEffect)
    assertEquals("Holiday 2026", xmasReward.badgeLabel)

    val xmasDuplicate = GiftCodeManager.evaluateRedemption("merrychristmas2026", setOf("MERRYCHRISTMAS2026"))
    assertTrue(xmasDuplicate is GiftRedemptionOutcome.AlreadyRedeemed)

    val unlockedThemes = GiftCodeManager.unlockedThemesForCodes(setOf("MERRYCHRISTMAS2026"))
    val unlockedEffects = GiftCodeManager.unlockedEffectsForCodes(setOf("MERRYCHRISTMAS2026"))
    assertTrue(LunaThemeMode.CHRISTMAS_EVE in unlockedThemes)
    assertTrue(KeyTapEffect.SNOW_SPARKLE in unlockedEffects)

    val moonlight = GiftCodeManager.evaluateRedemption("MOONLIGHT", emptySet())
    assertTrue(moonlight is GiftRedemptionOutcome.Success)

    val creatorEvent = GiftCodeManager.evaluateRedemption("LUNA-FEST2026", emptySet())
    assertTrue(creatorEvent is GiftRedemptionOutcome.Success)

    val invalid = GiftCodeManager.evaluateRedemption("BADCODE", emptySet())
    assertTrue(invalid is GiftRedemptionOutcome.Invalid)
  }

  @Test
  fun emoji_search_returns_matching_emojis() {
    val results = EmojiCatalog.searchEmojis("moon")
    assertTrue(results.contains("🌙"))
    assertFalse(EmojiCatalog.searchEmojis("smile").isEmpty())
  }

  @Test
  fun keyboard_controller_supports_auto_space_and_case_transform() {
    val buffer = StringBuilder()
    val conn = object : ImeConnection {
      var composing = ""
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
        val count = beforeLength.coerceAtMost(buffer.length)
        if (count > 0) buffer.delete(buffer.length - count, buffer.length)
        return true
      }

      override fun getTextBeforeCursor(n: Int, flags: Int): CharSequence =
        buffer.substring((buffer.length - n).coerceAtLeast(0))

      override fun getSelectedText(flags: Int): CharSequence? = null
      override fun getCursorCapsMode(reqModes: Int): Int = 0
      override fun performEditorAction(editorAction: Int): Boolean = true
      override fun sendEnterKeyEvent() { buffer.append('\n') }
      override fun sendCursorMove(steps: Int) = Unit
    }

    val dict = EnglishDictionary().apply { loadLines(sequenceOf("hello", "luna")) }
    val controller = KeyboardController(dictionary = dict, imeConnection = conn)
    controller.updatePreferences(
      KeyboardPreferences(
        autoCorrectEnabled = false,
        autoSpaceAfterPunctuation = true,
      )
    )
    "hello".forEach { controller.onCharTyped(it.toString()) }
    controller.onCharTyped(",")
    assertEquals("hello, ", buffer.toString())

    controller.onTextEditAction(TextEditAction.CASE_UPPER)
    assertEquals("HELLO, ", buffer.toString())

    "luna".forEach { controller.onCharTyped(it.toString()) }
    controller.onTextEditAction(TextEditAction.CASE_LOWER)
    assertEquals("HELLO, luna", buffer.toString())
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

  @Test
  fun gif_media_mime_support_detects_formats_and_matches_editor_mimes() {
    assertEquals(
      DetectedImageFormat.GIF,
      GifMediaMimeSupport.detectImageFormat("GIF89a......".toByteArray()),
    )
    assertEquals(
      DetectedImageFormat.GIF,
      GifMediaMimeSupport.detectImageFormat("GIF87a......".toByteArray()),
    )
    assertEquals(
      DetectedImageFormat.WEBP,
      GifMediaMimeSupport.detectImageFormat("RIFF1234WEBP".toByteArray()),
    )
    assertNull(
      GifMediaMimeSupport.detectImageFormat("<html><body>blocked</body></html>".toByteArray()),
    )

    assertEquals(
      "image/gif",
      GifMediaMimeSupport.resolveCommitMimeType(arrayOf("image/png", "image/gif"), "image/gif"),
    )
    assertEquals(
      "image/gif",
      GifMediaMimeSupport.resolveCommitMimeType(arrayOf("image/*"), "image/gif"),
    )
    assertEquals(
      "image/gif",
      GifMediaMimeSupport.resolveCommitMimeType(arrayOf(" IMAGE/GIF ; charset=utf-8 "), "image/gif"),
    )
    assertEquals(
      "image/gif",
      GifMediaMimeSupport.resolveCommitMimeType(emptyArray(), "image/gif"),
    )
    assertNull(
      GifMediaMimeSupport.resolveCommitMimeType(arrayOf("text/plain"), "image/gif"),
    )
  }
}
