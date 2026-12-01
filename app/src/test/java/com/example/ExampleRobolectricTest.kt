package com.example

import android.content.Context
import android.content.Intent
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
import com.example.dictionary.EnglishDictionary
import com.example.ui.companion.ImeActivationStatus
import com.example.ui.companion.LunaCompanionScreen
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
    fun `companion screen renders setup and preferences and toggles theme`() {
        var selectedTheme = LunaThemeMode.AUTO
        composeTestRule.setContent {
            LunaTheme(themeMode = selectedTheme) {
                LunaCompanionScreen(
                    preferences = KeyboardPreferences(themeMode = selectedTheme),
                    imeStatus = ImeActivationStatus(isEnabled = false, isSelectedAsDefault = false),
                    sandboxText = "",
                    onOpenImeSettings = {},
                    onShowImePicker = {},
                    onSandboxTextChange = {},
                    onClearSandbox = {},
                    onThemeModeChange = { selectedTheme = it },
                    onShowNumberRowChange = {},
                    onAutoCorrectChange = {},
                    onAutoCapChange = {},
                    onDoubleSpacePeriodChange = {},
                    onKeyPopupChange = {},
                    onHapticEnabledChange = {},
                    onHapticStrengthChange = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("enable_keyboard_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("select_keyboard_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_typing_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_dark").performClick()
        assertEquals(LunaThemeMode.DARK, selectedTheme)
    }
}
