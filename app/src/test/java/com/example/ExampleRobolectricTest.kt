package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.CustomVideoFitMode
import com.example.data.HapticProfile
import com.example.data.KeyTapEffect
import com.example.data.KeyboardPreferences
import com.example.data.LunaSettingsRepository
import com.example.data.LunaThemeMode
import com.example.dictionary.EnglishDictionary
import com.example.dictionary.SuggestionResult
import com.example.ui.companion.CompanionTab
import com.example.ui.companion.ImeActivationStatus
import com.example.ui.companion.LunaCompanionScreen
import com.example.ui.companion.LunaWelcomeOverlay
import com.example.ui.theme.LocalBackdropAnimationsEnabled
import com.example.ui.theme.LunaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name and english dictionary resource load properly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Luna Keyboard", appName)

        val dict = EnglishDictionary()
        dict.loadFromResources(context)
        assertTrue(dict.isLoaded)
        assertTrue(dict.isKnownWord("hello"))
        assertTrue(dict.isKnownWord("keyboard"))
    }

    @Test
    fun `ime service is declared in package manager`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resolveInfos = context.packageManager.queryIntentServices(
            Intent("android.view.InputMethod").setPackage(context.packageName),
            0,
        )
        assertTrue(resolveInfos.isNotEmpty())
        assertEquals("com.example.ime.LunaInputMethodService", resolveInfos.first().serviceInfo.name)
    }

    @Test
    fun `companion screen switches tabs and toggles studio themes and effects`() {
        var selectedTheme by mutableStateOf(LunaThemeMode.AUTO)
        var selectedTapEffect by mutableStateOf(KeyTapEffect.GLOW_PULSE)
        var currentTab by mutableStateOf(CompanionTab.HOME)
        val dict = EnglishDictionary().apply { loadLines(sequenceOf("luna", "keyboard", "hello")) }

        composeTestRule.setContent {
            CompositionLocalProvider(LocalBackdropAnimationsEnabled provides false) {
                LunaTheme(themeMode = selectedTheme) {
                    LunaCompanionScreen(
                        selectedTab = currentTab,
                        preferences = KeyboardPreferences(
                            themeMode = selectedTheme,
                            keyTapEffect = selectedTapEffect,
                        ),
                        imeStatus = ImeActivationStatus(isEnabled = false, isSelectedAsDefault = false),
                        sandboxText = "",
                        dictionary = dict,
                        dictionaryLoaded = true,
                        onSelectTab = { currentTab = it },
                        onOpenImeSettings = {},
                        onShowImePicker = {},
                        onSandboxTextChange = {},
                        onClearSandbox = {},
                        onInspectWord = { SuggestionResult(emptyList()) },
                        onTestHaptic = {},
                        onThemeModeChange = { selectedTheme = it },
                        onKeyTapEffectChange = { selectedTapEffect = it },
                        onShowNumberRowChange = {},
                        onAutoCorrectChange = {},
                        onAutoCapChange = {},
                        onDoubleSpacePeriodChange = {},
                        onKeyPopupChange = {},
                        onHapticEnabledChange = {},
                        onHapticStrengthChange = {},
                        onAddCustomWord = {},
                        onRemoveCustomWord = {},
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("gift_code_input").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("theme_christmas_eve").fetchSemanticsNodes().size)

        composeTestRule.onNodeWithTag("home_replay_welcome_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hero_wallpaper_shortcut").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_quick_controls_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_quick_wallpaper").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("enable_keyboard_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_studio").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("strip_gif_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tap_effects_lazy_row").performScrollTo()
        composeTestRule.onNodeWithTag("tap_effects_lazy_row").performScrollToNode(hasTestTag("effect_spark_burst"))
        composeTestRule.onNodeWithTag("effect_spark_burst").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(KeyTapEffect.SPARK_BURST, selectedTapEffect)

        composeTestRule.onNodeWithTag("fps_120").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_key_border_glow").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("theme_midnight_galaxy").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LunaThemeMode.MIDNIGHT_GALAXY, selectedTheme)
        composeTestRule.onNodeWithTag("theme_aurora").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LunaThemeMode.AURORA, selectedTheme)
        composeTestRule.onNodeWithTag("theme_dark").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LunaThemeMode.DARK, selectedTheme)

        composeTestRule.onNodeWithTag("nav_wallpaper").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("toggle_add_video_url_button").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("custom_video_url_input").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("wallpaper_framing_preview").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_tab_look").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("slider_wallpaper_key_alpha").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_tab_screen").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("slider_wallpaper_kb_height").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("wallpaper_vault_list").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_filter_portrait").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_card_vault_gozahy").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_video_stage_vault_gozahy").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_preview_keyboard_vault_gozahy").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("vault_card_vault_uya28e").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("wallpaper_open_studio_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(CompanionTab.STUDIO, currentTab)
    }

    @Test
    fun `backup json encodes v3 preferences cleanly`() {
        val prefs = KeyboardPreferences(
            themeMode = LunaThemeMode.MIDNIGHT_GALAXY,
            keyTapEffect = KeyTapEffect.SPARK_BURST,
            animationTargetFps = 120,
            keyBorderGlowEnabled = false,
            customBackgroundScale = 1.4f,
            customBackgroundOffsetY = -0.25f,
            customVideoFitMode = CustomVideoFitMode.FIT_BLUR,
            hapticProfile = HapticProfile.MECHANICAL_CLICK,
            swipeUpForHintEnabled = false,
            spacebarCursorSensitivity = 1.5f,
            keyboardBottomPaddingDp = 16,
            textShortcuts = mapOf("gm" to "Good morning!"),
            customWords = setOf("LunaKey"),
        )
        val backup = LunaSettingsRepository.encodeBackupJson(prefs)
        assertTrue(backup.contains("MIDNIGHT_GALAXY"))
        assertTrue(backup.contains("SPARK_BURST"))
        assertTrue(backup.contains("\"version\":3"))
        assertTrue(backup.contains("FIT_BLUR"))
        assertTrue(backup.contains("MECHANICAL_CLICK"))
        assertTrue(backup.contains("\"keyboardBottomPaddingDp\":16"))
        assertTrue(backup.contains("Good morning!"))
        assertTrue(backup.contains("LunaKey"))
    }

    @Test
    fun `welcome overlay displays and invokes onFinished when tapped`() {
        var finished by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalBackdropAnimationsEnabled provides false) {
                LunaTheme(themeMode = LunaThemeMode.STARLIGHT_PRISM) {
                    LunaWelcomeOverlay(
                        autoDismiss = false,
                        onFinished = { finished = true },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("luna_welcome_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithTag("welcome_continue_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(finished)
    }
}
