package com.primemusic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PrimeDarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = OnPrimary,
    secondary = PrimaryVariant,
    onSecondary = OnPrimary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = MutedText,
    outline = Outline,
    error = Error,
    onError = OnPrimary
)

@Composable
fun PrimeMusicTheme(
    content: @Composable () -> Unit
) {
    // PrimeMusic is always dark theme (Phase 1 design decision)
    MaterialTheme(
        colorScheme = PrimeDarkColorScheme,
        typography = PrimeTypography,
        content = content
    )
}
