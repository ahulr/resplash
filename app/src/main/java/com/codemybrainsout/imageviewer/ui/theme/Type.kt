package com.codemybrainsout.imageviewer.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.codemybrainsout.imageviewer.R

val RobotoLight = FontFamily(Font(R.font.roboto_light))

private fun appTextStyle(fontSize: TextUnit) = TextStyle(
    fontFamily = RobotoLight,
    fontWeight = FontWeight.Light,
    fontSize = fontSize
)

val AppTypography = Typography(
    displayLarge = appTextStyle(57.sp),
    displayMedium = appTextStyle(45.sp),
    displaySmall = appTextStyle(36.sp),
    headlineLarge = appTextStyle(32.sp),
    headlineMedium = appTextStyle(28.sp),
    headlineSmall = appTextStyle(22.sp),
    titleLarge = appTextStyle(18.sp),
    titleMedium = appTextStyle(16.sp),
    titleSmall = appTextStyle(14.sp),
    bodyLarge = appTextStyle(16.sp),
    bodyMedium = appTextStyle(14.sp),
    bodySmall = appTextStyle(12.sp),
    labelLarge = appTextStyle(14.sp),
    labelMedium = appTextStyle(12.sp),
    labelSmall = appTextStyle(11.sp)
)