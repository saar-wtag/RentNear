package com.example.rentnear.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


private val LightColorScheme =
    lightColorScheme(
        primary = PrimaryTeal,
        onPrimary = Color.White,
        secondary = secondary,
        tertiary = tertiary,
        background = ScreenBackground,
        onBackground = PrimaryText,
        surface = Color.White,
        onSurface = PrimaryText,
        surfaceVariant = LightTeal,
        onSurfaceVariant = SecondaryText,
        outline = BorderColor,
        secondaryContainer = LightTeal,
        onSecondaryContainer = PrimaryTeal,
    )

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF5ED3BC),
    onPrimary = Color(0xFF00382F),
    background = Color(0xFF0F1419),
    onBackground = Color(0xFFE1E7EC),
    surface = Color(0xFF182028),
    onSurface = Color(0xFFE1E7EC),
    surfaceVariant = Color(0xFF24303B),
    onSurfaceVariant = Color(0xFFA9B7C2),
    outline = Color(0xFF3B4A57),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF540003),
)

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
