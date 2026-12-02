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

@Immutable
data class KeyboardPreferences(
    val themeMode: LunaThemeMode = LunaThemeMode.AUTO,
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
