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
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.GiftCodeManager
import com.example.data.GiftRedemptionOutcome
import com.example.data.KeyTapEffect
import com.example.data.KeyboardPreferences
import com.example.data.LunaSettingsRepository
import com.example.data.LunaThemeMode
import com.example.dictionary.EnglishDictionary
import com.example.dictionary.SuggestionResult
import com.example.ui.companion.CompanionTab
import com.example.ui.companion.GiftFeedbackUi
import com.example.ui.companion.ImeActivationStatus
import com.example.ui.companion.LunaCompanionScreen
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
    fun `companion screen redeems gift code switches tabs and toggles v2 themes`() {
        var selectedTheme by mutableStateOf(LunaThemeMode.AUTO)
        var selectedTapEffect by mutableStateOf(KeyTapEffect.GLOW_PULSE)
        var currentTab by mutableStateOf(CompanionTab.HOME)
        var redeemed by mutableStateOf(emptySet<String>())
        var unlockedThemes by mutableStateOf(emptySet<LunaThemeMode>())
        var unlockedEffects by mutableStateOf(emptySet<KeyTapEffect>())
        var badge by mutableStateOf("")
        var giftFeedback by mutableStateOf<GiftFeedbackUi?>(null)
        val dict = EnglishDictionary().apply { loadLines(sequenceOf("luna", "keyboard", "hello")) }

        composeTestRule.setContent {
            CompositionLocalProvider(LocalBackdropAnimationsEnabled provides false) {
                LunaTheme(themeMode = selectedTheme) {
                    LunaCompanionScreen(
                        selectedTab = currentTab,
                        preferences = KeyboardPreferences(
                            themeMode = selectedTheme,
                            keyTapEffect = selectedTapEffect,
                            redeemedGiftCodes = redeemed,
                            unlockedGiftThemes = unlockedThemes,
                            unlockedGiftEffects = unlockedEffects,
                            activeGiftBadge = badge,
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
                        giftFeedback = giftFeedback,
                        onRedeemGiftCode = { code ->
                            when (val outcome = GiftCodeManager.evaluateRedemption(code, redeemed)) {
                                is GiftRedemptionOutcome.Success -> {
                                    redeemed = redeemed + outcome.reward.code
                                    badge = outcome.reward.badgeLabel
                                    outcome.reward.themeMode?.let { mode ->
                                        if (mode.isGiftExclusive) unlockedThemes = unlockedThemes + mode
                                        selectedTheme = mode
                                    }
                                    outcome.reward.tapEffect?.let { effect ->
                                        if (effect.isGiftExclusive) unlockedEffects = unlockedEffects + effect
                                        selectedTapEffect = effect
                                    }
                                    giftFeedback = GiftFeedbackUi(outcome.reward.title, true)
                                }
                                is GiftRedemptionOutcome.AlreadyRedeemed -> {
                                    giftFeedback = GiftFeedbackUi("Already redeemed", false)
                                }
                                is GiftRedemptionOutcome.Invalid -> {
                                    giftFeedback = GiftFeedbackUi(outcome.message, false)
                                }
                            }
                        },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        // Pre-displayed code hints must never appear on screen
        assertEquals(0, composeTestRule.onAllNodesWithTag("gift_hint_luna200").fetchSemanticsNodes().size)

        composeTestRule.onNodeWithTag("enable_keyboard_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("gift_code_input").performScrollTo().performTextInput("MerryChristmas2026")
        composeTestRule.onNodeWithTag("redeem_gift_code_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue("MERRYCHRISTMAS2026" in redeemed)
        assertEquals(LunaThemeMode.CHRISTMAS_EVE, selectedTheme)
        assertEquals(KeyTapEffect.SNOW_SPARKLE, selectedTapEffect)
        assertTrue(LunaThemeMode.CHRISTMAS_EVE in unlockedThemes)

        composeTestRule.onNodeWithTag("nav_studio").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("strip_gif_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_christmas_eve").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tap_effects_lazy_row").performScrollTo()
        composeTestRule.onNodeWithTag("tap_effects_lazy_row").performScrollToNode(hasTestTag("effect_snow_sparkle"))
        composeTestRule.onNodeWithTag("effect_snow_sparkle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_midnight_galaxy").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LunaThemeMode.MIDNIGHT_GALAXY, selectedTheme)
        composeTestRule.onNodeWithTag("theme_christmas_eve").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LunaThemeMode.CHRISTMAS_EVE, selectedTheme)
        composeTestRule.onNodeWithTag("theme_aurora").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LunaThemeMode.AURORA, selectedTheme)
        composeTestRule.onNodeWithTag("theme_dark").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LunaThemeMode.DARK, selectedTheme)

        composeTestRule.onNodeWithTag("nav_wallpaper").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("wallpaper_empty_state").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("wallpaper_open_studio_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(CompanionTab.STUDIO, currentTab)
    }

    @Test
    fun `backup json encodes v2 preferences cleanly`() {
        val prefs = KeyboardPreferences(
            themeMode = LunaThemeMode.MIDNIGHT_GALAXY,
            keyTapEffect = KeyTapEffect.SPARK_BURST,
            textShortcuts = mapOf("gm" to "Good morning!"),
            customWords = setOf("LunaKey"),
        )
        val backup = LunaSettingsRepository.encodeBackupJson(prefs)
        assertTrue(backup.contains("MIDNIGHT_GALAXY"))
        assertTrue(backup.contains("SPARK_BURST"))
        assertTrue(backup.contains("Good morning!"))
        assertTrue(backup.contains("LunaKey"))
    }
}
