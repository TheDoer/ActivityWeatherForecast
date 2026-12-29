package com.adonis.activityweatherforecast.data.mapper

import com.adonis.activityweatherforecast.data.dto.GeocodingResultDto
import com.adonis.activityweatherforecast.domain.model.City

fun GeocodingResultDto.toDomain(): City {
    return City(
        id = id,
        name = name,
        country = country ?: "Unknown",
        admin1 = admin1,
        latitude = latitude,
        longitude = longitude,
    )
}

fun List<GeocodingResultDto>.toDomain(): List<City> = map { it.toDomain() }
    .distinctBy { Triple(it.name, it.country, it.admin1) }
