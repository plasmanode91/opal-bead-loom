package com.Wagvake1.Gusqet.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LoomColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = TextPrimary,
    primaryContainer = BgViolet,
    onPrimaryContainer = TextPrimary,
    secondary = AccentSecondary,
    onSecondary = BgDeep,
    tertiary = BeadTeal,
    onTertiary = BgDeep,
    background = BgBase,
    onBackground = TextPrimary,
    surface = SurfaceBase,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = FlawRed,
    onError = BgDeep,
    outline = TextMuted,
    outlineVariant = SurfaceRaised
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LoomColorScheme,
        typography = AppTypography,
        content = content
    )
}
