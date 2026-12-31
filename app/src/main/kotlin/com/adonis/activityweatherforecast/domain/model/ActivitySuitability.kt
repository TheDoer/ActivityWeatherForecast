package com.adonis.activityweatherforecast.domain.model

data class ActivitySuitability(
    val activityType: ActivityType,
    val score: Int,
    val factors: List<FactorScore> = emptyList(),
    val reason: SuitabilityReason = SuitabilityReason.defaultFor(activityType),
) {
    init {
        require(score in 0..100) { "Score must be between 0 and 100, was $score" }
        require(factors.isEmpty() || factors.sumOf { it.points } == score) {
            "Factor points must sum to score, was ${factors.sumOf { it.points }} for score $score"
        }
    }

    val rating: SuitabilityRating
        get() = SuitabilityRating.fromScore(score)

    val normalizedScore: Float
        get() = score / 100f
}
