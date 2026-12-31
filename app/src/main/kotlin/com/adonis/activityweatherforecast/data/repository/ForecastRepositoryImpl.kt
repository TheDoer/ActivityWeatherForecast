package com.adonis.activityweatherforecast.data.repository

import com.adonis.activityweatherforecast.data.api.ForecastApi
import com.adonis.activityweatherforecast.data.mapper.toDomain
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Forecast
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.ForecastRepository
import com.adonis.activityweatherforecast.util.logging.Log
import kotlinx.coroutines.CancellationException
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
            Result.Success(response.toDomain(city))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error("Failed to fetch forecast", e)
            Result.fromException(e)
        }
    }
}
