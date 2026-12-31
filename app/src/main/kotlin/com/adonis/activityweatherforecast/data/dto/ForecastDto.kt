package com.adonis.activityweatherforecast.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
    val temperatureMax: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min")
    val temperatureMin: List<Double?> = emptyList(),
    @SerialName("precipitation_probability_max")
    val precipitationProbability: List<Int?>? = null,
    @SerialName("precipitation_sum")
    val precipitationSum: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m_max")
    val windSpeedMax: List<Double?> = emptyList(),
    @SerialName("uv_index_max")
    val uvIndexMax: List<Double?> = emptyList(),
    @SerialName("cloud_cover_mean")
    val cloudCoverMean: List<Int?> = emptyList(),
    @SerialName("snowfall_sum")
    val snowfallSum: List<Double?> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int?> = emptyList(),
)
