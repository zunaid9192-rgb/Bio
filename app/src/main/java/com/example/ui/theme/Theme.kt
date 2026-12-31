package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class BioExtraColors(
    val isDark: Boolean = true,
    val liteMode: Boolean = false,
    val glassSurface: Color = Color(0xCC0D282F),
    val glassBorder: Color = BioGlassBorderDark,
    val cyan: Color = BioCyanPulse,
    val amber: Color = BioAtpAmber,
    val crimson: Color = BioCellCrimson,
    val violet: Color = BioVioletDna,
    val glowPrimary: Color = Color(0x4000E5A0),
    val glowCyan: Color = Color(0x3300D4FF),
    val cardSubtle: Color = Color(0xFF0A2025)
)

val LocalBioColors = staticCompositionLocalOf { BioExtraColors() }

private val DarkBioColorScheme = darkColorScheme(
    primary = BioNeonEmerald,
    onPrimary = Color(0xFF022117),
    primaryContainer = Color(0xFF064232),
    onPrimaryContainer = Color(0xFFB3FFE4),
    secondary = BioCyanPulse,
    onSecondary = Color(0xFF002029),
    secondaryContainer = Color(0xFF073B4A),
    onSecondaryContainer = Color(0xFFBDEFFF),
    tertiary = BioAtpAmber,
    onTertiary = Color(0xFF2B1800),
    tertiaryContainer = Color(0xFF472B00),
    onTertiaryContainer = Color(0xFFFFE0B0),
    background = BioVoidDark,
    onBackground = BioInkLight,
    surface = BioDeepTeal,
    onSurface = BioInkLight,
    surfaceVariant = BioSurfaceDark,
    onSurfaceVariant = BioInkMutedDark,
    surfaceContainer = BioSurfaceDark,
    surfaceContainerHigh = BioSurfaceElevatedDark,
    error = BioCellCrimson,
    onError = Color(0xFF2D000D),
    outline = Color(0xFF1F4E54)
)

private val LightDaylightColorScheme = lightColorScheme(
    primary = DayEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFF4E6),
    onPrimaryContainer = Color(0xFF003824),
    secondary = DayCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2F0F8),
    onSecondaryContainer = Color(0xFF003546),
    tertiary = DayAmber,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE8C6),
    onTertiaryContainer = Color(0xFF3E2200),
    background = DayCanvas,
    onBackground = DayInk,
    surface = DaySurface,
    onSurface = DayInk,
    surfaceVariant = DaySurfaceVariant,
    onSurfaceVariant = DayInkMuted,
    surfaceContainer = Color(0xFFEAF6F1),
    surfaceContainerHigh = Color(0xFFE0F1EA),
    error = DayCrimson,
    onError = Color.White,
    outline = Color(0xFFB8D8CE)
)

val BioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BioBeansTheme(
    darkTheme: Boolean = true,
    liteMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkBioColorScheme else LightDaylightColorScheme
    val extras = if (darkTheme) {
        BioExtraColors(
            isDark = true,
            liteMode = liteMode,
            glassSurface = if (liteMode) BioSurfaceDark else Color(0xD90B242B),
            glassBorder = BioGlassBorderDark,
            cyan = BioCyanPulse,
            amber = BioAtpAmber,
            crimson = BioCellCrimson,
            violet = BioVioletDna,
            glowPrimary = if (liteMode) Color.Transparent else Color(0x3800E5A0),
            glowCyan = if (liteMode) Color.Transparent else Color(0x2B00D4FF),
            cardSubtle = BioSurfaceDark
        )
    } else {
        BioExtraColors(
            isDark = false,
            liteMode = liteMode,
            glassSurface = if (liteMode) DaySurface else Color(0xEBFFFFFF),
            glassBorder = DayGlassBorder,
            cyan = DayCyan,
            amber = DayAmber,
            crimson = DayCrimson,
            violet = DayViolet,
            glowPrimary = if (liteMode) Color.Transparent else Color(0x18007A55),
            glowCyan = if (liteMode) Color.Transparent else Color(0x14006D8F),
            cardSubtle = Color(0xFFF0F9F5)
        )
    }

    CompositionLocalProvider(LocalBioColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BioTypography,
            shapes = BioShapes,
            content = content
        )
    }
}
