package com.example.dcam.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// The app is always dark: a camera UI must not be bright and must not change with system dynamic colour.
private val CinemaScheme = darkColorScheme(
    primary = Amber,
    onPrimary = Ink,
    secondary = Mist,
    onSecondary = Ink,
    tertiary = RecRed,
    background = Ink,
    onBackground = Bone,
    surface = Charcoal,
    onSurface = Bone,
    surfaceVariant = Graphite,
    onSurfaceVariant = Mist,
    outline = Steel,
    error = RecRed,
)

@Composable
fun DCAMTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CinemaScheme, typography = Typography, content = content)
}
