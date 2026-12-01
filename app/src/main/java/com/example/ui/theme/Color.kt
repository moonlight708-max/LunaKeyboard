package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Material 3 Companion App Tokens
val LunaPrimaryDark = Color(0xFF8AA8FF)
val LunaOnPrimaryDark = Color(0xFF0A1B4D)
val LunaPrimaryContainerDark = Color(0xFF1F326B)
val LunaOnPrimaryContainerDark = Color(0xFFDCE4FF)
val LunaSecondaryDark = Color(0xFFB7C4EB)
val LunaOnSecondaryDark = Color(0xFF212E4F)
val LunaBackgroundDark = Color(0xFF0B0F19)
val LunaSurfaceDark = Color(0xFF121826)
val LunaSurfaceVariantDark = Color(0xFF1C2438)
val LunaOnSurfaceDark = Color(0xFFEEF2FF)
val LunaOnSurfaceVariantDark = Color(0xFFA6B2D1)
val LunaOutlineDark = Color(0xFF2C3650)

val LunaPrimaryLight = Color(0xFF3F5EEB)
val LunaOnPrimaryLight = Color(0xFFFFFFFF)
val LunaPrimaryContainerLight = Color(0xFFDFE6FF)
val LunaOnPrimaryContainerLight = Color(0xFF0F205C)
val LunaSecondaryLight = Color(0xFF546184)
val LunaOnSecondaryLight = Color(0xFFFFFFFF)
val LunaBackgroundLight = Color(0xFFF4F6FB)
val LunaSurfaceLight = Color(0xFFFFFFFF)
val LunaSurfaceVariantLight = Color(0xFFE6ECF7)
val LunaOnSurfaceLight = Color(0xFF131926)
val LunaOnSurfaceVariantLight = Color(0xFF576380)
val LunaOutlineLight = Color(0xFFD1DAEB)

@Immutable
data class LunaKeyboardColors(
    val deckBackground: Color,
    val suggestionStripBackground: Color,
    val keyBackground: Color,
    val keyPressedBackground: Color,
    val modifierKeyBackground: Color,
    val modifierKeyPressedBackground: Color,
    val accentKeyBackground: Color,
    val accentKeyPressedBackground: Color,
    val keyText: Color,
    val modifierKeyText: Color,
    val accentKeyText: Color,
    val keyHintText: Color,
    val keyShadow: Color,
    val popupBackground: Color,
    val popupBorder: Color,
    val popupText: Color,
    val suggestionPillBackground: Color,
    val suggestionAutoCorrectBackground: Color,
    val suggestionText: Color,
    val divider: Color,
    val spacebarLabel: Color,
)

val DarkLunaKeyboardColors = LunaKeyboardColors(
    deckBackground = Color(0xFF0D111A),
    suggestionStripBackground = Color(0xFF121724),
    keyBackground = Color(0xFF1E2638),
    keyPressedBackground = Color(0xFF32405E),
    modifierKeyBackground = Color(0xFF171E2E),
    modifierKeyPressedBackground = Color(0xFF2A3652),
    accentKeyBackground = Color(0xFF4F72F5),
    accentKeyPressedBackground = Color(0xFF3B5DE0),
    keyText = Color(0xFFF1F5FF),
    modifierKeyText = Color(0xFFB8C5E6),
    accentKeyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFF8392B8),
    keyShadow = Color(0xFF06090F),
    popupBackground = Color(0xFF2A3654),
    popupBorder = Color(0xFF4F6291),
    popupText = Color(0xFFFFFFFF),
    suggestionPillBackground = Color(0xFF1B2336),
    suggestionAutoCorrectBackground = Color(0xFF28375C),
    suggestionText = Color(0xFFE7EDFF),
    divider = Color(0xFF21293C),
    spacebarLabel = Color(0xFF7D8CB2),
)

val LightLunaKeyboardColors = LunaKeyboardColors(
    deckBackground = Color(0xFFE6ECF5),
    suggestionStripBackground = Color(0xFFDDE4F0),
    keyBackground = Color(0xFFFFFFFF),
    keyPressedBackground = Color(0xFFD6E1FA),
    modifierKeyBackground = Color(0xFFD0D9E8),
    modifierKeyPressedBackground = Color(0xFFBCC7DC),
    accentKeyBackground = Color(0xFF3F5EEB),
    accentKeyPressedBackground = Color(0xFF2F4CD4),
    keyText = Color(0xFF121826),
    modifierKeyText = Color(0xFF313D59),
    accentKeyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFF6B7999),
    keyShadow = Color(0xFFB9C4D8),
    popupBackground = Color(0xFFFFFFFF),
    popupBorder = Color(0xFFB9C6E0),
    popupText = Color(0xFF121826),
    suggestionPillBackground = Color(0xFFF5F7FC),
    suggestionAutoCorrectBackground = Color(0xFFDCE4FF),
    suggestionText = Color(0xFF161E31),
    divider = Color(0xFFC8D2E3),
    spacebarLabel = Color(0xFF5D6B8B),
)
