package com.adonis.activityweatherforecast.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = White,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = PrimaryDark,
    secondary = Secondary,
    onSecondary = White,
    background = Background,
    onBackground = DarkGrey,
    surface = Surface,
    onSurface = DarkGrey,
    surfaceVariant = PaleGrey,
    onSurfaceVariant = MediumGrey,
    error = Error,
    onError = White,
    outline = LightGrey,
    outlineVariant = PaleGrey
)

@Composable
fun ActivityWeatherForecastTheme(
    content: @Composable () -> Unit
) {
    // Lock to light theme as per assumptions (dark mode out of scope)
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
