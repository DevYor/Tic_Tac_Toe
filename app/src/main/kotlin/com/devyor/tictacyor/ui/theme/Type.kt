package com.devyor.tictacyor.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.devyor.tictacyor.R

val PixelFont = FontFamily(Font(R.font.press_start_2p))

private fun px(size: Int, line: Int, spacing: Float = 0.25f) =
    TextStyle(
        fontFamily = PixelFont,
        fontWeight = FontWeight.Normal,
        fontSize = size.sp,
        lineHeight = line.sp,
        letterSpacing = spacing.sp,
    )

val Typography =
    Typography(
        displayLarge = px(32, 42, 1f),
        displayMedium = px(22, 30, 1f),
        displaySmall = px(20, 28, 0.5f),
        headlineLarge = px(20, 28, 0.5f),
        headlineMedium = px(16, 24, 0.5f),
        headlineSmall = px(14, 22, 0.5f),
        titleLarge = px(14, 20, 0.5f),
        titleMedium = px(12, 18, 0.5f),
        titleSmall = px(11, 16, 0.25f),
        bodyLarge = px(11, 18, 0.25f),
        bodyMedium = px(10, 16, 0.25f),
        bodySmall = px(9, 14, 0.25f),
        labelLarge = px(12, 18, 0.5f),
        labelMedium = px(10, 15, 0.25f),
        labelSmall = px(9, 14, 0.25f),
    )
