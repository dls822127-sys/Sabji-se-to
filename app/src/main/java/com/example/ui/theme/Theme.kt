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

private val SabziLightScheme = lightColorScheme(
    primary = SabziEmerald,
    onPrimary = Color.White,
    primaryContainer = SabziLeafSoft,
    onPrimaryContainer = SabziEmeraldDark,
    secondary = SabziLeaf,
    onSecondary = Color.White,
    secondaryContainer = SabziMintWash,
    onSecondaryContainer = InkPrimary,
    tertiary = HarvestAmber,
    onTertiary = Color.White,
    tertiaryContainer = HarvestAmberSoft,
    onTertiaryContainer = Color(0xFF5C3500),
    background = MarketCream,
    onBackground = InkPrimary,
    surface = MarketSurface,
    onSurface = InkPrimary,
    surfaceVariant = MarketSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = MarketOutline,
    outlineVariant = MarketOutlineVariant,
    error = TomatoCoral,
    onError = Color.White,
    errorContainer = TomatoCoralSoft,
    onErrorContainer = Color(0xFF6B150D),
)

private val SabziDarkScheme = darkColorScheme(
    primary = DarkEmerald,
    onPrimary = Color(0xFF042D14),
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = Color(0xFFC2F3D1),
    secondary = SabziLeaf,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkInk,
    tertiary = Color(0xFFFFB963),
    onTertiary = Color(0xFF472700),
    tertiaryContainer = Color(0xFF5B3507),
    onTertiaryContainer = Color(0xFFFFDDB5),
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF394A3E),
    outlineVariant = Color(0xFF28372D),
    error = Color(0xFFFF8A7A),
    onError = Color(0xFF560E07),
    errorContainer = Color(0xFF751D13),
    onErrorContainer = Color(0xFFFFDAD4),
)

val SabziShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SabziSetuTheme(
    isHindi: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SabziDarkScheme else SabziLightScheme,
        typography = sabziTypography(isHindi = isHindi),
        shapes = SabziShapes,
        content = content,
    )
}
