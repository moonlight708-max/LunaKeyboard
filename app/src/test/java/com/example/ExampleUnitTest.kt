package com.example

import com.example.data.CustomBackgroundType
import com.example.data.CustomVideoFitMode
import com.example.data.HapticProfile
import com.example.data.KeyShapeStyle
import com.example.data.KeySoundProfile
import com.example.data.KeyTapEffect
import com.example.data.KeyboardPreferences
import com.example.data.LunaFontStyle
import com.example.data.LunaThemeMode
import com.example.data.OneHandedMode
import com.example.data.VideoOrientation
import com.example.data.WallpaperVaultCatalog
import com.example.dictionary.EnglishDictionary
import com.example.ime.ImeConnection
import com.example.ime.KeyboardController
import com.example.ime.gif.AnimeGifCatalog
import com.example.ime.gif.DetectedImageFormat
import com.example.ime.gif.GifMediaMimeSupport
import com.example.ime.model.EmojiCatalog
import com.example.ime.model.TextEditAction
import com.example.ui.theme.computeVideoTransformParams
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
    assertTrue(LunaThemeMode.OBSIDIAN_GOLD.isAnimated)
    assertTrue(LunaThemeMode.QUANTUM_PRISM.isAnimated)
    assertEquals(17, LunaThemeMode.entries.size)

    assertEquals(KeyTapEffect.GLOW_PULSE, prefs.keyTapEffect)
    assertEquals(7, KeyTapEffect.entries.size)
    assertTrue(KeyTapEffect.entries.contains(KeyTapEffect.SHOCKWAVE_HEX))
    assertTrue(KeyTapEffect.entries.contains(KeyTapEffect.AURORA_RIBBON))
    assertEquals(KeyShapeStyle.FLOATING_GLASS, prefs.keyShapeStyle)
    assertEquals(4, KeyShapeStyle.entries.size)
    assertEquals(KeySoundProfile.SOFT_POP, prefs.keySoundProfile)
    assertEquals(10, KeySoundProfile.entries.size)
    assertTrue(KeySoundProfile.entries.contains(KeySoundProfile.WOODBLOCK))
    assertTrue(KeySoundProfile.entries.contains(KeySoundProfile.LOFI_CLICK))
    assertEquals(4, HapticProfile.entries.size)
    assertEquals(HapticProfile.CRISP_TAP, prefs.hapticProfile)

    assertEquals(90, effectiveThemeTargetFps(LunaThemeMode.STARLIGHT_PRISM, 90))
    assertEquals(60, effectiveThemeTargetFps(LunaThemeMode.AURORA, 60))
    assertEquals(120, effectiveThemeTargetFps(LunaThemeMode.MIDNIGHT_GALAXY, 120))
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

  @Test
  fun wallpaper_vault_has_all_5_catbox_videos_and_smart_orientation_framing() {
    val urls = WallpaperVaultCatalog.builtInVideos.map { it.url }
    assertEquals(5, urls.size)
    assertEquals(
      listOf(
        "https://files.catbox.moe/gozahy.mp4",
        "https://files.catbox.moe/f9hxp8.mp4",
        "https://files.catbox.moe/saogax.mp4",
        "https://files.catbox.moe/16wlrl.mp4",
        "https://files.catbox.moe/uya28e.mp4",
      ),
      urls,
    )

    assertEquals(VideoOrientation.PORTRAIT, WallpaperVaultCatalog.classifyOrientation(1080, 1920))
    assertEquals(VideoOrientation.LANDSCAPE, WallpaperVaultCatalog.classifyOrientation(1920, 1080))
    assertEquals(VideoOrientation.SQUARE, WallpaperVaultCatalog.classifyOrientation(1000, 1000))

    val portraitFraming = WallpaperVaultCatalog.recommendedFraming(VideoOrientation.PORTRAIT)
    assertTrue(portraitFraming.offsetY < 0f)
    assertEquals(CustomVideoFitMode.SMART_CROP, portraitFraming.fitMode)

    val landscapeFraming = WallpaperVaultCatalog.recommendedFraming(VideoOrientation.LANDSCAPE)
    assertEquals(0f, landscapeFraming.offsetY, 0.0001f)
    assertEquals(0f, landscapeFraming.offsetX, 0.0001f)

    assertEquals(
      "https://files.catbox.moe/test.mp4",
      WallpaperVaultCatalog.validateCustomVideoUrl("  https://files.catbox.moe/test.mp4  "),
    )
    assertNull(WallpaperVaultCatalog.validateCustomVideoUrl("ftp://example.com/bad.mp4"))
  }

  @Test
  fun video_transform_computes_smart_crop_and_fit_blur_for_portrait_and_landscape() {
    // Keyboard viewport: 1080 x 540 (2:1 wide)
    val portraitSmartCrop = computeVideoTransformParams(
      viewWidth = 1080,
      viewHeight = 540,
      videoWidth = 1080,
      videoHeight = 1920,
      zoomScale = 1.0f,
      offsetX = 0f,
      offsetY = -0.25f,
      fitMode = CustomVideoFitMode.SMART_CROP,
    )
    assertEquals(1.0f, portraitSmartCrop.scaleX, 0.01f)
    assertTrue(portraitSmartCrop.scaleY > 3.0f)
    assertTrue(portraitSmartCrop.translateY > 0f)

    val portraitFitBlur = computeVideoTransformParams(
      viewWidth = 1080,
      viewHeight = 540,
      videoWidth = 1080,
      videoHeight = 1920,
      fitMode = CustomVideoFitMode.FIT_BLUR,
    )
    assertTrue(portraitFitBlur.scaleX < 0.4f)
    assertEquals(1.0f, portraitFitBlur.scaleY, 0.01f)

    val landscapeZoomPan = computeVideoTransformParams(
      viewWidth = 1080,
      viewHeight = 540,
      videoWidth = 1920,
      videoHeight = 1080,
      zoomScale = 1.5f,
      offsetX = 0.5f,
      offsetY = 0f,
      fitMode = CustomVideoFitMode.SMART_CROP,
    )
    assertEquals(1.5f, landscapeZoomPan.scaleX, 0.01f)
    assertTrue(landscapeZoomPan.translateX < 0f)
  }

  @Test
  fun keyboard_controller_supports_wrap_pairs_and_duplicate_line() {
    val buffer = StringBuilder("Luna")
    val conn = object : ImeConnection {
      override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean {
        buffer.append(text)
        return true
      }
      override fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean = true
      override fun finishComposingText(): Boolean = true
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

    val controller = KeyboardController(
      dictionary = EnglishDictionary(),
      imeConnection = conn,
    )
    controller.onTextEditAction(TextEditAction.WRAP_QUOTES)
    assertEquals("\"Luna\"", buffer.toString())

    controller.onTextEditAction(TextEditAction.DUPLICATE_LINE)
    assertEquals("\"Luna\"\n\"Luna\"", buffer.toString())
  }
}
