package com.adonis.activityweatherforecast.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response from Open-Meteo Forecast API.
 * https://api.open-meteo.com/v1/forecast?latitude=52.52&longitude=13.41&daily=...
 */
@Serializable
data class ForecastResponseDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val daily: DailyDto,
)

@Serializable
data class DailyDto(
    val time: List<String>,
    @SerialName("temperature_2m_max")
    val temperatureMax: List<Double>,
    @SerialName("temperature_2m_min")
    val temperatureMin: List<Double>,
    @SerialName("precipitation_probability_max")
    val precipitationProbability: List<Int>,
    @SerialName("precipitation_sum")
    val precipitationSum: List<Double>,
    @SerialName("wind_speed_10m_max")
    val windSpeedMax: List<Double>,
    @SerialName("uv_index_max")
    val uvIndexMax: List<Double>,
    @SerialName("cloud_cover_mean")
    val cloudCoverMean: List<Int>,
    @SerialName("snowfall_sum")
    val snowfallSum: List<Double>,
    @SerialName("weather_code")
    val weatherCode: List<Int>,
)
