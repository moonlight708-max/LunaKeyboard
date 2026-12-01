package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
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

private val GoddessLunaColorScheme = darkColorScheme(
    primary = GoddessLunaPrimary,
    onPrimary = GoddessLunaOnPrimary,
    primaryContainer = GoddessLunaPrimaryContainer,
    onPrimaryContainer = GoddessLunaOnPrimaryContainer,
    secondary = GoddessLunaSecondary,
    onSecondary = GoddessLunaOnPrimary,
    background = GoddessLunaBackground,
    onBackground = LunaOnSurfaceDark,
    surface = GoddessLunaSurface,
    onSurface = LunaOnSurfaceDark,
    surfaceVariant = GoddessLunaSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariantDark,
    outline = GoddessLunaOutline,
)

private object ColorTokens {
    val AuroraSecondary = androidx.compose.ui.graphics.Color(0xFF7DD3FC)
    val NebulaSecondary = androidx.compose.ui.graphics.Color(0xFFF472B6)
    val OceanSecondary = androidx.compose.ui.graphics.Color(0xFF2DD4BF)
    val SakuraSecondary = androidx.compose.ui.graphics.Color(0xFFFDA4AF)
}

val LocalLunaKeyboardColors = staticCompositionLocalOf { DarkLunaKeyboardColors }
val LocalLunaThemeMode = staticCompositionLocalOf { LunaThemeMode.AUTO }

fun isLunaThemeDark(themeMode: LunaThemeMode, systemDark: Boolean): Boolean = when (themeMode) {
    LunaThemeMode.AUTO -> systemDark
    LunaThemeMode.LIGHT -> false
    LunaThemeMode.GODDESS_LUNA,
    LunaThemeMode.DARK,
    LunaThemeMode.AURORA,
    LunaThemeMode.NEBULA,
    LunaThemeMode.OCEAN,
    LunaThemeMode.SAKURA -> true
}

@Composable
fun LunaTheme(
    themeMode: LunaThemeMode = LunaThemeMode.AUTO,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveMode = when (themeMode) {
        LunaThemeMode.AUTO -> if (systemDark) LunaThemeMode.DARK else LunaThemeMode.LIGHT
        else -> themeMode
    }

    val colorScheme = when (effectiveMode) {
        LunaThemeMode.GODDESS_LUNA -> GoddessLunaColorScheme
        LunaThemeMode.LIGHT -> LunaLightColorScheme
        LunaThemeMode.DARK, LunaThemeMode.AUTO -> LunaDarkColorScheme
        LunaThemeMode.AURORA -> AuroraColorScheme
        LunaThemeMode.NEBULA -> NebulaColorScheme
        LunaThemeMode.OCEAN -> OceanColorScheme
        LunaThemeMode.SAKURA -> SakuraColorScheme
    }

    val keyboardColors = when (effectiveMode) {
        LunaThemeMode.GODDESS_LUNA -> GoddessLunaKeyboardColors
        LunaThemeMode.LIGHT -> LightLunaKeyboardColors
        LunaThemeMode.DARK, LunaThemeMode.AUTO -> DarkLunaKeyboardColors
        LunaThemeMode.AURORA -> AuroraLunaKeyboardColors
        LunaThemeMode.NEBULA -> NebulaLunaKeyboardColors
        LunaThemeMode.OCEAN -> OceanLunaKeyboardColors
        LunaThemeMode.SAKURA -> SakuraLunaKeyboardColors
    }

    CompositionLocalProvider(
        LocalLunaKeyboardColors provides keyboardColors,
        LocalLunaThemeMode provides effectiveMode,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LunaTypography,
            content = content,
        )
    }
}
