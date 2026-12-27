package com.adonis.activityweatherforecast.presentation.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized spacing tokens following a 4dp grid system.
 * Use these instead of hardcoding dp values in Composables.
 */
object Dimensions {
    // Spacing
    val XXSmall = 2.dp
    val XSmall = 4.dp
    val Small = 8.dp
    val Medium = 16.dp
    val Large = 24.dp
    val XLarge = 32.dp
    val XXLarge = 48.dp

    // Component sizes
    val IconSmall = 16.dp
    val IconMedium = 24.dp
    val IconLarge = 32.dp
    val IconXLarge = 48.dp

    // Touch targets (accessibility minimum)
    val TouchTarget = 48.dp

    // Card
    val CardCornerRadius = 12.dp
    val CardElevation = 2.dp

    // Progress bar
    val ProgressBarHeight = 8.dp
    val ProgressBarCornerRadius = 4.dp

    // Border
    val BorderWidth = 1.dp
}

/**
 * Centralized font size tokens.
 */
object FontSize {
    val XXSmall = 10.sp
    val XSmall = 12.sp
    val Small = 14.sp
    val Medium = 16.sp
    val Large = 18.sp
    val XLarge = 20.sp
    val XXLarge = 24.sp
    val Title = 28.sp
    val Headline = 32.dp
}
