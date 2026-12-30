package com.adonis.activityweatherforecast.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = DarkGrey,
    onPrimary = White,
    primaryContainer = PaleGrey,
    onPrimaryContainer = DarkGrey,
    secondary = Accent,
    onSecondary = White,
    secondaryContainer = PaleGrey,
    onSecondaryContainer = DarkGrey,
    background = Background,
    onBackground = DarkGrey,
    surface = Surface,
    onSurface = DarkGrey,
    surfaceVariant = PaleGrey,
    onSurfaceVariant = MediumGrey,
    error = Error,
    onError = White,
    outline = BorderGrey,
    outlineVariant = PaleGrey
)

@Composable
fun ActivityWeatherForecastTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
