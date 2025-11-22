package com.kitchenwise.fridgebuddy.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kitchenwise.fridgebuddy.R

// Font family that uses the Roboto assets defined in res/font.
val RobotoFontFamily = FontFamily(
    // Regular weight font used for body content.
    Font(resId = R.font.roboto_regular, weight = FontWeight.Normal),
    // Medium weight font used for emphasised text and titles.
    Font(resId = R.font.roboto_medium, weight = FontWeight.Medium)
)

// Application wide typography configuration for Material 3.
val AppTypography = Typography(
    // Large body text used for most content paragraphs.
    bodyLarge = TextStyle(
        fontFamily = RobotoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    // Medium body text used for secondary descriptions and metadata.
    bodyMedium = TextStyle(
        fontFamily = RobotoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    // Large title style used for prominent titles such as screen headers.
    titleLarge = TextStyle(
        fontFamily = RobotoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    // Medium label style used for buttons and small action labels.
    labelMedium = TextStyle(
        fontFamily = RobotoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    // Small label style used for chips and helper text.
    labelSmall = TextStyle(
        fontFamily = RobotoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)