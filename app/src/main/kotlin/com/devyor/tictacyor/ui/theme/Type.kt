package com.devyor.tictacyor.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.devyor.tictacyor.R

val PixelFont = FontFamily(Font(R.font.press_start_2p))

private fun px(size: Int, line: Int) =
  TextStyle(fontFamily = PixelFont, fontSize = size.sp, lineHeight = line.sp, letterSpacing = 0.sp)

val Typography =
  Typography(
    displayLarge = px(32, 44), displayMedium = px(28, 40), displaySmall = px(24, 34),
    headlineLarge = px(22, 32), headlineMedium = px(18, 28), headlineSmall = px(16, 24),
    titleLarge = px(14, 22), titleMedium = px(12, 20), titleSmall = px(10, 18),
    bodyLarge = px(11, 20), bodyMedium = px(10, 18), bodySmall = px(8, 14),
    labelLarge = px(10, 16), labelMedium = px(8, 14), labelSmall = px(7, 12),
  )
