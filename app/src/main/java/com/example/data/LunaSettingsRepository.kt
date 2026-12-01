package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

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
        val AUTO_FULLSCREEN = booleanPreferencesKey("auto_fullscreen")
        val CUSTOM_WORDS = stringSetPreferencesKey("custom_words")
        val CLIPBOARD_HISTORY = stringPreferencesKey("clipboard_history_json")
        val GODDESS_OFFSET_X = floatPreferencesKey("goddess_offset_x")
        val GODDESS_OFFSET_Y = floatPreferencesKey("goddess_offset_y")
        val GODDESS_SCALE = floatPreferencesKey("goddess_scale")
        val GODDESS_KEY_OPACITY = floatPreferencesKey("goddess_key_opacity")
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
            autoFullscreen = prefs[Keys.AUTO_FULLSCREEN] ?: true,
            customWords = prefs[Keys.CUSTOM_WORDS] ?: emptySet(),
            clipboardHistory = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY]),
            goddessOffsetX = (prefs[Keys.GODDESS_OFFSET_X] ?: 0f).coerceIn(-1f, 1f),
            goddessOffsetY = (prefs[Keys.GODDESS_OFFSET_Y] ?: -0.10f).coerceIn(-1f, 1f),
            goddessScale = (prefs[Keys.GODDESS_SCALE] ?: 1.08f).coerceIn(0.85f, 1.45f),
            goddessKeyOpacity = (prefs[Keys.GODDESS_KEY_OPACITY] ?: 0.58f).coerceIn(0.12f, 1.0f),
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

    suspend fun setAutoFullscreen(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.AUTO_FULLSCREEN] = enabled }
    }

    suspend fun setGoddessStyle(
        offsetX: Float,
        offsetY: Float,
        scale: Float,
        keyOpacity: Float,
    ) {
        context.lunaDataStore.edit { prefs ->
            prefs[Keys.GODDESS_OFFSET_X] = offsetX.coerceIn(-1f, 1f)
            prefs[Keys.GODDESS_OFFSET_Y] = offsetY.coerceIn(-1f, 1f)
            prefs[Keys.GODDESS_SCALE] = scale.coerceIn(0.85f, 1.45f)
            prefs[Keys.GODDESS_KEY_OPACITY] = keyOpacity.coerceIn(0.12f, 1.0f)
        }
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

    suspend fun addClipboardClip(text: String) {
        if (text.isBlank()) return
        context.lunaDataStore.edit { prefs ->
            val current = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY])
            val updated = (listOf(text) + current.filter { it != text }).take(20)
            prefs[Keys.CLIPBOARD_HISTORY] = encodeClipboardHistory(updated)
        }
    }

    suspend fun removeClipboardClip(text: String) {
        context.lunaDataStore.edit { prefs ->
            val current = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY])
            val updated = current.filter { it != text }
            prefs[Keys.CLIPBOARD_HISTORY] = encodeClipboardHistory(updated)
        }
    }

    suspend fun clearClipboardHistory() {
        context.lunaDataStore.edit { prefs ->
            prefs[Keys.CLIPBOARD_HISTORY] = "[]"
        }
    }

    private fun decodeClipboardHistory(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i)
                    if (item.isNotEmpty()) add(item)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeClipboardHistory(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }
}
