package com.adonis.activityweatherforecast.domain.model

/**
 * Represents a 7-day weather forecast for a city.
 */
data class Forecast(
    val city: City,
    val dailyWeather: List<DailyWeather>,
) {
    init {
        require(dailyWeather.isNotEmpty()) { "Forecast must have at least one day" }
    }

    /**
     * Returns the best day for a specific activity within the forecast period.
     */
    fun getBestDayFor(activityType: ActivityType): DailyWeather {
        return dailyWeather.maxBy { it.getSuitability(activityType).score }
    }

    /**
     * Returns all days sorted by suitability for a specific activity (best first).
     */
    fun getDaysSortedBy(activityType: ActivityType): List<DailyWeather> {
        return dailyWeather.sortedByDescending { it.getSuitability(activityType).score }
    }

    /**
     * Returns the number of good days (score >= 60) for a specific activity.
     */
    fun countGoodDaysFor(activityType: ActivityType): Int {
        return dailyWeather.count { it.isGoodFor(activityType) }
    }
}
