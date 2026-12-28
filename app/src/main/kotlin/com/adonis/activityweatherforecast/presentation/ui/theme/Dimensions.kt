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
    val Medium = 12.dp
    val Default = 16.dp
    val Large = 20.dp
    val XLarge = 24.dp
    val XXLarge = 32.dp

    // Component sizes
    val IconSmall = 20.dp
    val IconMedium = 24.dp
    val IconLarge = 32.dp
    val IconXLarge = 48.dp
    val IconXXLarge = 64.dp

    // Touch targets (accessibility minimum)
    val TouchTarget = 48.dp

    // Card
    val CardCornerRadius = 16.dp
    val CardCornerRadiusLarge = 20.dp
    val CardElevation = 2.dp
    val CardElevationMedium = 4.dp
    val CardPadding = 16.dp
    val CardPaddingLarge = 20.dp
    val CardPaddingXLarge = 24.dp

    // Suitability Badge
    val BadgeSizeMedium = 48.dp
    val BadgeSizeLarge = 56.dp

    // Progress bar
    val ProgressBarHeight = 8.dp
    val ProgressBarCornerRadius = 4.dp

    // Border / Stroke
    val BorderWidth = 1.dp
    val StrokeWidth = 2.dp

    // Chip
    val ChipSpacing = 6.dp
    val ChipHeight = 40.dp

    // Fade edge (scroll indicator)
    val FadeEdgeWidth = 32.dp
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
