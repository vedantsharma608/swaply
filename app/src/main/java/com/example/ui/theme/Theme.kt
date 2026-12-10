package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SwaplyLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = OffWhite,
    primaryContainer = SageGreenMuted,
    onPrimaryContainer = ForestGreenDark,
    secondary = SageGreen,
    onSecondary = Charcoal,
    secondaryContainer = WarmSand,
    onSecondaryContainer = Charcoal,
    tertiary = AccentOrange,
    onTertiary = Charcoal,
    tertiaryContainer = AccentOrangeSoft,
    onTertiaryContainer = Charcoal,
    background = WarmCream,
    onBackground = Charcoal,
    surface = OffWhite,
    onSurface = Charcoal,
    surfaceVariant = WarmSand,
    onSurfaceVariant = CharcoalMuted,
    surfaceContainerLowest = OffWhite,
    surfaceContainerLow = WarmCream,
    surfaceContainer = WarmSand,
    surfaceContainerHigh = Color(0xFFE7E0D0),
    outline = SoftOutline,
    outlineVariant = Color(0xFFE5DFD2),
    error = ErrorRed,
    onError = OffWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFF6B1818)
)

@Composable
fun SwaplyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SwaplyLightColorScheme,
        typography = SwaplyTypography,
        shapes = SwaplyShapes,
        content = content
    )
}
