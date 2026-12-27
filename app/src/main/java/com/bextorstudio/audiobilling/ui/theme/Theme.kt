package com.bextorstudio.audiobilling.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = Color(0xFF042F2E),
    secondary = AmberAccent,
    onSecondary = Color.White,
    tertiary = TealLight,
    background = NightBackground,
    surface = NightSurface,
    surfaceVariant = Color(0xFF1E2B28),
    onBackground = Color(0xFFE7EEEC),
    onSurface = Color(0xFFE7EEEC),
    onSurfaceVariant = Color(0xFFB6C4C0)
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    secondary = AmberAccent,
    onSecondary = Color.White,
    tertiary = TealDark,
    background = CreamBackground,
    surface = Color.White,
    surfaceVariant = Color(0xFFE7EEEB),
    onBackground = Ink,
    onSurface = Ink,
    onSurfaceVariant = Muted
)

@Composable
fun JetPackTestingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
