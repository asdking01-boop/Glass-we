package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GlassifyDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueSoft,
    onPrimaryContainer = TextPrimaryDark,
    secondary = WarmGoldBadge,
    onSecondary = ObsidianBlack,
    tertiary = MintEmerald,
    background = ObsidianBlack,
    onBackground = TextPrimaryDark,
    surface = GlassSurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = GlassCardBaseDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color(0x33FFFFFF),
    outlineVariant = Color(0x18FFFFFF)
)

private val GlassifyLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = TextPrimaryLight,
    secondary = WarmGoldBadge,
    onSecondary = TextPrimaryLight,
    tertiary = MintEmerald,
    background = FrostCanvasLight,
    onBackground = TextPrimaryLight,
    surface = FrostSurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = GlassCardBaseLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0x28000000),
    outlineVariant = Color(0x14000000)
)

@Composable
fun GlassifyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GlassifyDarkColorScheme else GlassifyLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = GlassifyTypography,
        content = content
    )
}
