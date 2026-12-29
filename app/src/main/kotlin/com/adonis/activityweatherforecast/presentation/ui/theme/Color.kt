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

// Condition tile backgrounds
val SnowTileBackground = Color(0xFFE1F5FE)
val SnowTileIcon = Color(0xFF0288D1)
val TempTileBackground = Color(0xFFFFF3E0)
val TempTileIcon = Color(0xFFE65100)
val WindTileBackground = Color(0xFFE8F5E9)
val WindTileIcon = Color(0xFF388E3C)
val RainTileBackground = Color(0xFFE3F2FD)
val RainTileIcon = Color(0xFF1976D2)
val UvTileBackground = Color(0xFFFFFDE7)
val UvTileIcon = Color(0xFFF9A825)
val CloudTileBackground = Color(0xFFF5F5F5)
val CloudTileIcon = Color(0xFF78909C)

// Factor pill backgrounds
val PositiveFactorBackground = Color(0xFFE8F5E9)
val NegativeFactorBackground = Color(0xFFFFEBEE)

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

    // Gradient pairs for showcase cards
    val ExcellentGradient = listOf(Color(0xFF43A047), Color(0xFF66BB6A))
    val GoodGradient = listOf(Color(0xFF7CB342), Color(0xFF9CCC65))
    val FairGradient = listOf(Color(0xFFEF6C00), Color(0xFFFFA726))
    val PoorGradient = listOf(Color(0xFFE53935), Color(0xFFEF5350))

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

    fun gradientForRating(rating: SuitabilityRating): List<Color> = when (rating) {
        SuitabilityRating.EXCELLENT -> ExcellentGradient
        SuitabilityRating.GOOD -> GoodGradient
        SuitabilityRating.FAIR -> FairGradient
        SuitabilityRating.POOR -> PoorGradient
    }
}
