package com.devyor.tictacyor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Retro 8-bit / 16-bit nocturnal arcade cabinet scheme (always dark, CRT-style)
private val RetroArcadeColorScheme = darkColorScheme(
    primary = ArcadeColors.Primary,
    onPrimary = ArcadeColors.OnPrimary,
    primaryContainer = ArcadeColors.PrimaryContainer,
    onPrimaryContainer = ArcadeColors.OnPrimaryContainer,
    secondary = ArcadeColors.Secondary,
    onSecondary = ArcadeColors.OnSecondary,
    secondaryContainer = ArcadeColors.SecondaryContainer,
    onSecondaryContainer = ArcadeColors.OnSecondaryContainer,
    tertiary = ArcadeColors.Tertiary,
    onTertiary = ArcadeColors.OnTertiary,
    tertiaryContainer = ArcadeColors.TertiaryContainer,
    onTertiaryContainer = ArcadeColors.OnTertiaryContainer,
    error = ArcadeColors.Error,
    onError = ArcadeColors.OnError,
    background = ArcadeColors.Background,
    onBackground = ArcadeColors.OnBackground,
    surface = ArcadeColors.Surface,
    onSurface = ArcadeColors.OnSurface,
    onSurfaceVariant = ArcadeColors.OnSurfaceVariant,
    surfaceVariant = ArcadeColors.SurfaceContainerHigh,
    surfaceContainerLowest = ArcadeColors.SurfaceContainerLowest,
    surfaceContainerLow = ArcadeColors.SurfaceContainerLow,
    surfaceContainer = ArcadeColors.SurfaceContainer,
    surfaceContainerHigh = ArcadeColors.SurfaceContainerHigh,
    surfaceContainerHighest = ArcadeColors.SurfaceContainerHighest,
    outline = ArcadeColors.Outline,
    outlineVariant = ArcadeColors.OutlineVariant,
)

@Composable
fun TicTacYorTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RetroArcadeColorScheme,
        typography = Typography,
        content = content,
    )
}
