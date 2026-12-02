package com.example.data

import androidx.compose.runtime.Immutable

enum class LunaThemeMode {
    AUTO,
    DARK,
    LIGHT,
    AURORA,
    NEBULA,
    OCEAN,
    SAKURA;

    val isAnimated: Boolean
        get() = this == AURORA || this == NEBULA || this == OCEAN || this == SAKURA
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

@Immutable
data class KeyboardPreferences(
    val themeMode: LunaThemeMode = LunaThemeMode.AUTO,
    val animationTargetFps: Int = 90,
    val customBackgroundPath: String = "",
    val customBackgroundType: CustomBackgroundType = CustomBackgroundType.NONE,
    val customBackgroundDim: Float = 0.42f,
    val customKeyAlpha: Float = 0.78f,
    val showNumberRow: Boolean = true,
    val hapticEnabled: Boolean = true,
    val hapticStrengthMs: Int = 18,
    val keyPopupEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = true,
    val autoCapEnabled: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val autoFullscreen: Boolean = true,
    val keyboardHeightScale: Float = 1.0f,
    val oneHandedMode: OneHandedMode = OneHandedMode.OFF,
    val textShortcuts: Map<String, String> = emptyMap(),
    val customWords: Set<String> = emptySet(),
    val clipboardHistory: List<String> = emptyList(),
)
