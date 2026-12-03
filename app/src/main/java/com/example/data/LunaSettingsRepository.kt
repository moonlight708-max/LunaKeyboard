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
import org.json.JSONObject
import java.util.Locale

private val Context.lunaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "luna_keyboard_preferences"
)

class LunaSettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val ANIMATION_TARGET_FPS = intPreferencesKey("animation_target_fps")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val CUSTOM_BG_TYPE = stringPreferencesKey("custom_bg_type")
        val CUSTOM_BG_DIM = floatPreferencesKey("custom_bg_dim")
        val CUSTOM_KEY_ALPHA = floatPreferencesKey("custom_key_alpha")
        val CUSTOM_TEXT_ALPHA = floatPreferencesKey("custom_text_alpha")
        val CUSTOM_VIDEO_AUDIO_ENABLED = booleanPreferencesKey("custom_video_audio_enabled")
        val CUSTOM_VIDEO_VOLUME = floatPreferencesKey("custom_video_volume")
        val KEY_SOUND_ENABLED = booleanPreferencesKey("key_sound_enabled")
        val KEY_SOUND_VOLUME = floatPreferencesKey("key_sound_volume")
        val KEY_SOUND_PROFILE = stringPreferencesKey("key_sound_profile")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_STRENGTH_MS = intPreferencesKey("haptic_strength_ms")
        val KEY_POPUP_ENABLED = booleanPreferencesKey("key_popup_enabled")
        val AUTO_CORRECT_ENABLED = booleanPreferencesKey("auto_correct_enabled")
        val AUTO_CAP_ENABLED = booleanPreferencesKey("auto_cap_enabled")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val SWIPE_BACKSPACE_WORD = booleanPreferencesKey("swipe_backspace_word")
        val INCOGNITO_MODE = booleanPreferencesKey("incognito_mode")
        val AUTO_FULLSCREEN = booleanPreferencesKey("auto_fullscreen")
        val KEYBOARD_HEIGHT_SCALE = floatPreferencesKey("keyboard_height_scale")
        val ONE_HANDED_MODE = stringPreferencesKey("one_handed_mode")
        val TEXT_SHORTCUTS = stringPreferencesKey("text_shortcuts_json")
        val CUSTOM_WORDS = stringSetPreferencesKey("custom_words")
        val CLIPBOARD_HISTORY = stringPreferencesKey("clipboard_history_json")
        val PINNED_CLIPBOARD_CLIPS = stringSetPreferencesKey("pinned_clipboard_clips")
    }

    val preferencesFlow: Flow<KeyboardPreferences> = context.lunaDataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: LunaThemeMode.CHRISTMAS.name
        val themeMode = runCatching { LunaThemeMode.valueOf(themeName) }
            .getOrDefault(LunaThemeMode.CHRISTMAS)
        val fontName = prefs[Keys.FONT_STYLE] ?: LunaFontStyle.MODERN.name
        val fontStyle = runCatching { LunaFontStyle.valueOf(fontName) }
            .getOrDefault(LunaFontStyle.MODERN)
        val oneHandedName = prefs[Keys.ONE_HANDED_MODE] ?: OneHandedMode.OFF.name
        val oneHandedMode = runCatching { OneHandedMode.valueOf(oneHandedName) }
            .getOrDefault(OneHandedMode.OFF)
        val bgTypeName = prefs[Keys.CUSTOM_BG_TYPE] ?: CustomBackgroundType.NONE.name
        val bgType = runCatching { CustomBackgroundType.valueOf(bgTypeName) }
            .getOrDefault(CustomBackgroundType.NONE)
        val soundProfileName = prefs[Keys.KEY_SOUND_PROFILE] ?: KeySoundProfile.SOFT_POP.name
        val soundProfile = runCatching { KeySoundProfile.valueOf(soundProfileName) }
            .getOrDefault(KeySoundProfile.SOFT_POP)
        val targetFps = if ((prefs[Keys.ANIMATION_TARGET_FPS] ?: 90) >= 90) 90 else 60
        KeyboardPreferences(
            themeMode = themeMode,
            fontStyle = fontStyle,
            animationTargetFps = targetFps,
            customBackgroundPath = prefs[Keys.CUSTOM_BG_PATH].orEmpty(),
            customBackgroundType = bgType,
            customBackgroundDim = (prefs[Keys.CUSTOM_BG_DIM] ?: 0.35f).coerceIn(0.0f, 0.85f),
            customKeyAlpha = (prefs[Keys.CUSTOM_KEY_ALPHA] ?: 0.48f).coerceIn(0.0f, 0.95f),
            customTextAlpha = (prefs[Keys.CUSTOM_TEXT_ALPHA] ?: 1.0f).coerceIn(0.30f, 1.0f),
            customVideoAudioEnabled = prefs[Keys.CUSTOM_VIDEO_AUDIO_ENABLED] ?: true,
            customVideoVolume = (prefs[Keys.CUSTOM_VIDEO_VOLUME] ?: 0.70f).coerceIn(0.0f, 1.0f),
            keySoundEnabled = prefs[Keys.KEY_SOUND_ENABLED] ?: false,
            keySoundVolume = (prefs[Keys.KEY_SOUND_VOLUME] ?: 0.55f).coerceIn(0.0f, 1.0f),
            keySoundProfile = soundProfile,
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            hapticStrengthMs = (prefs[Keys.HAPTIC_STRENGTH_MS] ?: 18).coerceIn(8, 40),
            keyPopupEnabled = prefs[Keys.KEY_POPUP_ENABLED] ?: true,
            autoCorrectEnabled = prefs[Keys.AUTO_CORRECT_ENABLED] ?: true,
            autoCapEnabled = prefs[Keys.AUTO_CAP_ENABLED] ?: true,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
            swipeBackspaceDeletesWord = prefs[Keys.SWIPE_BACKSPACE_WORD] ?: true,
            incognitoMode = prefs[Keys.INCOGNITO_MODE] ?: false,
            autoFullscreen = prefs[Keys.AUTO_FULLSCREEN] ?: true,
            keyboardHeightScale = (prefs[Keys.KEYBOARD_HEIGHT_SCALE] ?: 1.0f).coerceIn(0.80f, 1.25f),
            oneHandedMode = oneHandedMode,
            textShortcuts = decodeTextShortcuts(prefs[Keys.TEXT_SHORTCUTS]),
            customWords = prefs[Keys.CUSTOM_WORDS] ?: emptySet(),
            clipboardHistory = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY]),
            pinnedClipboardClips = prefs[Keys.PINNED_CLIPBOARD_CLIPS] ?: emptySet(),
        )
    }

    suspend fun setThemeMode(mode: LunaThemeMode) {
        context.lunaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setFontStyle(style: LunaFontStyle) {
        context.lunaDataStore.edit { it[Keys.FONT_STYLE] = style.name }
    }

    suspend fun setAnimationTargetFps(targetFps: Int) {
        val normalized = if (targetFps >= 90) 90 else 60
        context.lunaDataStore.edit { it[Keys.ANIMATION_TARGET_FPS] = normalized }
    }

    suspend fun setCustomBackground(filePath: String, type: CustomBackgroundType) {
        context.lunaDataStore.edit {
            it[Keys.CUSTOM_BG_PATH] = filePath
            it[Keys.CUSTOM_BG_TYPE] = type.name
        }
    }

    suspend fun clearCustomBackground() {
        context.lunaDataStore.edit {
            it[Keys.CUSTOM_BG_PATH] = ""
            it[Keys.CUSTOM_BG_TYPE] = CustomBackgroundType.NONE.name
        }
    }

    suspend fun setCustomBackgroundDim(dim: Float) {
        context.lunaDataStore.edit { it[Keys.CUSTOM_BG_DIM] = dim.coerceIn(0.0f, 0.85f) }
    }

    suspend fun setCustomKeyAlpha(alpha: Float) {
        context.lunaDataStore.edit { it[Keys.CUSTOM_KEY_ALPHA] = alpha.coerceIn(0.0f, 0.95f) }
    }

    suspend fun setCustomTextAlpha(alpha: Float) {
        context.lunaDataStore.edit { it[Keys.CUSTOM_TEXT_ALPHA] = alpha.coerceIn(0.30f, 1.0f) }
    }

    suspend fun setCustomVideoAudioEnabled(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.CUSTOM_VIDEO_AUDIO_ENABLED] = enabled }
    }

    suspend fun setCustomVideoVolume(volume: Float) {
        context.lunaDataStore.edit { it[Keys.CUSTOM_VIDEO_VOLUME] = volume.coerceIn(0.0f, 1.0f) }
    }

    suspend fun setKeySoundEnabled(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.KEY_SOUND_ENABLED] = enabled }
    }

    suspend fun setKeySoundVolume(volume: Float) {
        context.lunaDataStore.edit { it[Keys.KEY_SOUND_VOLUME] = volume.coerceIn(0.0f, 1.0f) }
    }

    suspend fun setKeySoundProfile(profile: KeySoundProfile) {
        context.lunaDataStore.edit { it[Keys.KEY_SOUND_PROFILE] = profile.name }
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

    suspend fun setSwipeBackspaceDeletesWord(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.SWIPE_BACKSPACE_WORD] = enabled }
    }

    suspend fun setIncognitoMode(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.INCOGNITO_MODE] = enabled }
    }

    suspend fun setAutoFullscreen(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.AUTO_FULLSCREEN] = enabled }
    }

    suspend fun setKeyboardHeightScale(scale: Float) {
        context.lunaDataStore.edit { it[Keys.KEYBOARD_HEIGHT_SCALE] = scale.coerceIn(0.80f, 1.25f) }
    }

    suspend fun setOneHandedMode(mode: OneHandedMode) {
        context.lunaDataStore.edit { it[Keys.ONE_HANDED_MODE] = mode.name }
    }

    suspend fun setTextShortcut(trigger: String, expansion: String) {
        val cleanKey = trigger.trim().lowercase(Locale.US)
        val cleanExpansion = expansion.trim()
        if (cleanKey.isEmpty() || cleanKey.length > 16 || cleanKey.any { it.isWhitespace() }) return
        if (cleanExpansion.isEmpty() || cleanExpansion.length > 160) return
        context.lunaDataStore.edit { prefs ->
            val current = decodeTextShortcuts(prefs[Keys.TEXT_SHORTCUTS]).toMutableMap()
            current[cleanKey] = cleanExpansion
            prefs[Keys.TEXT_SHORTCUTS] = encodeTextShortcuts(current)
        }
    }

    suspend fun removeTextShortcut(trigger: String) {
        val cleanKey = trigger.trim().lowercase(Locale.US)
        context.lunaDataStore.edit { prefs ->
            val current = decodeTextShortcuts(prefs[Keys.TEXT_SHORTCUTS]).toMutableMap()
            current.remove(cleanKey)
            prefs[Keys.TEXT_SHORTCUTS] = encodeTextShortcuts(current)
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
            val pinned = prefs[Keys.PINNED_CLIPBOARD_CLIPS] ?: emptySet()
            val current = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY])
            val pinnedItems = current.filter { it in pinned && it != text }
            val unpinnedItems = current.filter { it !in pinned && it != text }
            val updated = if (text in pinned) {
                listOf(text) + pinnedItems + unpinnedItems.take(20)
            } else {
                pinnedItems + (listOf(text) + unpinnedItems).take(20)
            }
            prefs[Keys.CLIPBOARD_HISTORY] = encodeClipboardHistory(updated)
        }
    }

    suspend fun toggleClipboardPin(text: String) {
        if (text.isBlank()) return
        context.lunaDataStore.edit { prefs ->
            val pinned = (prefs[Keys.PINNED_CLIPBOARD_CLIPS] ?: emptySet()).toMutableSet()
            if (text in pinned) {
                pinned.remove(text)
            } else {
                pinned.add(text)
            }
            prefs[Keys.PINNED_CLIPBOARD_CLIPS] = pinned
            val current = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY])
            val reordered = current.filter { it in pinned } + current.filter { it !in pinned }
            prefs[Keys.CLIPBOARD_HISTORY] = encodeClipboardHistory(reordered)
        }
    }

    suspend fun removeClipboardClip(text: String) {
        context.lunaDataStore.edit { prefs ->
            val current = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY])
            val updated = current.filter { it != text }
            prefs[Keys.CLIPBOARD_HISTORY] = encodeClipboardHistory(updated)
            val pinned = prefs[Keys.PINNED_CLIPBOARD_CLIPS] ?: emptySet()
            if (text in pinned) {
                prefs[Keys.PINNED_CLIPBOARD_CLIPS] = pinned - text
            }
        }
    }

    suspend fun clearClipboardHistory() {
        context.lunaDataStore.edit { prefs ->
            val pinned = prefs[Keys.PINNED_CLIPBOARD_CLIPS] ?: emptySet()
            val current = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY])
            val keptPinned = current.filter { it in pinned }
            prefs[Keys.CLIPBOARD_HISTORY] = encodeClipboardHistory(keptPinned)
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

    private fun decodeTextShortcuts(json: String?): Map<String, String> {
        if (json.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(json)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optString(k)
                    if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeTextShortcuts(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }
}
