package com.adonis.activityweatherforecast.domain.usecase

import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.Forecast
import javax.inject.Inject

/**
 * Extracts daily weather data sorted by suitability for a specific activity type.
 */
class GetActivitySuitabilityUseCase @Inject constructor() {

    operator fun invoke(forecast: Forecast, activityType: ActivityType): List<DailyWeather> {
        return forecast.getDaysSortedBy(activityType)
    }

    fun getBestDay(forecast: Forecast, activityType: ActivityType): DailyWeather {
        return forecast.getBestDayFor(activityType)
    }

    fun getGoodDaysCount(forecast: Forecast, activityType: ActivityType): Int {
        return forecast.countGoodDaysFor(activityType)
    }
}
