package com.adonis.activityweatherforecast.domain.usecase

import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Forecast
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.ForecastRepository
import javax.inject.Inject

/**
 * Retrieves 7-day weather forecast with activity suitability scores for a city.
 */
class GetForecastUseCase @Inject constructor(
    private val forecastRepository: ForecastRepository
) {
    suspend operator fun invoke(city: City): Result<Forecast> {
        return forecastRepository.getForecast(city)
    }
}
