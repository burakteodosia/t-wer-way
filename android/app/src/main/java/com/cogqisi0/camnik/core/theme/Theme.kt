package com.cogqisi0.camnik.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SkylineColors = darkColorScheme(
    primary = Violet600,
    onPrimary = TextPrimary,
    primaryContainer = Violet700,
    onPrimaryContainer = TextPrimary,
    secondary = CraneAmber,
    onSecondary = Graphite900,
    secondaryContainer = Graphite600,
    onSecondaryContainer = CraneAmber,
    tertiary = Violet300,
    onTertiary = Graphite900,
    background = Graphite900,
    onBackground = TextPrimary,
    surface = Graphite800,
    onSurface = TextPrimary,
    surfaceVariant = Graphite700,
    onSurfaceVariant = TextSecondary,
    outline = TextTertiary,
    error = EmberRed,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkylineColors,
        typography = AppTypography,
        content = content
    )
}
