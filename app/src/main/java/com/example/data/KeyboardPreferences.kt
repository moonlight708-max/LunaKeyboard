package com.example.data

import androidx.compose.runtime.Immutable

enum class LunaThemeMode {
    AUTO,
    DARK,
    LIGHT,
    STARLIGHT_PRISM,
    FROST_GLACIER,
    SUNSET_VAPOR,
    MIDNIGHT_GALAXY,
    AURORA,
    NEBULA,
    OCEAN,
    SAKURA,
    CYBER_NEON,
    GOLDEN_ECLIPSE,
    CRIMSON_VELVET,
    EMERALD_MIST,
    CHRISTMAS_EVE;

    val isAnimated: Boolean
        get() = this != AUTO && this != DARK && this != LIGHT

    val isGiftExclusive: Boolean
        get() = this == CHRISTMAS_EVE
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
    TYPEWRITER("Typewriter"),
    BUBBLE_POP("Bubble"),
    KALIMBA("Kalimba"),
    RETRO_8BIT("8-Bit Synth"),
}

enum class KeyTapEffect(
    val label: String,
    val subtitle: String,
    val isGiftExclusive: Boolean = false,
) {
    GLOW_PULSE("Glow Pulse", "Soft luminous bloom on tap"),
    RIPPLE_RING("Ripple Ring", "Expanding energy shockwave ring"),
    SPARK_BURST("Spark Burst", "Starlight sparks radiating outward"),
    NEON_BORDER("Neon Rim", "Electric edge highlight sweep"),
    SUBTLE_PRESS("Minimal", "Clean crisp key travel only"),
    SNOW_SPARKLE("Snow Sparkle", "Crystal snowflakes & warm holiday starlight", isGiftExclusive = true),
}

enum class KeyShapeStyle(val label: String, val cornerDp: Float) {
    ROUNDED("Rounded", 8f),
    PILL("Soft Pill", 14f),
    SHARP("Crisp Block", 4f),
    FLOATING_GLASS("Frosted Glass", 11f),
}

@Immutable
data class KeyboardPreferences(
    val themeMode: LunaThemeMode = LunaThemeMode.STARLIGHT_PRISM,
    val fontStyle: LunaFontStyle = LunaFontStyle.MODERN,
    val keyTapEffect: KeyTapEffect = KeyTapEffect.GLOW_PULSE,
    val keyShapeStyle: KeyShapeStyle = KeyShapeStyle.FLOATING_GLASS,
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
    val showKeyHints: Boolean = true,
    val quickEmojiBarEnabled: Boolean = false,
    val longPressDelayMs: Int = 340,
    val hapticEnabled: Boolean = true,
    val hapticStrengthMs: Int = 18,
    val keyPopupEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = true,
    val autoCapEnabled: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val autoSpaceAfterPunctuation: Boolean = false,
    val swipeBackspaceDeletesWord: Boolean = true,
    val incognitoMode: Boolean = false,
    val autoFullscreen: Boolean = true,
    val keyboardHeightScale: Float = 1.0f,
    val oneHandedMode: OneHandedMode = OneHandedMode.OFF,
    val textShortcuts: Map<String, String> = emptyMap(),
    val customWords: Set<String> = emptySet(),
    val clipboardHistory: List<String> = emptyList(),
    val pinnedClipboardClips: Set<String> = emptySet(),
    val redeemedGiftCodes: Set<String> = emptySet(),
    val unlockedGiftThemes: Set<LunaThemeMode> = emptySet(),
    val unlockedGiftEffects: Set<KeyTapEffect> = emptySet(),
    val activeGiftBadge: String = "",
    val totalWordsTyped: Int = 0,
)
