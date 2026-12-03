package com.example.data

import androidx.compose.runtime.Immutable

enum class LunaThemeMode {
    AUTO,
    DARK,
    LIGHT,
    AURORA,
    NEBULA,
    OCEAN,
    SAKURA,
    CYBER_NEON,
    GOLDEN_ECLIPSE,
    CRIMSON_VELVET,
    EMERALD_MIST,
    CHRISTMAS;

    val isAnimated: Boolean
        get() = this != AUTO && this != DARK && this != LIGHT
}

enum class LunaFontStyle(val label: String, val previewSample: String) {
    MODERN("Modern", "Aa"),
    GEOMETRIC("Outfit", "Aa"),
    ROUNDED("Rounded", "Aa"),
    MONO("Mono", "0x"),
    SERIF("Serif", "Aa"),
}

enum class OneHandedMode {
    OFF,
    LEFT,
    RIGHT,
}

enum class CustomBackgroundType {
    NONE,
    IMAGE,
    VIDEO,
}

enum class KeySoundProfile(val label: String) {
    SOFT_POP("Soft Pop"),
    MECHANICAL("Mechanical"),
    CRYSTAL("Crystal"),
    WATERDROP("Waterdrop"),
}

@Immutable
data class KeyboardPreferences(
    val themeMode: LunaThemeMode = LunaThemeMode.CHRISTMAS,
    val fontStyle: LunaFontStyle = LunaFontStyle.MODERN,
    val animationTargetFps: Int = 90,
    val customBackgroundPath: String = "",
    val customBackgroundType: CustomBackgroundType = CustomBackgroundType.NONE,
    val customBackgroundDim: Float = 0.35f,
    val customKeyAlpha: Float = 0.48f,
    val customTextAlpha: Float = 1.0f,
    val customVideoAudioEnabled: Boolean = true,
    val customVideoVolume: Float = 0.70f,
    val keySoundEnabled: Boolean = false,
    val keySoundVolume: Float = 0.55f,
    val keySoundProfile: KeySoundProfile = KeySoundProfile.SOFT_POP,
    val showNumberRow: Boolean = true,
    val hapticEnabled: Boolean = true,
    val hapticStrengthMs: Int = 18,
    val keyPopupEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = true,
    val autoCapEnabled: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val swipeBackspaceDeletesWord: Boolean = true,
    val incognitoMode: Boolean = false,
    val autoFullscreen: Boolean = true,
    val keyboardHeightScale: Float = 1.0f,
    val oneHandedMode: OneHandedMode = OneHandedMode.OFF,
    val textShortcuts: Map<String, String> = emptyMap(),
    val customWords: Set<String> = emptySet(),
    val clipboardHistory: List<String> = emptyList(),
    val pinnedClipboardClips: Set<String> = emptySet(),
)
