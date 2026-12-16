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
    primary = BrandTeal,
    onPrimary = Color.White,
    primaryContainer = BrandTealSoft,
    onPrimaryContainer = BrandTealDark,
    secondary = BrandNavy,
    onSecondary = Color.White,
    secondaryContainer = SurfaceMuted,
    onSecondaryContainer = BrandNavy,
    tertiary = RatingAmber,
    onTertiary = Color.White,
    background = CanvasIce,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderSubtle.copy(alpha = 0.6f),
    error = DangerRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandTealBright,
    onPrimary = BrandNavyDeep,
    primaryContainer = BrandTealDark,
    onPrimaryContainer = BrandTealSoft,
    secondary = Color(0xFF93C5FD),
    onSecondary = BrandNavyDeep,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = Color.White,
    tertiary = RatingAmber,
    onTertiary = BrandNavyDeep,
    background = DarkBackground,
    onBackground = Color(0xFFEBF2F7),
    surface = DarkSurface,
    onSurface = Color(0xFFEBF2F7),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFF9EB3C4),
    outline = DarkBorder,
    outlineVariant = DarkBorder.copy(alpha = 0.6f),
    error = Color(0xFFF87171),
    onError = BrandNavyDeep
)

val ServeEaseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ServeEaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ServeEaseTypography,
        shapes = ServeEaseShapes,
        content = content
    )
}
