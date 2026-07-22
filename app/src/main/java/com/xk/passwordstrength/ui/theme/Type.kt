package com.xk.passwordstrength.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Use device default sans-serif for body and a monospace family for numeric / password analysis.
val XKMonoFamily = FontFamily.Monospace

val XKDisplayFamily = FontFamily.Default

val XKTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        color = XKTextPrimary
    ),
    displayMedium = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = XKTextPrimary
    ),
    headlineLarge = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = XKTextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = XKTextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = XKTextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = XKTextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = XKTextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = XKTextSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = XKTextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = XKTextPrimary
    ),
    labelMedium = TextStyle(
        fontFamily = XKDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = XKTextSecondary
    )
)

// Monospace style for numeric displays (entropy bits, score, crack times)
val XKMonoStyle = TextStyle(
    fontFamily = XKMonoFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    color = XKTextPrimary
)
