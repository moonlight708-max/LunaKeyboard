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
import kotlinx.coroutines.flow.first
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
        val KEY_TAP_EFFECT = stringPreferencesKey("key_tap_effect")
        val KEY_SHAPE_STYLE = stringPreferencesKey("key_shape_style")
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
        val SHOW_KEY_HINTS = booleanPreferencesKey("show_key_hints")
        val QUICK_EMOJI_BAR_ENABLED = booleanPreferencesKey("quick_emoji_bar_enabled")
        val LONG_PRESS_DELAY_MS = intPreferencesKey("long_press_delay_ms")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_STRENGTH_MS = intPreferencesKey("haptic_strength_ms")
        val KEY_POPUP_ENABLED = booleanPreferencesKey("key_popup_enabled")
        val AUTO_CORRECT_ENABLED = booleanPreferencesKey("auto_correct_enabled")
        val AUTO_CAP_ENABLED = booleanPreferencesKey("auto_cap_enabled")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val AUTO_SPACE_AFTER_PUNCT = booleanPreferencesKey("auto_space_after_punct")
        val SWIPE_BACKSPACE_WORD = booleanPreferencesKey("swipe_backspace_word")
        val INCOGNITO_MODE = booleanPreferencesKey("incognito_mode")
        val AUTO_FULLSCREEN = booleanPreferencesKey("auto_fullscreen")
        val KEYBOARD_HEIGHT_SCALE = floatPreferencesKey("keyboard_height_scale")
        val ONE_HANDED_MODE = stringPreferencesKey("one_handed_mode")
        val TEXT_SHORTCUTS = stringPreferencesKey("text_shortcuts_json")
        val CUSTOM_WORDS = stringSetPreferencesKey("custom_words")
        val CLIPBOARD_HISTORY = stringPreferencesKey("clipboard_history_json")
        val PINNED_CLIPBOARD_CLIPS = stringSetPreferencesKey("pinned_clipboard_clips")
        val REDEEMED_GIFT_CODES = stringSetPreferencesKey("redeemed_gift_codes")
        val UNLOCKED_GIFT_THEMES = stringSetPreferencesKey("unlocked_gift_themes")
        val UNLOCKED_GIFT_EFFECTS = stringSetPreferencesKey("unlocked_gift_effects")
        val ACTIVE_GIFT_BADGE = stringPreferencesKey("active_gift_badge")
        val TOTAL_WORDS_TYPED = intPreferencesKey("total_words_typed")
    }

    val preferencesFlow: Flow<KeyboardPreferences> = context.lunaDataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: LunaThemeMode.STARLIGHT_PRISM.name
        val themeMode = runCatching { LunaThemeMode.valueOf(themeName) }
            .getOrDefault(LunaThemeMode.STARLIGHT_PRISM)
        val fontName = prefs[Keys.FONT_STYLE] ?: LunaFontStyle.MODERN.name
        val fontStyle = runCatching { LunaFontStyle.valueOf(fontName) }
            .getOrDefault(LunaFontStyle.MODERN)
        val tapEffectName = prefs[Keys.KEY_TAP_EFFECT] ?: KeyTapEffect.GLOW_PULSE.name
        val tapEffect = runCatching { KeyTapEffect.valueOf(tapEffectName) }
            .getOrDefault(KeyTapEffect.GLOW_PULSE)
        val shapeName = prefs[Keys.KEY_SHAPE_STYLE] ?: KeyShapeStyle.FLOATING_GLASS.name
        val keyShapeStyle = runCatching { KeyShapeStyle.valueOf(shapeName) }
            .getOrDefault(KeyShapeStyle.FLOATING_GLASS)
        val oneHandedName = prefs[Keys.ONE_HANDED_MODE] ?: OneHandedMode.OFF.name
        val oneHandedMode = runCatching { OneHandedMode.valueOf(oneHandedName) }
            .getOrDefault(OneHandedMode.OFF)
        val bgTypeName = prefs[Keys.CUSTOM_BG_TYPE] ?: CustomBackgroundType.NONE.name
        val bgType = runCatching { CustomBackgroundType.valueOf(bgTypeName) }
            .getOrDefault(CustomBackgroundType.NONE)
        val soundProfileName = prefs[Keys.KEY_SOUND_PROFILE] ?: KeySoundProfile.SOFT_POP.name
        val soundProfile = runCatching { KeySoundProfile.valueOf(soundProfileName) }
            .getOrDefault(KeySoundProfile.SOFT_POP)
        val redeemedCodes = prefs[Keys.REDEEMED_GIFT_CODES] ?: emptySet()
        val storedUnlockedThemes = (prefs[Keys.UNLOCKED_GIFT_THEMES] ?: emptySet())
            .mapNotNull { runCatching { LunaThemeMode.valueOf(it) }.getOrNull() }
            .toSet()
        val unlockedThemes = storedUnlockedThemes + GiftCodeManager.unlockedThemesForCodes(redeemedCodes)
        val storedUnlockedEffects = (prefs[Keys.UNLOCKED_GIFT_EFFECTS] ?: emptySet())
            .mapNotNull { runCatching { KeyTapEffect.valueOf(it) }.getOrNull() }
            .toSet()
        val unlockedEffects = storedUnlockedEffects + GiftCodeManager.unlockedEffectsForCodes(redeemedCodes)
        val safeThemeMode = if (themeMode.isGiftExclusive && themeMode !in unlockedThemes) {
            LunaThemeMode.STARLIGHT_PRISM
        } else {
            themeMode
        }
        val safeTapEffect = if (tapEffect.isGiftExclusive && tapEffect !in unlockedEffects) {
            KeyTapEffect.GLOW_PULSE
        } else {
            tapEffect
        }
        val targetFps = if ((prefs[Keys.ANIMATION_TARGET_FPS] ?: 90) >= 90) 90 else 60
        KeyboardPreferences(
            themeMode = safeThemeMode,
            fontStyle = fontStyle,
            keyTapEffect = safeTapEffect,
            keyShapeStyle = keyShapeStyle,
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
            showKeyHints = prefs[Keys.SHOW_KEY_HINTS] ?: true,
            quickEmojiBarEnabled = prefs[Keys.QUICK_EMOJI_BAR_ENABLED] ?: false,
            longPressDelayMs = (prefs[Keys.LONG_PRESS_DELAY_MS] ?: 340).coerceIn(200, 560),
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            hapticStrengthMs = (prefs[Keys.HAPTIC_STRENGTH_MS] ?: 18).coerceIn(8, 40),
            keyPopupEnabled = prefs[Keys.KEY_POPUP_ENABLED] ?: true,
            autoCorrectEnabled = prefs[Keys.AUTO_CORRECT_ENABLED] ?: true,
            autoCapEnabled = prefs[Keys.AUTO_CAP_ENABLED] ?: true,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
            autoSpaceAfterPunctuation = prefs[Keys.AUTO_SPACE_AFTER_PUNCT] ?: false,
            swipeBackspaceDeletesWord = prefs[Keys.SWIPE_BACKSPACE_WORD] ?: true,
            incognitoMode = prefs[Keys.INCOGNITO_MODE] ?: false,
            autoFullscreen = prefs[Keys.AUTO_FULLSCREEN] ?: true,
            keyboardHeightScale = (prefs[Keys.KEYBOARD_HEIGHT_SCALE] ?: 1.0f).coerceIn(0.80f, 1.25f),
            oneHandedMode = oneHandedMode,
            textShortcuts = decodeTextShortcuts(prefs[Keys.TEXT_SHORTCUTS]),
            customWords = prefs[Keys.CUSTOM_WORDS] ?: emptySet(),
            clipboardHistory = decodeClipboardHistory(prefs[Keys.CLIPBOARD_HISTORY]),
            pinnedClipboardClips = prefs[Keys.PINNED_CLIPBOARD_CLIPS] ?: emptySet(),
            redeemedGiftCodes = redeemedCodes,
            unlockedGiftThemes = unlockedThemes,
            unlockedGiftEffects = unlockedEffects,
            activeGiftBadge = prefs[Keys.ACTIVE_GIFT_BADGE].orEmpty(),
            totalWordsTyped = (prefs[Keys.TOTAL_WORDS_TYPED] ?: 0).coerceAtLeast(0),
        )
    }

    suspend fun setThemeMode(mode: LunaThemeMode) {
        context.lunaDataStore.edit { prefs ->
            if (mode.isGiftExclusive) {
                val redeemed = prefs[Keys.REDEEMED_GIFT_CODES] ?: emptySet()
                val unlocked = (prefs[Keys.UNLOCKED_GIFT_THEMES] ?: emptySet())
                    .mapNotNull { runCatching { LunaThemeMode.valueOf(it) }.getOrNull() }
                    .toSet() + GiftCodeManager.unlockedThemesForCodes(redeemed)
                if (mode !in unlocked) return@edit
            }
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setFontStyle(style: LunaFontStyle) {
        context.lunaDataStore.edit { it[Keys.FONT_STYLE] = style.name }
    }

    suspend fun setKeyTapEffect(effect: KeyTapEffect) {
        context.lunaDataStore.edit { prefs ->
            if (effect.isGiftExclusive) {
                val redeemed = prefs[Keys.REDEEMED_GIFT_CODES] ?: emptySet()
                val unlocked = (prefs[Keys.UNLOCKED_GIFT_EFFECTS] ?: emptySet())
                    .mapNotNull { runCatching { KeyTapEffect.valueOf(it) }.getOrNull() }
                    .toSet() + GiftCodeManager.unlockedEffectsForCodes(redeemed)
                if (effect !in unlocked) return@edit
            }
            prefs[Keys.KEY_TAP_EFFECT] = effect.name
        }
    }

    suspend fun setKeyShapeStyle(shape: KeyShapeStyle) {
        context.lunaDataStore.edit { it[Keys.KEY_SHAPE_STYLE] = shape.name }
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

    suspend fun setShowKeyHints(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.SHOW_KEY_HINTS] = enabled }
    }

    suspend fun setQuickEmojiBarEnabled(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.QUICK_EMOJI_BAR_ENABLED] = enabled }
    }

    suspend fun setLongPressDelayMs(delayMs: Int) {
        context.lunaDataStore.edit { it[Keys.LONG_PRESS_DELAY_MS] = delayMs.coerceIn(200, 560) }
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

    suspend fun setAutoSpaceAfterPunctuation(enabled: Boolean) {
        context.lunaDataStore.edit { it[Keys.AUTO_SPACE_AFTER_PUNCT] = enabled }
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

    suspend fun incrementWordsTyped(delta: Int = 1) {
        if (delta <= 0) return
        context.lunaDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_WORDS_TYPED] ?: 0
            prefs[Keys.TOTAL_WORDS_TYPED] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun redeemGiftCode(rawCode: String): GiftRedemptionOutcome {
        var outcome: GiftRedemptionOutcome = GiftRedemptionOutcome.Invalid("Invalid code")
        context.lunaDataStore.edit { prefs ->
            val redeemed = prefs[Keys.REDEEMED_GIFT_CODES] ?: emptySet()
            outcome = GiftCodeManager.evaluateRedemption(rawCode, redeemed)
            if (outcome is GiftRedemptionOutcome.Success) {
                val reward = (outcome as GiftRedemptionOutcome.Success).reward
                prefs[Keys.REDEEMED_GIFT_CODES] = redeemed + reward.code
                prefs[Keys.ACTIVE_GIFT_BADGE] = reward.badgeLabel
                reward.themeMode?.let { mode ->
                    if (mode.isGiftExclusive) {
                        val existingThemes = prefs[Keys.UNLOCKED_GIFT_THEMES] ?: emptySet()
                        prefs[Keys.UNLOCKED_GIFT_THEMES] = existingThemes + mode.name
                    }
                    prefs[Keys.THEME_MODE] = mode.name
                    prefs[Keys.CUSTOM_BG_PATH] = ""
                    prefs[Keys.CUSTOM_BG_TYPE] = CustomBackgroundType.NONE.name
                }
                reward.tapEffect?.let { effect ->
                    if (effect.isGiftExclusive) {
                        val existingEffects = prefs[Keys.UNLOCKED_GIFT_EFFECTS] ?: emptySet()
                        prefs[Keys.UNLOCKED_GIFT_EFFECTS] = existingEffects + effect.name
                    }
                    prefs[Keys.KEY_TAP_EFFECT] = effect.name
                }
                reward.keyShapeStyle?.let { shape ->
                    prefs[Keys.KEY_SHAPE_STYLE] = shape.name
                }
                reward.soundProfile?.let { profile ->
                    prefs[Keys.KEY_SOUND_PROFILE] = profile.name
                }
                if (reward.enableKeySound) {
                    prefs[Keys.KEY_SOUND_ENABLED] = true
                }
            }
        }
        return outcome
    }

    suspend fun setActiveGiftBadge(badge: String) {
        context.lunaDataStore.edit { it[Keys.ACTIVE_GIFT_BADGE] = badge.trim() }
    }

    suspend fun exportBackupJson(): String {
        val current = preferencesFlow.first()
        return encodeBackupJson(current)
    }

    suspend fun importBackupJson(rawJson: String): Result<Unit> = runCatching {
        val obj = JSONObject(rawJson.trim())
        context.lunaDataStore.edit { prefs ->
            obj.optString("themeMode").takeIf { it.isNotBlank() }?.let { raw ->
                runCatching { LunaThemeMode.valueOf(raw) }.getOrNull()?.let {
                    prefs[Keys.THEME_MODE] = it.name
                }
            }
            obj.optString("fontStyle").takeIf { it.isNotBlank() }?.let { raw ->
                runCatching { LunaFontStyle.valueOf(raw) }.getOrNull()?.let {
                    prefs[Keys.FONT_STYLE] = it.name
                }
            }
            obj.optString("keyTapEffect").takeIf { it.isNotBlank() }?.let { raw ->
                runCatching { KeyTapEffect.valueOf(raw) }.getOrNull()?.let {
                    prefs[Keys.KEY_TAP_EFFECT] = it.name
                }
            }
            obj.optString("keyShapeStyle").takeIf { it.isNotBlank() }?.let { raw ->
                runCatching { KeyShapeStyle.valueOf(raw) }.getOrNull()?.let {
                    prefs[Keys.KEY_SHAPE_STYLE] = it.name
                }
            }
            obj.optString("keySoundProfile").takeIf { it.isNotBlank() }?.let { raw ->
                runCatching { KeySoundProfile.valueOf(raw) }.getOrNull()?.let {
                    prefs[Keys.KEY_SOUND_PROFILE] = it.name
                }
            }
            if (obj.has("keySoundEnabled")) prefs[Keys.KEY_SOUND_ENABLED] = obj.optBoolean("keySoundEnabled")
            if (obj.has("showNumberRow")) prefs[Keys.SHOW_NUMBER_ROW] = obj.optBoolean("showNumberRow")
            if (obj.has("showKeyHints")) prefs[Keys.SHOW_KEY_HINTS] = obj.optBoolean("showKeyHints")
            if (obj.has("quickEmojiBarEnabled")) {
                prefs[Keys.QUICK_EMOJI_BAR_ENABLED] = obj.optBoolean("quickEmojiBarEnabled")
            }
            if (obj.has("autoCorrectEnabled")) prefs[Keys.AUTO_CORRECT_ENABLED] = obj.optBoolean("autoCorrectEnabled")
            if (obj.has("autoSpaceAfterPunctuation")) {
                prefs[Keys.AUTO_SPACE_AFTER_PUNCT] = obj.optBoolean("autoSpaceAfterPunctuation")
            }
            if (obj.has("keyboardHeightScale")) {
                prefs[Keys.KEYBOARD_HEIGHT_SCALE] = obj.optDouble("keyboardHeightScale", 1.0)
                    .toFloat().coerceIn(0.80f, 1.25f)
            }
            obj.optJSONObject("textShortcuts")?.let { shortcutsObj ->
                val map = mutableMapOf<String, String>()
                val keys = shortcutsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next().trim().lowercase(Locale.US)
                    val v = shortcutsObj.optString(k).trim()
                    if (k.isNotEmpty() && v.isNotEmpty()) map[k] = v
                }
                prefs[Keys.TEXT_SHORTCUTS] = encodeTextShortcuts(map)
            }
            obj.optJSONArray("customWords")?.let { wordsArr ->
                val words = buildSet {
                    for (i in 0 until wordsArr.length()) {
                        val w = wordsArr.optString(i).trim()
                        if (w.length in 2..32) add(w)
                    }
                }
                prefs[Keys.CUSTOM_WORDS] = words
            }
        }
    }

    suspend fun resetToDefaults() {
        val defaults = KeyboardPreferences()
        context.lunaDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = defaults.themeMode.name
            prefs[Keys.FONT_STYLE] = defaults.fontStyle.name
            prefs[Keys.KEY_TAP_EFFECT] = defaults.keyTapEffect.name
            prefs[Keys.KEY_SHAPE_STYLE] = defaults.keyShapeStyle.name
            prefs[Keys.ANIMATION_TARGET_FPS] = defaults.animationTargetFps
            prefs[Keys.CUSTOM_BG_PATH] = ""
            prefs[Keys.CUSTOM_BG_TYPE] = CustomBackgroundType.NONE.name
            prefs[Keys.KEY_SOUND_ENABLED] = defaults.keySoundEnabled
            prefs[Keys.KEY_SOUND_PROFILE] = defaults.keySoundProfile.name
            prefs[Keys.SHOW_NUMBER_ROW] = defaults.showNumberRow
            prefs[Keys.SHOW_KEY_HINTS] = defaults.showKeyHints
            prefs[Keys.QUICK_EMOJI_BAR_ENABLED] = defaults.quickEmojiBarEnabled
            prefs[Keys.LONG_PRESS_DELAY_MS] = defaults.longPressDelayMs
            prefs[Keys.KEYBOARD_HEIGHT_SCALE] = defaults.keyboardHeightScale
            prefs[Keys.ONE_HANDED_MODE] = defaults.oneHandedMode.name
        }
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

    companion object {
        fun encodeBackupJson(prefs: KeyboardPreferences): String {
            val obj = JSONObject().apply {
                put("version", 2)
                put("themeMode", prefs.themeMode.name)
                put("fontStyle", prefs.fontStyle.name)
                put("keyTapEffect", prefs.keyTapEffect.name)
                put("keyShapeStyle", prefs.keyShapeStyle.name)
                put("keySoundProfile", prefs.keySoundProfile.name)
                put("keySoundEnabled", prefs.keySoundEnabled)
                put("showNumberRow", prefs.showNumberRow)
                put("showKeyHints", prefs.showKeyHints)
                put("quickEmojiBarEnabled", prefs.quickEmojiBarEnabled)
                put("autoCorrectEnabled", prefs.autoCorrectEnabled)
                put("autoSpaceAfterPunctuation", prefs.autoSpaceAfterPunctuation)
                put("keyboardHeightScale", prefs.keyboardHeightScale.toDouble())
                val shortcuts = JSONObject()
                prefs.textShortcuts.forEach { (k, v) -> shortcuts.put(k, v) }
                put("textShortcuts", shortcuts)
                val words = JSONArray()
                prefs.customWords.sorted().forEach { words.put(it) }
                put("customWords", words)
            }
            return obj.toString()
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
