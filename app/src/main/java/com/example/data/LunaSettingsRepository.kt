package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lunaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "luna_keyboard_preferences"
)

class LunaSettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_STRENGTH_MS = intPreferencesKey("haptic_strength_ms")
        val KEY_POPUP_ENABLED = booleanPreferencesKey("key_popup_enabled")
        val AUTO_CORRECT_ENABLED = booleanPreferencesKey("auto_correct_enabled")
        val AUTO_CAP_ENABLED = booleanPreferencesKey("auto_cap_enabled")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val CUSTOM_WORDS = stringSetPreferencesKey("custom_words")
    }

    val preferencesFlow: Flow<KeyboardPreferences> = context.lunaDataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: LunaThemeMode.AUTO.name
        val themeMode = runCatching { LunaThemeMode.valueOf(themeName) }
            .getOrDefault(LunaThemeMode.AUTO)
        KeyboardPreferences(
            themeMode = themeMode,
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            hapticStrengthMs = (prefs[Keys.HAPTIC_STRENGTH_MS] ?: 18).coerceIn(8, 40),
            keyPopupEnabled = prefs[Keys.KEY_POPUP_ENABLED] ?: true,
            autoCorrectEnabled = prefs[Keys.AUTO_CORRECT_ENABLED] ?: true,
            autoCapEnabled = prefs[Keys.AUTO_CAP_ENABLED] ?: true,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
            customWords = prefs[Keys.CUSTOM_WORDS] ?: emptySet(),
        )
    }

    suspend fun setThemeMode(mode: LunaThemeMode) {
        context.lunaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setShowNumberRow(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.SHOW_NUMBER_ROW] = enabled }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setHapticStrengthMs(strengthMs: Int) {
        context.lunaDataStore.edit { it[Keys.HAPTIC_STRENGTH_MS] = strengthMs.coerceIn(8, 40) }
    }

    suspend fun setKeyPopupEnabled(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.KEY_POPUP_ENABLED] = enabled }
    }

    suspend fun setAutoCorrectEnabled(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.AUTO_CORRECT_ENABLED] = enabled }
    }

    suspend fun setAutoCapEnabled(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.AUTO_CAP_ENABLED] = enabled }
    }

    suspend fun setDoubleSpacePeriod(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.DOUBLE_SPACE_PERIOD] = enabled }
    }

    suspend fun addCustomWord(word: String) {
        val clean = word.trim()
        if (clean.length !in 2..32 || !clean.all { it.isLetter() || it == '\'' }) return
        context.lunaDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_WORDS] ?: emptySet()
            prefs[Keys.CUSTOM_WORDS] = current + clean
        }
    }

    suspend fun removeCustomWord(word: String) {
        context.lunaDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_WORDS] ?: emptySet()
            prefs[Keys.CUSTOM_WORDS] = current - word
        }
    }
}
