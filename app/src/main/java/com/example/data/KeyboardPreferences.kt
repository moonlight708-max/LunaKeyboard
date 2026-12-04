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
    EMERALD_MIST;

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

enum class CustomVideoFitMode(val label: String) {
    SMART_CROP("Smart Fill"),
    FIT_BLUR("Full Frame"),
}

enum class HapticProfile(val label: String) {
    CRISP_TAP("Crisp Tap"),
    SOFT_THUD("Soft Thud"),
    MECHANICAL_CLICK("Mech Click"),
    DOUBLE_TICK("Double Tick"),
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
    WOODBLOCK("Woodblock"),
    LOFI_CLICK("Lo-Fi Click"),
}

enum class KeyTapEffect(
    val label: String,
    val subtitle: String,
) {
    GLOW_PULSE("Glow Pulse", "Soft luminous bloom on tap"),
    RIPPLE_RING("Ripple Ring", "Expanding energy shockwave ring"),
    SPARK_BURST("Spark Burst", "Starlight sparks radiating outward"),
    NEON_BORDER("Neon Rim", "Electric edge highlight sweep"),
    SUBTLE_PRESS("Minimal", "Clean crisp key travel only"),
}

enum class KeyShapeStyle(val label: String, val cornerDp: Float) {
    ROUNDED("Rounded", 10f),
    PILL("Soft Pill", 20f),
    SHARP("Crisp Block", 5f),
    FLOATING_GLASS("Frosted Glass", 14f),
}

@Immutable
data class KeyboardPreferences(
    val themeMode: LunaThemeMode = LunaThemeMode.STARLIGHT_PRISM,
    val fontStyle: LunaFontStyle = LunaFontStyle.MODERN,
    val keyTapEffect: KeyTapEffect = KeyTapEffect.GLOW_PULSE,
    val keyShapeStyle: KeyShapeStyle = KeyShapeStyle.FLOATING_GLASS,
    val keyBorderGlowEnabled: Boolean = false,
    val animationTargetFps: Int = 90,
    val customBackgroundPath: String = "",
    val customBackgroundType: CustomBackgroundType = CustomBackgroundType.NONE,
    val customBackgroundDim: Float = 0.35f,
    val customKeyAlpha: Float = 0.48f,
    val customTextAlpha: Float = 1.0f,
    val customBackgroundScale: Float = 1.0f,
    val customBackgroundOffsetX: Float = 0f,
    val customBackgroundOffsetY: Float = 0f,
    val customVideoFitMode: CustomVideoFitMode = CustomVideoFitMode.SMART_CROP,
    val customVideoAudioEnabled: Boolean = true,
    val customVideoVolume: Float = 0.70f,
    val keySoundEnabled: Boolean = false,
    val keySoundVolume: Float = 0.55f,
    val keySoundProfile: KeySoundProfile = KeySoundProfile.SOFT_POP,
    val showNumberRow: Boolean = true,
    val showKeyHints: Boolean = true,
    val swipeUpForHintEnabled: Boolean = true,
    val quickEmojiBarEnabled: Boolean = false,
    val longPressDelayMs: Int = 340,
    val hapticEnabled: Boolean = true,
    val hapticStrengthMs: Int = 18,
    val hapticProfile: HapticProfile = HapticProfile.CRISP_TAP,
    val keyPopupEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = true,
    val autoCapEnabled: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val autoSpaceAfterPunctuation: Boolean = false,
    val swipeBackspaceDeletesWord: Boolean = true,
    val spacebarCursorSensitivity: Float = 1.0f,
    val incognitoMode: Boolean = false,
    val autoFullscreen: Boolean = true,
    val keyboardHeightScale: Float = 1.0f,
    val keyboardBottomPaddingDp: Int = 0,
    val oneHandedMode: OneHandedMode = OneHandedMode.OFF,
    val textShortcuts: Map<String, String> = emptyMap(),
    val customWords: Set<String> = emptySet(),
    val clipboardHistory: List<String> = emptyList(),
    val pinnedClipboardClips: Set<String> = emptySet(),
    val totalWordsTyped: Int = 0,
)
