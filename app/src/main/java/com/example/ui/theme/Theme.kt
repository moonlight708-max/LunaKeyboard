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

val LocalLunaKeyboardColors = staticCompositionLocalOf { DarkLunaKeyboardColors }

@Composable
fun LunaTheme(
    themeMode: LunaThemeMode = LunaThemeMode.AUTO,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        LunaThemeMode.AUTO -> systemDark
        LunaThemeMode.DARK -> true
        LunaThemeMode.LIGHT -> false
    }

    val colorScheme = if (useDark) LunaDarkColorScheme else LunaLightColorScheme
    val keyboardColors = if (useDark) DarkLunaKeyboardColors else LightLunaKeyboardColors

    CompositionLocalProvider(LocalLunaKeyboardColors provides keyboardColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LunaTypography,
            content = content,
        )
    }
}
