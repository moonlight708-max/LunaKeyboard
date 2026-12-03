package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.LunaFontStyle
import com.example.data.LunaThemeMode

private val LunaDarkColorScheme = darkColorScheme(
    primary = LunaPrimaryDark,
    onPrimary = LunaOnPrimaryDark,
    primaryContainer = LunaPrimaryContainerDark,
    onPrimaryContainer = LunaOnPrimaryContainerDark,
    secondary = LunaSecondaryDark,
    onSecondary = LunaOnSecondaryDark,
    background = LunaBackgroundDark,
    onBackground = LunaOnSurfaceDark,
    surface = LunaSurfaceDark,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = LunaSurfaceVariantDark,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = LunaOutlineDark,
)

private val LunaLightColorScheme = lightColorScheme(
    primary = LunaPrimaryLight,
    onPrimary = LunaOnPrimaryLight,
    primaryContainer = LunaPrimaryContainerLight,
    onPrimaryContainer = LunaOnPrimaryContainerLight,
    secondary = LunaSecondaryLight,
    onSecondary = LunaOnSecondaryLight,
    background = LunaBackgroundLight,
    onBackground = LunaOnSurfaceLight,
    surface = LunaSurfaceLight,
    onSurface = LunaOnSurfaceLight,
    surfaceVariant = LunaSurfaceVariantLight,
    onSurfaceVariant = LunaOnSurfaceVariantLight,
    outline = LunaOutlineLight,
)

private val AuroraColorScheme = darkColorScheme(
    primary = AuroraPrimary,
    onPrimary = AuroraOnPrimary,
    primaryContainer = AuroraPrimaryContainer,
    onPrimaryContainer = AuroraOnPrimaryContainer,
    secondary = ColorTokens.AuroraSecondary,
    onSecondary = AuroraOnPrimary,
    background = AuroraBackground,
    onBackground = LunaOnSurfaceDark,
    surface = AuroraSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = AuroraSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = AuroraOutline,
)

private val NebulaColorScheme = darkColorScheme(
    primary = NebulaPrimary,
    onPrimary = NebulaOnPrimary,
    primaryContainer = NebulaPrimaryContainer,
    onPrimaryContainer = NebulaOnPrimaryContainer,
    secondary = ColorTokens.NebulaSecondary,
    onSecondary = NebulaOnPrimary,
    background = NebulaBackground,
    onBackground = LunaOnSurfaceDark,
    surface = NebulaSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = NebulaSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = NebulaOutline,
)

private val OceanColorScheme = darkColorScheme(
    primary = OceanPrimary,
    onPrimary = OceanOnPrimary,
    primaryContainer = OceanPrimaryContainer,
    onPrimaryContainer = OceanOnPrimaryContainer,
    secondary = ColorTokens.OceanSecondary,
    onSecondary = OceanOnPrimary,
    background = OceanBackground,
    onBackground = LunaOnSurfaceDark,
    surface = OceanSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = OceanSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = OceanOutline,
)

private val SakuraColorScheme = darkColorScheme(
    primary = SakuraPrimary,
    onPrimary = SakuraOnPrimary,
    primaryContainer = SakuraPrimaryContainer,
    onPrimaryContainer = SakuraOnPrimaryContainer,
    secondary = ColorTokens.SakuraSecondary,
    onSecondary = SakuraOnPrimary,
    background = SakuraBackground,
    onBackground = LunaOnSurfaceDark,
    surface = SakuraSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = SakuraSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = SakuraOutline,
)

private val CyberNeonColorScheme = darkColorScheme(
    primary = CyberNeonPrimary,
    onPrimary = CyberNeonOnPrimary,
    primaryContainer = CyberNeonPrimaryContainer,
    onPrimaryContainer = CyberNeonOnPrimaryContainer,
    secondary = ColorTokens.CyberSecondary,
    onSecondary = CyberNeonOnPrimary,
    background = CyberNeonBackground,
    onBackground = LunaOnSurfaceDark,
    surface = CyberNeonSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = CyberNeonSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = CyberNeonOutline,
)

private val GoldenColorScheme = darkColorScheme(
    primary = GoldenPrimary,
    onPrimary = GoldenOnPrimary,
    primaryContainer = GoldenPrimaryContainer,
    onPrimaryContainer = GoldenOnPrimaryContainer,
    secondary = ColorTokens.GoldenSecondary,
    onSecondary = GoldenOnPrimary,
    background = GoldenBackground,
    onBackground = LunaOnSurfaceDark,
    surface = GoldenSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = GoldenSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = GoldenOutline,
)

private val CrimsonColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = CrimsonOnPrimary,
    primaryContainer = CrimsonPrimaryContainer,
    onPrimaryContainer = CrimsonOnPrimaryContainer,
    secondary = ColorTokens.CrimsonSecondary,
    onSecondary = CrimsonOnPrimary,
    background = CrimsonBackground,
    onBackground = LunaOnSurfaceDark,
    surface = CrimsonSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = CrimsonSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = CrimsonOutline,
)

private val EmeraldColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = ColorTokens.EmeraldSecondary,
    onSecondary = EmeraldOnPrimary,
    background = EmeraldBackground,
    onBackground = LunaOnSurfaceDark,
    surface = EmeraldSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = EmeraldSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = EmeraldOutline,
)

private val ChristmasColorScheme = darkColorScheme(
    primary = ChristmasPrimary,
    onPrimary = ChristmasOnPrimary,
    primaryContainer = ChristmasPrimaryContainer,
    onPrimaryContainer = ChristmasOnPrimaryContainer,
    secondary = ColorTokens.ChristmasSecondary,
    onSecondary = ChristmasOnPrimary,
    background = ChristmasBackground,
    onBackground = LunaOnSurfaceDark,
    surface = ChristmasSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = ChristmasSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = ChristmasOutline,
)

private object ColorTokens {
    val AuroraSecondary = androidx.compose.ui.graphics.Color(0xFF7DD3FC)
    val NebulaSecondary = androidx.compose.ui.graphics.Color(0xFFF472B6)
    val OceanSecondary = androidx.compose.ui.graphics.Color(0xFF2DD4BF)
    val SakuraSecondary = androidx.compose.ui.graphics.Color(0xFFFDA4AF)
    val CyberSecondary = androidx.compose.ui.graphics.Color(0xFFF472B6)
    val GoldenSecondary = androidx.compose.ui.graphics.Color(0xFFC4B5FD)
    val CrimsonSecondary = androidx.compose.ui.graphics.Color(0xFFFDA4AF)
    val EmeraldSecondary = androidx.compose.ui.graphics.Color(0xFF6EE7B7)
    val ChristmasSecondary = androidx.compose.ui.graphics.Color(0xFFFBBF24)
}

val LocalLunaKeyboardColors = staticCompositionLocalOf { DarkLunaKeyboardColors }
val LocalLunaThemeMode = staticCompositionLocalOf { LunaThemeMode.AUTO }
val LocalLunaKeyFontFamily = staticCompositionLocalOf { PlusJakartaSansFamily }
val LocalLunaHintFontFamily = staticCompositionLocalOf { InterFontFamily }

fun isLunaThemeDark(themeMode: LunaThemeMode, systemDark: Boolean): Boolean = when (themeMode) {
    LunaThemeMode.AUTO -> systemDark
    LunaThemeMode.LIGHT -> false
    LunaThemeMode.DARK,
    LunaThemeMode.AURORA,
    LunaThemeMode.NEBULA,
    LunaThemeMode.OCEAN,
    LunaThemeMode.SAKURA,
    LunaThemeMode.CYBER_NEON,
    LunaThemeMode.GOLDEN_ECLIPSE,
    LunaThemeMode.CRIMSON_VELVET,
    LunaThemeMode.EMERALD_MIST,
    LunaThemeMode.CHRISTMAS -> true
}

@Composable
fun LunaTheme(
    themeMode: LunaThemeMode = LunaThemeMode.AUTO,
    fontStyle: LunaFontStyle = LunaFontStyle.MODERN,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveMode = when (themeMode) {
        LunaThemeMode.AUTO -> if (systemDark) LunaThemeMode.DARK else LunaThemeMode.LIGHT
        else -> themeMode
    }

    val colorScheme = when (effectiveMode) {
        LunaThemeMode.LIGHT -> LunaLightColorScheme
        LunaThemeMode.DARK, LunaThemeMode.AUTO -> LunaDarkColorScheme
        LunaThemeMode.AURORA -> AuroraColorScheme
        LunaThemeMode.NEBULA -> NebulaColorScheme
        LunaThemeMode.OCEAN -> OceanColorScheme
        LunaThemeMode.SAKURA -> SakuraColorScheme
        LunaThemeMode.CYBER_NEON -> CyberNeonColorScheme
        LunaThemeMode.GOLDEN_ECLIPSE -> GoldenColorScheme
        LunaThemeMode.CRIMSON_VELVET -> CrimsonColorScheme
        LunaThemeMode.EMERALD_MIST -> EmeraldColorScheme
        LunaThemeMode.CHRISTMAS -> ChristmasColorScheme
    }

    val keyboardColors = when (effectiveMode) {
        LunaThemeMode.LIGHT -> LightLunaKeyboardColors
        LunaThemeMode.DARK, LunaThemeMode.AUTO -> DarkLunaKeyboardColors
        LunaThemeMode.AURORA -> AuroraLunaKeyboardColors
        LunaThemeMode.NEBULA -> NebulaLunaKeyboardColors
        LunaThemeMode.OCEAN -> OceanLunaKeyboardColors
        LunaThemeMode.SAKURA -> SakuraLunaKeyboardColors
        LunaThemeMode.CYBER_NEON -> CyberNeonLunaKeyboardColors
        LunaThemeMode.GOLDEN_ECLIPSE -> GoldenEclipseLunaKeyboardColors
        LunaThemeMode.CRIMSON_VELVET -> CrimsonVelvetLunaKeyboardColors
        LunaThemeMode.EMERALD_MIST -> EmeraldMistLunaKeyboardColors
        LunaThemeMode.CHRISTMAS -> ChristmasLunaKeyboardColors
    }

    val keyFont = fontFamilyForStyle(fontStyle)
    val hintFont = secondaryFontFamilyForStyle(fontStyle)
    val typography = lunaTypographyFor(fontStyle)

    CompositionLocalProvider(
        LocalLunaKeyboardColors provides keyboardColors,
        LocalLunaThemeMode provides effectiveMode,
        LocalLunaKeyFontFamily provides keyFont,
        LocalLunaHintFontFamily provides hintFont,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
