package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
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

enum class ThemePreference {
    DARK, LIGHT, SYSTEM
}

@Immutable
data class QuantIQPalette(
    val isDark: Boolean,
    val electricBlue: Color,
    val cyberBlue: Color,
    val neonViolet: Color,
    val luminousPurple: Color,
    val emerald: Color,
    val amber: Color,
    val coral: Color,
    val streak: Color,
    val cardSurface: Color,
    val cardSurfaceElevated: Color,
    val cardBorder: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color
)

private val DarkQuantIQPalette = QuantIQPalette(
    isDark = true,
    electricBlue = ElectricBlue,
    cyberBlue = CyberBlue,
    neonViolet = NeonViolet,
    luminousPurple = LuminousPurple,
    emerald = EmeraldSuccess,
    amber = AmberGold,
    coral = CoralError,
    streak = RoseStreak,
    cardSurface = SpaceCard,
    cardSurfaceElevated = SpaceCardElevated,
    cardBorder = GlassBorder,
    heroGradientStart = Color(0xEB0E1638),
    heroGradientEnd = Color(0xE0251454)
)

private val LightQuantIQPalette = QuantIQPalette(
    isDark = false,
    electricBlue = LightPrimary,
    cyberBlue = LightCyberBlue,
    neonViolet = LightSecondary,
    luminousPurple = LightLuminousPurple,
    emerald = LightEmerald,
    amber = LightAmber,
    coral = LightCoral,
    streak = LightStreak,
    cardSurface = LightSurface,
    cardSurfaceElevated = LightSurfaceVariant,
    cardBorder = LightBorder,
    heroGradientStart = Color(0xF2101B47),
    heroGradientEnd = Color(0xEB31196E)
)

val LocalQuantIQColors = staticCompositionLocalOf { DarkQuantIQPalette }

val MaterialTheme.quantColors: QuantIQPalette
    @Composable
    get() = LocalQuantIQColors.current

private val QuantIQDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = DeepNavy,
    primaryContainer = DeepBlueContainer,
    onPrimaryContainer = TextWhite,
    secondary = NeonViolet,
    onSecondary = DeepNavy,
    secondaryContainer = DeepVioletContainer,
    onSecondaryContainer = TextWhite,
    tertiary = AmberGold,
    onTertiary = DeepNavy,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Color(0xFFFDE68A),
    background = DeepNavy,
    onBackground = TextWhite,
    surface = SpaceCard,
    onSurface = TextWhite,
    surfaceVariant = SpaceCardElevated,
    onSurfaceVariant = TextSlate,
    surfaceContainerHigh = SpaceCardHighlight,
    outline = GlassBorder,
    outlineVariant = Color(0x4464748B),
    error = CoralError,
    onError = DeepNavy,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFFFECDD3)
)

private val QuantIQLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF3B0764),
    tertiary = LightAmber,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerHigh = LightSurfaceHighlight,
    outline = LightBorder,
    outlineVariant = Color(0x5594A3B8),
    error = LightCoral,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val QuantIQShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun QuantIQTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) QuantIQDarkColorScheme else QuantIQLightColorScheme
    val palette = if (useDark) DarkQuantIQPalette else LightQuantIQPalette

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuantIQTypography,
        shapes = QuantIQShapes
    ) {
        CompositionLocalProvider(
            LocalQuantIQColors provides palette,
            LocalContentColor provides colorScheme.onBackground,
            content = content
        )
    }
}
