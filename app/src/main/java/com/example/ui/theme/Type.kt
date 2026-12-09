package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
    Font(R.font.vazirmatn_black, FontWeight.Black),
)

private fun ts(weight: FontWeight, size: Int, line: Int) = TextStyle(
    fontFamily = VazirmatnFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
)

val HooshinaTypography = Typography(
    displayLarge = ts(FontWeight.Black, 42, 52),
    displayMedium = ts(FontWeight.Black, 36, 46),
    headlineLarge = ts(FontWeight.Black, 32, 42),
    headlineMedium = ts(FontWeight.ExtraBold, 28, 38),
    headlineSmall = ts(FontWeight.ExtraBold, 24, 32),
    titleLarge = ts(FontWeight.ExtraBold, 22, 30),
    titleMedium = ts(FontWeight.Bold, 19, 28),
    titleSmall = ts(FontWeight.Bold, 17, 25),
    bodyLarge = ts(FontWeight.SemiBold, 18, 30),
    bodyMedium = ts(FontWeight.Medium, 16, 26),
    bodySmall = ts(FontWeight.Medium, 14, 22),
    labelLarge = ts(FontWeight.ExtraBold, 17, 22),
    labelMedium = ts(FontWeight.Bold, 14, 18),
    labelSmall = ts(FontWeight.Bold, 12, 16),
)
