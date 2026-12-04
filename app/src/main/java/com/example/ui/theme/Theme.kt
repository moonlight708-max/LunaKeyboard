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

private val StarlightPrismColorScheme = darkColorScheme(
    primary = StarlightPrimary,
    onPrimary = StarlightOnPrimary,
    primaryContainer = StarlightPrimaryContainer,
    onPrimaryContainer = StarlightOnPrimaryContainer,
    secondary = ColorTokens.StarlightSecondary,
    onSecondary = StarlightOnPrimary,
    background = StarlightBackground,
    onBackground = LunaOnSurfaceDark,
    surface = StarlightSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = StarlightSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = StarlightOutline,
)

private val FrostGlacierColorScheme = darkColorScheme(
    primary = FrostPrimary,
    onPrimary = FrostOnPrimary,
    primaryContainer = FrostPrimaryContainer,
    onPrimaryContainer = FrostOnPrimaryContainer,
    secondary = ColorTokens.FrostSecondary,
    onSecondary = FrostOnPrimary,
    background = FrostBackground,
    onBackground = LunaOnSurfaceDark,
    surface = FrostSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = FrostSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = FrostOutline,
)

private val SunsetVaporColorScheme = darkColorScheme(
    primary = SunsetPrimary,
    onPrimary = SunsetOnPrimary,
    primaryContainer = SunsetPrimaryContainer,
    onPrimaryContainer = SunsetOnPrimaryContainer,
    secondary = ColorTokens.SunsetSecondary,
    onSecondary = SunsetOnPrimary,
    background = SunsetBackground,
    onBackground = LunaOnSurfaceDark,
    surface = SunsetSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = SunsetSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = SunsetOutline,
)

private val MidnightGalaxyColorScheme = darkColorScheme(
    primary = GalaxyPrimary,
    onPrimary = GalaxyOnPrimary,
    primaryContainer = GalaxyPrimaryContainer,
    onPrimaryContainer = GalaxyOnPrimaryContainer,
    secondary = ColorTokens.GalaxySecondary,
    onSecondary = GalaxyOnPrimary,
    background = GalaxyBackground,
    onBackground = LunaOnSurfaceDark,
    surface = GalaxySurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = GalaxySurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = GalaxyOutline,
)

private val ObsidianGoldColorScheme = darkColorScheme(
    primary = ObsidianGoldPrimary,
    onPrimary = ObsidianGoldOnPrimary,
    primaryContainer = ObsidianGoldPrimaryContainer,
    onPrimaryContainer = ObsidianGoldOnPrimaryContainer,
    secondary = ColorTokens.ObsidianGoldSecondary,
    onSecondary = ObsidianGoldOnPrimary,
    background = ObsidianGoldBackground,
    onBackground = LunaOnSurfaceDark,
    surface = ObsidianGoldSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = ObsidianGoldSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = ObsidianGoldOutline,
)

private val QuantumPrismColorScheme = darkColorScheme(
    primary = QuantumPrimary,
    onPrimary = QuantumOnPrimary,
    primaryContainer = QuantumPrimaryContainer,
    onPrimaryContainer = QuantumOnPrimaryContainer,
    secondary = ColorTokens.QuantumSecondary,
    onSecondary = QuantumOnPrimary,
    background = QuantumBackground,
    onBackground = LunaOnSurfaceDark,
    surface = QuantumSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = QuantumSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = QuantumOutline,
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
    val StarlightSecondary = androidx.compose.ui.graphics.Color(0xFFC084FC)
    val FrostSecondary = androidx.compose.ui.graphics.Color(0xFF93C5FD)
    val SunsetSecondary = androidx.compose.ui.graphics.Color(0xFFF472B6)
    val GalaxySecondary = androidx.compose.ui.graphics.Color(0xFF38BDF8)
    val ObsidianGoldSecondary = androidx.compose.ui.graphics.Color(0xFFFDE68A)
    val QuantumSecondary = androidx.compose.ui.graphics.Color(0xFFE879F9)
}

val LocalLunaKeyboardColors = staticCompositionLocalOf { DarkLunaKeyboardColors }
val LocalLunaThemeMode = staticCompositionLocalOf { LunaThemeMode.AUTO }
val LocalLunaKeyFontFamily = staticCompositionLocalOf { PlusJakartaSansFamily }
val LocalLunaHintFontFamily = staticCompositionLocalOf { InterFontFamily }

fun isLunaThemeDark(themeMode: LunaThemeMode, systemDark: Boolean): Boolean = when (themeMode) {
    LunaThemeMode.AUTO -> systemDark
    LunaThemeMode.LIGHT -> false
    LunaThemeMode.DARK,
    LunaThemeMode.STARLIGHT_PRISM,
    LunaThemeMode.FROST_GLACIER,
    LunaThemeMode.SUNSET_VAPOR,
    LunaThemeMode.MIDNIGHT_GALAXY,
    LunaThemeMode.AURORA,
    LunaThemeMode.NEBULA,
    LunaThemeMode.OCEAN,
    LunaThemeMode.SAKURA,
    LunaThemeMode.CYBER_NEON,
    LunaThemeMode.GOLDEN_ECLIPSE,
    LunaThemeMode.CRIMSON_VELVET,
    LunaThemeMode.EMERALD_MIST,
    LunaThemeMode.OBSIDIAN_GOLD,
    LunaThemeMode.QUANTUM_PRISM -> true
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
        LunaThemeMode.STARLIGHT_PRISM -> StarlightPrismColorScheme
        LunaThemeMode.FROST_GLACIER -> FrostGlacierColorScheme
        LunaThemeMode.SUNSET_VAPOR -> SunsetVaporColorScheme
        LunaThemeMode.MIDNIGHT_GALAXY -> MidnightGalaxyColorScheme
        LunaThemeMode.AURORA -> AuroraColorScheme
        LunaThemeMode.NEBULA -> NebulaColorScheme
        LunaThemeMode.OCEAN -> OceanColorScheme
        LunaThemeMode.SAKURA -> SakuraColorScheme
        LunaThemeMode.CYBER_NEON -> CyberNeonColorScheme
        LunaThemeMode.GOLDEN_ECLIPSE -> GoldenColorScheme
        LunaThemeMode.CRIMSON_VELVET -> CrimsonColorScheme
        LunaThemeMode.EMERALD_MIST -> EmeraldColorScheme
        LunaThemeMode.OBSIDIAN_GOLD -> ObsidianGoldColorScheme
        LunaThemeMode.QUANTUM_PRISM -> QuantumPrismColorScheme
    }

    val keyboardColors = when (effectiveMode) {
        LunaThemeMode.LIGHT -> LightLunaKeyboardColors
        LunaThemeMode.DARK, LunaThemeMode.AUTO -> DarkLunaKeyboardColors
        LunaThemeMode.STARLIGHT_PRISM -> StarlightPrismLunaKeyboardColors
        LunaThemeMode.FROST_GLACIER -> FrostGlacierLunaKeyboardColors
        LunaThemeMode.SUNSET_VAPOR -> SunsetVaporLunaKeyboardColors
        LunaThemeMode.MIDNIGHT_GALAXY -> MidnightGalaxyLunaKeyboardColors
        LunaThemeMode.AURORA -> AuroraLunaKeyboardColors
        LunaThemeMode.NEBULA -> NebulaLunaKeyboardColors
        LunaThemeMode.OCEAN -> OceanLunaKeyboardColors
        LunaThemeMode.SAKURA -> SakuraLunaKeyboardColors
        LunaThemeMode.CYBER_NEON -> CyberNeonLunaKeyboardColors
        LunaThemeMode.GOLDEN_ECLIPSE -> GoldenEclipseLunaKeyboardColors
        LunaThemeMode.CRIMSON_VELVET -> CrimsonVelvetLunaKeyboardColors
        LunaThemeMode.EMERALD_MIST -> EmeraldMistLunaKeyboardColors
        LunaThemeMode.OBSIDIAN_GOLD -> ObsidianGoldLunaKeyboardColors
        LunaThemeMode.QUANTUM_PRISM -> QuantumPrismLunaKeyboardColors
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
