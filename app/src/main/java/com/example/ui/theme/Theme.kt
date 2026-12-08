package com.example.ui.theme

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class HooshinaExtendedColors(
    val isDark: Boolean,
    val primary: Color,
    val primaryDark: Color,
    val primarySoft: Color,
    val buttonColor: Color,
    val buttonLip: Color,
    val optionSelectedBorder: Color,
    val optionSelectedLip: Color,
    val secondary: Color,
    val secondaryDark: Color,
    val success: Color,
    val successDark: Color,
    val successBg: Color,
    val error: Color,
    val errorDark: Color,
    val errorBg: Color,
    val streak: Color,
    val streakDark: Color,
    val streakBg: Color,
    val gold: Color,
    val goldDark: Color,
    val goldBg: Color,
    val cardBorder: Color,
    val mutedText: Color,
    val circuitTint: Color,
    val spectrumBrush: Brush,
    val softSpectrumBrush: Brush,
)

private val LightExtendedColors = HooshinaExtendedColors(
    isDark = false,
    primary = DarkRoyalBlue,
    primaryDark = DarkRoyalBlueDeep,
    primarySoft = SoftBlueContainerLight,
    buttonColor = DarkRoyalBlue,
    buttonLip = DarkRoyalBlueDeep,
    optionSelectedBorder = DarkRoyalBlue,
    optionSelectedLip = DarkRoyalBlueDeep,
    secondary = RobotCyan,
    secondaryDark = RobotCyanDark,
    success = SuccessGreen,
    successDark = SuccessGreenDark,
    successBg = SuccessGreenBgLight,
    error = ErrorRed,
    errorDark = ErrorRedDark,
    errorBg = ErrorRedBgLight,
    streak = StreakOrange,
    streakDark = StreakOrangeDark,
    streakBg = StreakOrangeLight,
    gold = XpGold,
    goldDark = XpGoldDark,
    goldBg = XpGoldLight,
    cardBorder = LightBorder,
    mutedText = LightOnSurfaceMuted,
    circuitTint = LogoViolet.copy(alpha = 0.08f),
    spectrumBrush = HooshinaSpectrumBrush,
    softSpectrumBrush = HooshinaSoftSpectrumLight,
)

private val DarkExtendedColors = HooshinaExtendedColors(
    isDark = true,
    primary = SkyBlueBright,
    primaryDark = DarkRoyalBlueDeep,
    primarySoft = DarkRoyalBlue.copy(alpha = 0.42f),
    buttonColor = DarkRoyalBlue,
    buttonLip = DarkRoyalBlueDeep,
    optionSelectedBorder = SkyBlueBright,
    optionSelectedLip = CobaltBlue,
    secondary = RobotCyanGlow,
    secondaryDark = RobotCyanDark,
    success = SuccessGreen,
    successDark = SuccessGreenDark,
    successBg = SuccessGreenBgDark,
    error = ErrorRed,
    errorDark = ErrorRedDark,
    errorBg = ErrorRedBgDark,
    streak = StreakOrange,
    streakDark = StreakOrangeDark,
    streakBg = StreakOrange.copy(alpha = 0.22f),
    gold = XpGold,
    goldDark = XpGoldDark,
    goldBg = XpGold.copy(alpha = 0.22f),
    cardBorder = DarkBorder,
    mutedText = DarkOnSurfaceMuted,
    circuitTint = RobotCyanGlow.copy(alpha = 0.12f),
    spectrumBrush = HooshinaSpectrumBrush,
    softSpectrumBrush = HooshinaSoftSpectrumDark,
)

val LocalHooshinaColors = staticCompositionLocalOf { LightExtendedColors }

private val HooshinaLightColorScheme = lightColorScheme(
    primary = DarkRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = SoftBlueContainerLight,
    onPrimaryContainer = DarkRoyalBlueDeep,
    secondary = RobotCyan,
    onSecondary = Color.White,
    secondaryContainer = CyanAccentLight,
    onSecondaryContainer = RobotCyanDark,
    tertiary = LogoViolet,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightBorder,
    error = ErrorRed,
    onError = Color.White,
)

private val HooshinaDarkColorScheme = darkColorScheme(
    primary = SkyBlueBright,
    onPrimary = Color(0xFF001A41),
    primaryContainer = DarkRoyalBlue,
    onPrimaryContainer = Color.White,
    secondary = RobotCyanGlow,
    onSecondary = Color(0xFF002026),
    secondaryContainer = RobotCyanDark,
    onSecondaryContainer = CyanAccentLight,
    tertiary = LogoVioletBright,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkBorder,
    error = ErrorRed,
    onError = Color.White,
)

val HooshinaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun HooshinaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) HooshinaDarkColorScheme else HooshinaLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalHooshinaColors provides extendedColors,
        LocalContentColor provides colorScheme.onBackground,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HooshinaTypography,
            shapes = HooshinaShapes,
            content = content,
        )
    }
}
