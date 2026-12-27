package com.adonis.activityweatherforecast.domain.model

import kotlinx.datetime.LocalDate

/**
 * Represents weather data and activity suitability for a single day.
 */
data class DailyWeather(
    val date: LocalDate,
    val temperatureMax: Double,
    val temperatureMin: Double,
    val precipitationProbability: Int,
    val precipitationSum: Double,
    val windSpeedMax: Double,
    val uvIndexMax: Double,
    val cloudCoverAvg: Int,
    val snowfallSum: Double,
    val weatherCode: Int,
    val suitabilityScores: Map<ActivityType, ActivitySuitability>,
) {
    /**
     * Returns the average temperature for the day.
     */
    val temperatureAvg: Double
        get() = (temperatureMax + temperatureMin) / 2

    /**
     * Returns the suitability for a specific activity.
     */
    fun getSuitability(activityType: ActivityType): ActivitySuitability {
        return suitabilityScores[activityType]
            ?: ActivitySuitability(activityType, 0)
    }

    /**
     * Returns true if this is considered a good day for the activity (score >= 60).
     */
    fun isGoodFor(activityType: ActivityType): Boolean {
        return getSuitability(activityType).score >= SuitabilityRating.GOOD.minScore
    }
}
