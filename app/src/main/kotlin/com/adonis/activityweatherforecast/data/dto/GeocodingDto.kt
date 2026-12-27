package com.adonis.activityweatherforecast.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response from Open-Meteo Geocoding API.
 * https://geocoding-api.open-meteo.com/v1/search?name=berlin
 */
@Serializable
data class GeocodingResponseDto(
    val results: List<GeocodingResultDto>? = null,
)

@Serializable
data class GeocodingResultDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    @SerialName("country_code")
    val countryCode: String? = null,
    @SerialName("admin1")
    val admin1: String? = null,
)
