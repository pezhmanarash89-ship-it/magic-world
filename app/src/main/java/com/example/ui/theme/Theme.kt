package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MagicBrightColorScheme = lightColorScheme(
    primary = RoyalPurpleMid,
    onPrimary = Color.White,
    primaryContainer = FrostedLavender,
    onPrimaryContainer = DeepPlumText,
    secondary = CandyGreenMid,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFFFE0),
    onSecondaryContainer = Color(0xFF0E5E13),
    tertiary = BerryPinkMid,
    onTertiary = Color.White,
    background = SkyAzureMid,
    onBackground = DeepPlumText,
    surface = FrostedPanelBg,
    onSurface = DeepPlumText,
    surfaceVariant = SoftVioletCard,
    onSurfaceVariant = IndigoBodyText,
    outline = Color.White,
    error = HeartCoral,
    onError = Color.White
)

private val MagicShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun MagicWorldTheme(
    isPersian: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MagicBrightColorScheme,
        typography = buildMagicTypography(isPersian),
        shapes = MagicShapes,
        content = content
    )
}
