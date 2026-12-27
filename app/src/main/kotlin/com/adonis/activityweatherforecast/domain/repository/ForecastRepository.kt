package com.adonis.activityweatherforecast.domain.repository

import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Forecast
import com.adonis.activityweatherforecast.domain.model.Result

/**
 * Repository interface for weather forecast operations.
 */
interface ForecastRepository {
    suspend fun getForecast(city: City): Result<Forecast>
}
