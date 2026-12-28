package com.adonis.activityweatherforecast.presentation.forecast

import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather

data class ForecastUiState(
    val city: City? = null,
    val dailyWeather: List<DailyWeather> = emptyList(),
    val selectedActivity: ActivityType = ActivityType.OUTDOOR_SIGHTSEEING,
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val isFavorite: Boolean = false,
) {
    val sortedByActivity: List<DailyWeather>
        get() = dailyWeather.sortedByDescending { it.getSuitability(selectedActivity).score }

    val bestDay: DailyWeather?
        get() = sortedByActivity.firstOrNull()

    val goodDaysCount: Int
        get() = dailyWeather.count { it.isGoodFor(selectedActivity) }

    val showContent: Boolean
        get() = city != null && dailyWeather.isNotEmpty() && !isLoading

    fun getBestScoreFor(activityType: ActivityType): Int {
        return dailyWeather.maxOfOrNull { it.getSuitability(activityType).score } ?: 0
    }

    companion object {
        val Initial = ForecastUiState()
    }
}
