package com.adonis.activityweatherforecast.data.repository

import com.adonis.activityweatherforecast.data.api.ForecastApi
import com.adonis.activityweatherforecast.data.mapper.toDomain
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Forecast
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.ForecastRepository
import javax.inject.Inject

class ForecastRepositoryImpl @Inject constructor(
    private val forecastApi: ForecastApi,
) : ForecastRepository {

    override suspend fun getForecast(city: City): Result<Forecast> {
        return try {
            val response = forecastApi.getForecast(
                latitude = city.latitude,
                longitude = city.longitude,
            )
            val forecast = response.toDomain(city)
            Result.Success(forecast)
        } catch (e: Exception) {
            Result.Error(
                message = e.message ?: "Failed to get forecast",
                exception = e,
            )
        }
    }
}
