package com.example.data

import androidx.compose.runtime.Immutable

enum class LunaThemeMode {
    GODDESS_LUNA,
    AUTO,
    DARK,
    LIGHT,
    AURORA,
    NEBULA,
    OCEAN,
    SAKURA;

    val isAnimated: Boolean
        get() = this == GODDESS_LUNA || this == AURORA || this == NEBULA || this == OCEAN || this == SAKURA

    val isExclusive: Boolean
        get() = this == GODDESS_LUNA

    val isPinned: Boolean
        get() = this == GODDESS_LUNA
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
    val customWords: Set<String> = emptySet(),
    val clipboardHistory: List<String> = emptyList(),
    val goddessOffsetX: Float = 0f,
    val goddessOffsetY: Float = -0.10f,
    val goddessScale: Float = 1.08f,
    val goddessKeyOpacity: Float = 0.58f,
)
