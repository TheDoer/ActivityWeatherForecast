package com.adonis.activityweatherforecast.domain.model

/**
 * Represents a city returned from the geocoding API.
 */
data class City(
    val id: Long,
    val name: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
) {
    /**
     * Returns a formatted display name for the city.
     * Example: "Cape Town, Western Cape, South Africa" or "Paris, France"
     */
    val displayName: String
        get() = buildString {
            append(name)
            admin1?.let { append(", $it") }
            append(", $country")
        }
}
