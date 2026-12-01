package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SegmentaLightColorScheme = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = DeepTealTint,
    onPrimaryContainer = DeepTealDark,
    secondary = CoralAccent,
    onSecondary = Color.White,
    secondaryContainer = CoralSoft,
    onSecondaryContainer = DeepTealDark,
    tertiary = CategoryPsikografis,
    onTertiary = Color.White,
    tertiaryContainer = CategoryPsikografisSoft,
    onTertiaryContainer = DeepTealDark,
    background = WarmCream,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = WarmCreamDark,
    onSurfaceVariant = TextSecondary,
    outline = WarmBorder,
    error = ErrorRed,
    onError = Color.White
)

val SegmentaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SegmentaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SegmentaLightColorScheme,
        typography = SegmentaTypography,
        shapes = SegmentaShapes,
        content = content
    )
}
