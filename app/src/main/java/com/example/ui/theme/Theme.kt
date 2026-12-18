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

private val LightAtlasColorScheme = lightColorScheme(
    primary = MaritimeTeal,
    onPrimary = Color.White,
    primaryContainer = MaritimeTealContainer,
    onPrimaryContainer = OnMaritimeTealContainer,
    secondary = SigiriyaTerracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = RoyalBrass,
    onTertiary = Color.White,
    tertiaryContainer = RoyalBrassContainer,
    onTertiaryContainer = OnRoyalBrassContainer,
    background = ArchivalIvory,
    onBackground = InkSlate,
    surface = ParchmentWhite,
    onSurface = InkSlate,
    surfaceVariant = WarmSandstone,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ParchmentWhite,
    surfaceContainerLow = Color(0xFFFAF6EE),
    surfaceContainer = Color(0xFFF2ECE0),
    surfaceContainerHigh = WarmSandstone,
    surfaceContainerHighest = Color(0xFFE3DAC9),
    outline = SandstoneBorder,
    outlineVariant = Color(0xFFE6DEC9),
    error = PinCrimson,
    onError = Color.White
)

private val DarkAtlasColorScheme = darkColorScheme(
    primary = SeafoamLight,
    onPrimary = OnSeafoamDark,
    primaryContainer = SeafoamContainerDark,
    onPrimaryContainer = MaritimeTealContainer,
    secondary = TerracottaLight,
    onSecondary = OnTerracottaDark,
    secondaryContainer = TerracottaContainerDark,
    onSecondaryContainer = TerracottaContainer,
    tertiary = BrassLight,
    onTertiary = OnBrassDark,
    tertiaryContainer = BrassContainerDark,
    onTertiaryContainer = RoyalBrassContainer,
    background = NightCanvas,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLowest = Color(0xFF0B1215),
    surfaceContainerLow = Color(0xFF131D22),
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = Color(0xFF2A3B44),
    outline = NightOutline,
    outlineVariant = Color(0xFF28373F),
    error = Color(0xFFFF897D),
    onError = Color(0xFF690005)
)

val AtlasShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OLMapAtlasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Preserve intentional archival Ceylon cartography palette over generic wallpaper dynamic colors
    val colorScheme = if (darkTheme) DarkAtlasColorScheme else LightAtlasColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AtlasTypography,
        shapes = AtlasShapes,
        content = content
    )
}
