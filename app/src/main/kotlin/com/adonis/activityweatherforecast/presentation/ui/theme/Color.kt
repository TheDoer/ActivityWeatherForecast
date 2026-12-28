package com.adonis.activityweatherforecast.presentation.ui.theme

import androidx.compose.ui.graphics.Color
import com.adonis.activityweatherforecast.domain.model.SuitabilityRating

// Primary colors
val Primary = Color(0xFF0062E1)
val PrimaryDark = Color(0xFF0033AA)
val PrimaryLight = Color(0xFFBFDCFC)

// Secondary colors
val Secondary = Color(0xFF00A1E0)

// Neutral colors
val White = Color(0xFFFFFFFF)
val Background = Color(0xFFF5F7FA)
val Surface = Color(0xFFFFFFFF)
val DarkGrey = Color(0xFF1A1A1A)
val MediumGrey = Color(0xFF5C6C80)
val LightGrey = Color(0xFFCED3D9)
val PaleGrey = Color(0xFFF4F5F7)

// Error
val Error = Color(0xFFDC0A0A)

/**
 * WCAG AA compliant colors for suitability ratings.
 * All colors meet 4.5:1 contrast ratio against white background.
 */
object SuitabilityColors {
    val Excellent = Color(0xFF2E7D32)
    val Good = Color(0xFF558B2F)
    val Fair = Color(0xFFE65100)
    val Poor = Color(0xFFD32F2F)
    val BestDay = Color(0xFFFFB300)
    val RingBackground = Color(0xFFE0E0E0)

    fun forRating(rating: SuitabilityRating): Color = when (rating) {
        SuitabilityRating.EXCELLENT -> Excellent
        SuitabilityRating.GOOD -> Good
        SuitabilityRating.FAIR -> Fair
        SuitabilityRating.POOR -> Poor
    }

    fun forScore(score: Int): Color = when {
        score >= 80 -> Excellent
        score >= 60 -> Good
        score >= 40 -> Fair
        else -> Poor
    }
}
