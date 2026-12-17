package com.example.rentnear.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// private val DarkColorScheme = darkColorScheme(
//    primary = Purple80,
//    secondary = PurpleGrey80,
//    tertiary = Pink80
// )

private val LightColorScheme =
    lightColorScheme(
        primary = primary,
        secondary = secondary,
        tertiary = tertiary,
        onPrimary = neutral,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        background = neutralVariant,
        surface = testBg,
        onBackground = Color(0xFF0F172A),
        onSurface = Color(0xFF0F172A),
    )

private val DarkColorScheme = darkColorScheme()

@Composable
fun RentNearTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
