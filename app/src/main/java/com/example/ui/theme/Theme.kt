package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = MintAccent,
    secondary = ForestGreen,
    tertiary = WaterBlue,
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    error = HeatCritical
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    secondary = MintAccent,
    tertiary = WaterBlue,
    background = DarkCharcoal,
    surface = CardBackground,
    onPrimary = Color.White,
    onSecondary = TextLight,
    onTertiary = Color.White,
    onBackground = TextLight,
    onSurface = TextLight,
    error = HeatCritical
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Force Professional Polish theme by default
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
