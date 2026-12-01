package com.example.data

enum class LunaThemeMode {
    AUTO,
    DARK,
    LIGHT,
}

data class KeyboardPreferences(
    val themeMode: LunaThemeMode = LunaThemeMode.AUTO,
    val showNumberRow: Boolean = true,
    val hapticEnabled: Boolean = true,
    val hapticStrengthMs: Int = 18,
    val keyPopupEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = true,
    val autoCapEnabled: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val customWords: Set<String> = emptySet(),
    val clipboardHistory: List<String> = emptyList(),
)
