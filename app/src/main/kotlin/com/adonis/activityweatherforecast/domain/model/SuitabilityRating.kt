package com.adonis.activityweatherforecast.domain.model

import androidx.annotation.StringRes
import com.adonis.activityweatherforecast.R

/**
 * Suitability rating labels for activity scores.
 *
 * Score ranges:
 * - EXCELLENT: 80-100
 * - GOOD: 60-79
 * - FAIR: 40-59
 * - POOR: 0-39
 */
enum class SuitabilityRating(
    @StringRes val labelResId: Int,
    val minScore: Int,
    val maxScore: Int,
) {
    EXCELLENT(
        labelResId = R.string.rating_excellent,
        minScore = 80,
        maxScore = 100,
    ),
    GOOD(
        labelResId = R.string.rating_good,
        minScore = 60,
        maxScore = 79,
    ),
    FAIR(
        labelResId = R.string.rating_fair,
        minScore = 40,
        maxScore = 59,
    ),
    POOR(
        labelResId = R.string.rating_poor,
        minScore = 0,
        maxScore = 39,
    );

    companion object {
        /**
         * Returns the appropriate rating for a given score (0-100).
         */
        fun fromScore(score: Int): SuitabilityRating {
            return when {
                score >= EXCELLENT.minScore -> EXCELLENT
                score >= GOOD.minScore -> GOOD
                score >= FAIR.minScore -> FAIR
                else -> POOR
            }
        }
    }
}
