package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
import com.example.dictionary.EnglishDictionary
import com.example.dictionary.SuggestionResult
import com.example.ui.companion.CompanionTab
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
    fun `companion screen switches tabs and toggles theme`() {
        var selectedTheme by mutableStateOf(LunaThemeMode.AUTO)
        var currentTab by mutableStateOf(CompanionTab.HOME)
        val dict = EnglishDictionary().apply { loadLines(sequenceOf("luna", "keyboard", "hello")) }

        composeTestRule.setContent {
            CompositionLocalProvider(LocalBackdropAnimationsEnabled provides false) {
                LunaTheme(themeMode = selectedTheme) {
                    LunaCompanionScreen(
                        selectedTab = currentTab,
                        preferences = KeyboardPreferences(themeMode = selectedTheme),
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
        composeTestRule.onNodeWithTag("enable_keyboard_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_studio").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("strip_gif_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_christmas").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(LunaThemeMode.CHRISTMAS, selectedTheme)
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
}
