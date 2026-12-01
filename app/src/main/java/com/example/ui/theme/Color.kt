package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Material 3 Companion App Tokens — Midnight & Daylight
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

// Aurora Borealis Theme Tokens
val AuroraPrimary = Color(0xFF34E8C4)
val AuroraOnPrimary = Color(0xFF04261F)
val AuroraPrimaryContainer = Color(0xFF0E3D3A)
val AuroraOnPrimaryContainer = Color(0xFFC2FFF0)
val AuroraBackground = Color(0xFF07101C)
val AuroraSurface = Color(0xFF0D1B2A)
val AuroraSurfaceVariant = Color(0xFF16293D)
val AuroraOutline = Color(0xFF23435E)

// Nebula Cosmic Theme Tokens
val NebulaPrimary = Color(0xFFC084FC)
val NebulaOnPrimary = Color(0xFF240842)
val NebulaPrimaryContainer = Color(0xFF36195E)
val NebulaOnPrimaryContainer = Color(0xFFF3E4FF)
val NebulaBackground = Color(0xFF0B0718)
val NebulaSurface = Color(0xFF150F2B)
val NebulaSurfaceVariant = Color(0xFF221A42)
val NebulaOutline = Color(0xFF3C2B6B)

// Abyssal Ocean Wave Theme Tokens
val OceanPrimary = Color(0xFF38BDF8)
val OceanOnPrimary = Color(0xFF052236)
val OceanPrimaryContainer = Color(0xFF0D3856)
val OceanOnPrimaryContainer = Color(0xFFD5F1FF)
val OceanBackground = Color(0xFF05111C)
val OceanSurface = Color(0xFF0B1E2E)
val OceanSurfaceVariant = Color(0xFF122C42)
val OceanOutline = Color(0xFF1F4766)

// Sakura Breeze Theme Tokens
val SakuraPrimary = Color(0xFFF472B6)
val SakuraOnPrimary = Color(0xFF3B0823)
val SakuraPrimaryContainer = Color(0xFF4F1736)
val SakuraOnPrimaryContainer = Color(0xFFFFE0EE)
val SakuraBackground = Color(0xFF160B15)
val SakuraSurface = Color(0xFF221220)
val SakuraSurfaceVariant = Color(0xFF321B2F)
val SakuraOutline = Color(0xFF542D4E)

// Goddess Luna Exclusive Theme Tokens
val GoddessLunaPrimary = Color(0xFFFDE68A)
val GoddessLunaOnPrimary = Color(0xFF241642)
val GoddessLunaPrimaryContainer = Color(0xFF2E1E59)
val GoddessLunaOnPrimaryContainer = Color(0xFFFFF4CC)
val GoddessLunaSecondary = Color(0xFFC4B5FD)
val GoddessLunaBackground = Color(0xFF070514)
val GoddessLunaSurface = Color(0xFF110D29)
val GoddessLunaSurfaceVariant = Color(0xFF1D1640)
val GoddessLunaOutline = Color(0xFF4C3A85)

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
    val glowAccent: Color,
    val secondaryGlowAccent: Color = glowAccent,
    val keyBorderAccent: Color = Color.Transparent,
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
    glowAccent = Color(0xFF7C9EFF),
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
    glowAccent = Color(0xFF3F5EEB),
)

val AuroraLunaKeyboardColors = LunaKeyboardColors(
    deckBackground = Color.Transparent,
    suggestionStripBackground = Color(0x55081421),
    keyBackground = Color(0xBF122538),
    keyPressedBackground = Color(0xE61F455E),
    modifierKeyBackground = Color(0xB80C1B2B),
    modifierKeyPressedBackground = Color(0xE019364D),
    accentKeyBackground = Color(0xFF14B8A6),
    accentKeyPressedBackground = Color(0xFF0D9488),
    keyText = Color(0xFFECFEFF),
    modifierKeyText = Color(0xFFA5F3FC),
    accentKeyText = Color(0xFF04261F),
    keyHintText = Color(0xFF67D8CB),
    keyShadow = Color(0xAA030912),
    popupBackground = Color(0xFF16324A),
    popupBorder = Color(0xFF2DD4BF),
    popupText = Color(0xFFECFEFF),
    suggestionPillBackground = Color(0xBF102233),
    suggestionAutoCorrectBackground = Color(0xD9153D4D),
    suggestionText = Color(0xFFECFEFF),
    divider = Color(0x552DD4BF),
    spacebarLabel = Color(0xFF7BE3D5),
    glowAccent = Color(0xFF2DD4BF),
)

val NebulaLunaKeyboardColors = LunaKeyboardColors(
    deckBackground = Color.Transparent,
    suggestionStripBackground = Color(0x55120A26),
    keyBackground = Color(0xBF221640),
    keyPressedBackground = Color(0xE63D2570),
    modifierKeyBackground = Color(0xB8180F30),
    modifierKeyPressedBackground = Color(0xE02F1D57),
    accentKeyBackground = Color(0xFF9333EA),
    accentKeyPressedBackground = Color(0xFF7E22CE),
    keyText = Color(0xFFF5F0FF),
    modifierKeyText = Color(0xFFD8B4FE),
    accentKeyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFFA78BFA),
    keyShadow = Color(0xAA05030D),
    popupBackground = Color(0xFF2B1B52),
    popupBorder = Color(0xFFC084FC),
    popupText = Color(0xFFF5F0FF),
    suggestionPillBackground = Color(0xBF1F143B),
    suggestionAutoCorrectBackground = Color(0xD9382066),
    suggestionText = Color(0xFFF5F0FF),
    divider = Color(0x55C084FC),
    spacebarLabel = Color(0xFFC4B5FD),
    glowAccent = Color(0xFFC084FC),
)

val OceanLunaKeyboardColors = LunaKeyboardColors(
    deckBackground = Color.Transparent,
    suggestionStripBackground = Color(0x55061524),
    keyBackground = Color(0xBF0E283D),
    keyPressedBackground = Color(0xE61B486B),
    modifierKeyBackground = Color(0xB8091E2E),
    modifierKeyPressedBackground = Color(0xE0143854),
    accentKeyBackground = Color(0xFF0EA5E9),
    accentKeyPressedBackground = Color(0xFF0284C7),
    keyText = Color(0xFFEFF9FF),
    modifierKeyText = Color(0xFF93C5FD),
    accentKeyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFF7DD3FC),
    keyShadow = Color(0xAA020912),
    popupBackground = Color(0xFF123652),
    popupBorder = Color(0xFF38BDF8),
    popupText = Color(0xFFEFF9FF),
    suggestionPillBackground = Color(0xBF0C2336),
    suggestionAutoCorrectBackground = Color(0xD9164263),
    suggestionText = Color(0xFFEFF9FF),
    divider = Color(0x5538BDF8),
    spacebarLabel = Color(0xFF7DD3FC),
    glowAccent = Color(0xFF38BDF8),
)

val SakuraLunaKeyboardColors = LunaKeyboardColors(
    deckBackground = Color.Transparent,
    suggestionStripBackground = Color(0x551F0D1D),
    keyBackground = Color(0xBF331930),
    keyPressedBackground = Color(0xE6592851),
    modifierKeyBackground = Color(0xB8261224),
    modifierKeyPressedBackground = Color(0xE0472042),
    accentKeyBackground = Color(0xFFEC4899),
    accentKeyPressedBackground = Color(0xFFDB2777),
    keyText = Color(0xFFFFF1F6),
    modifierKeyText = Color(0xFFFBCFE8),
    accentKeyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFFF472B6),
    keyShadow = Color(0xAA10050E),
    popupBackground = Color(0xFF471F40),
    popupBorder = Color(0xFFF472B6),
    popupText = Color(0xFFFFF1F6),
    suggestionPillBackground = Color(0xBF2E152B),
    suggestionAutoCorrectBackground = Color(0xD959224E),
    suggestionText = Color(0xFFFFF1F6),
    divider = Color(0x55F472B6),
    spacebarLabel = Color(0xFFF9A8D4),
    glowAccent = Color(0xFFF472B6),
)

val GoddessLunaKeyboardColors = LunaKeyboardColors(
    deckBackground = Color.Transparent,
    suggestionStripBackground = Color(0x660B081F),
    keyBackground = Color(0xC2171233),
    keyPressedBackground = Color(0xEB302263),
    modifierKeyBackground = Color(0xBA110D29),
    modifierKeyPressedBackground = Color(0xE6261C52),
    accentKeyBackground = Color(0xFF9D7BF8),
    accentKeyPressedBackground = Color(0xFF7C55EC),
    keyText = Color(0xFFFAF6FF),
    modifierKeyText = Color(0xFFE9DDFF),
    accentKeyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFFFDE68A),
    keyShadow = Color(0xB804020D),
    popupBackground = Color(0xFF22184A),
    popupBorder = Color(0xFFFDE68A),
    popupText = Color(0xFFFFFBEB),
    suggestionPillBackground = Color(0xC2181236),
    suggestionAutoCorrectBackground = Color(0xE0312363),
    suggestionText = Color(0xFFFFF8DC),
    divider = Color(0x55FDE68A),
    spacebarLabel = Color(0xFFFDE68A),
    glowAccent = Color(0xFFFDE68A),
    secondaryGlowAccent = Color(0xFFA78BFA),
    keyBorderAccent = Color(0x4AFDE68A),
)
