package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Dark Blue Button Palette (harmonized with Hooshina Robot Logo)
val DarkRoyalBlue = Color(0xFF1E3A8A)
val DarkRoyalBlueDeep = Color(0xFF172554)
val CobaltBlue = Color(0xFF1D4ED8)
val SkyBlueBright = Color(0xFF60A5FA)
val SoftBlueContainerLight = Color(0xFFDBEAFE)
val SoftBlueContainerDark = Color(0xFF1E3A8A)

// Cheerful Logo-Aligned Accents
val LogoViolet = Color(0xFF6E31F0)
val LogoVioletBright = Color(0xFF8B5CF6)
val RobotCyan = Color(0xFF06B6D4)
val RobotCyanGlow = Color(0xFF22D3EE)
val RobotCyanDark = Color(0xFF0E7490)
val PlayfulCoral = Color(0xFFEC4899)

// Glossy Dark Blue Button & Cheerful Logo Brushes
val DarkBlueButtonBrush = Brush.linearGradient(
    colors = listOf(CobaltBlue, DarkRoyalBlue)
)

val HooshinaSpectrumBrush = Brush.linearGradient(
    colors = listOf(RobotCyanGlow, LogoViolet, DarkRoyalBlue)
)

val HooshinaSoftSpectrumLight = Brush.linearGradient(
    colors = listOf(Color(0xFFE0F2FE), Color(0xFFEDE9FE), Color(0xFFDBEAFE))
)

val HooshinaSoftSpectrumDark = Brush.linearGradient(
    colors = listOf(
        Color(0xFF1E3A8A).copy(alpha = 0.65f),
        Color(0xFF4C1D95).copy(alpha = 0.50f),
        Color(0xFF0E7490).copy(alpha = 0.45f),
    )
)

// Semantic aliases
val ElectricViolet = LogoViolet
val ElectricVioletDark = DarkRoyalBlueDeep
val ElectricVioletLight = SoftBlueContainerLight
val ElectricVioletSoft = LogoVioletBright

val CyanAccent = RobotCyan
val CyanAccentDark = RobotCyanDark
val CyanAccentLight = Color(0xFFCFFAFE)

val SuccessGreen = Color(0xFF22C55E)
val SuccessGreenDark = Color(0xFF15803D)
val SuccessGreenBgLight = Color(0xFFDCFCE7)
val SuccessGreenBgDark = Color(0xFF052E16)

val ErrorRed = Color(0xFFEF4444)
val ErrorRedDark = Color(0xFFB91C1C)
val ErrorRedBgLight = Color(0xFFFEE2E2)
val ErrorRedBgDark = Color(0xFF450A0A)

val StreakOrange = Color(0xFFF97316)
val StreakOrangeDark = Color(0xFFC2410C)
val StreakOrangeLight = Color(0xFFFFEDD5)

val XpGold = Color(0xFFFACC15)
val XpGoldDark = Color(0xFFCA8A04)
val XpGoldLight = Color(0xFFFEF9C3)

// Theme 1: Pure White (تم سفید)
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFF8FAFC)
val LightSurfaceVariant = Color(0xFFEFF6FF)
val LightBorder = Color(0xFFCBD5E1)
val LightOnBackground = Color(0xFF0F172A)
val LightOnSurfaceMuted = Color(0xFF475569)

// Theme 2: Deep Black (تم سیاه)
val DarkBackground = Color(0xFF000000)
val DarkSurface = Color(0xFF0D111A)
val DarkSurfaceVariant = Color(0xFF161E2E)
val DarkBorder = Color(0xFF273449)
val DarkOnBackground = Color(0xFFF8FAFC)
val DarkOnSurfaceMuted = Color(0xFF94A3B8)
