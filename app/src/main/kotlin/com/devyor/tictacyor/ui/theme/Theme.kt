package com.devyor.tictacyor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Retro arcade palette (always dark, CRT-style)
private val RetroColorScheme = darkColorScheme(
    primary = Color(0xFF00E5FF),
    onPrimary = Color(0xFF0B0B2B),
    primaryContainer = Color(0xFF00525C),
    onPrimaryContainer = Color(0xFFB5F6FF),
    secondary = Color(0xFFFFD93D),
    onSecondary = Color(0xFF0B0B2B),
    secondaryContainer = Color(0xFF5C4B00),
    onSecondaryContainer = Color(0xFFFFF0A8),
    tertiary = Color(0xFFFF4F9A),
    onTertiary = Color(0xFF0B0B2B),
    tertiaryContainer = Color(0xFF6B0F3A),
    onTertiaryContainer = Color(0xFFFFD0E4),
    error = Color(0xFFFF6B6B),
    background = Color(0xFF14123A),
    onBackground = Color(0xFFF2F0FF),
    surface = Color(0xFF14123A),
    onSurface = Color(0xFFF2F0FF),
    onSurfaceVariant = Color(0xFFB9B5E8),
    surfaceVariant = Color(0xFF2B2766),
    surfaceContainerLow = Color(0xFF1D1A52),
    surfaceContainerHigh = Color(0xFF26226A),
    outline = Color(0xFF8A85E0),
    outlineVariant = Color(0xFF5A55B8),
)

@Composable
fun TicTacYorTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RetroColorScheme,
        typography = Typography,
        content = content
    )
}
