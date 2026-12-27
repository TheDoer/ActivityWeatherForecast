package com.adonis.activityweatherforecast.data.api

import com.adonis.activityweatherforecast.data.dto.ForecastResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for Open-Meteo Forecast API.
 */
interface ForecastApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = DAILY_PARAMS,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7,
    ): ForecastResponseDto

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"

        private const val DAILY_PARAMS = "temperature_2m_max,temperature_2m_min," +
            "precipitation_probability_max,precipitation_sum," +
            "wind_speed_10m_max,uv_index_max,cloud_cover_mean," +
            "snowfall_sum,weather_code"
    }
}
