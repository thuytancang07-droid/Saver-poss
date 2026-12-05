package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Cobalt600,
    onPrimary = Color.White,
    primaryContainer = Blue100,
    onPrimaryContainer = Cobalt700,
    secondary = Indigo600,
    onSecondary = Color.White,
    secondaryContainer = Blue50,
    onSecondaryContainer = Indigo700,
    tertiary = Emerald600,
    onTertiary = Color.White,
    tertiaryContainer = Emerald100,
    onTertiaryContainer = Emerald600,
    error = Crimson600,
    onError = Color.White,
    errorContainer = Crimson100,
    onErrorContainer = Crimson600,
    background = Slate100,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate50,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Slate100
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Navy950,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Blue100,
    secondary = Color(0xFF818CF8),
    onSecondary = Navy950,
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Blue100,
    tertiary = Emerald500,
    onTertiary = Navy950,
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Emerald100,
    error = Color(0xFFF87171),
    onError = Navy950,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Crimson100,
    background = Slate900,
    onBackground = Slate50,
    surface = Slate800,
    onSurface = Slate50,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Slate300,
    outline = Slate700,
    outlineVariant = Slate800
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SaverPosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
