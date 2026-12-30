package com.adonis.activityweatherforecast.presentation.ui.theme

import androidx.compose.ui.graphics.Color
import com.adonis.activityweatherforecast.domain.model.SuitabilityRating

val Primary = Color(0xFF222222)
val PrimaryLight = Color(0xFFF7F7F7)

val Accent = Color(0xFF0062E1)

val White = Color(0xFFFFFFFF)
val Background = Color(0xFFFFFFFF)
val Surface = Color(0xFFFFFFFF)
val SurfaceElevated = Color(0xFFFAFAFA)
val DarkGrey = Color(0xFF222222)
val MediumGrey = Color(0xFF717171)
val LightGrey = Color(0xFFDDDDDD)
val PaleGrey = Color(0xFFF7F7F7)
val BorderGrey = Color(0xFFEBEBEB)

val Error = Color(0xFFE53935)

val SnowTileBackground = Color(0xFFF5F9FC)
val SnowTileIcon = Color(0xFF5C9ABF)
val TempTileBackground = Color(0xFFFDF8F4)
val TempTileIcon = Color(0xFFBF8A5C)
val WindTileBackground = Color(0xFFF5FAF6)
val WindTileIcon = Color(0xFF6B9B7A)
val RainTileBackground = Color(0xFFF5F8FC)
val RainTileIcon = Color(0xFF5C85BF)
val UvTileBackground = Color(0xFFFCFAF5)
val UvTileIcon = Color(0xFFBFA85C)
val CloudTileBackground = Color(0xFFF7F7F7)
val CloudTileIcon = Color(0xFF8E8E8E)

val PositiveFactorBackground = Color(0xFFF0F7F1)
val NegativeFactorBackground = Color(0xFFFDF5F5)

object SuitabilityColors {
    val Excellent = Color(0xFF008A05)
    val Good = Color(0xFF4A9B4F)
    val Fair = Color(0xFFC47D0A)
    val Poor = Color(0xFFCF4A4A)
    val BestDay = Color(0xFFE8B341)
    val RingBackground = Color(0xFFEEEEEE)

    val ExcellentGradient = listOf(Color(0xFF008A05), Color(0xFF2DA033))
    val GoodGradient = listOf(Color(0xFF4A9B4F), Color(0xFF6DB072))
    val FairGradient = listOf(Color(0xFFC47D0A), Color(0xFFD9962E))
    val PoorGradient = listOf(Color(0xFFCF4A4A), Color(0xFFDE6B6B))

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
