package com.adonis.activityweatherforecast.domain.model

/**
 * Represents the suitability score for a specific activity on a specific day.
 */
data class ActivitySuitability(
    val activityType: ActivityType,
    val score: Int,
) {
    init {
        require(score in 0..100) { "Score must be between 0 and 100, was $score" }
    }

    val rating: SuitabilityRating
        get() = SuitabilityRating.fromScore(score)

    /**
     * Returns the score as a normalized float (0.0 to 1.0) for progress indicators.
     */
    val normalizedScore: Float
        get() = score / 100f
}
