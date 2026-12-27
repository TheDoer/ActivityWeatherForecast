package com.adonis.activityweatherforecast.data.mapper

import com.adonis.activityweatherforecast.data.dto.GeocodingResultDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CityMapperTest {

    @Test
    fun `maps GeocodingResultDto to City correctly`() {
        val dto = GeocodingResultDto(
            id = 123,
            name = "Cape Town",
            latitude = -33.9249,
            longitude = 18.4241,
            country = "South Africa",
            countryCode = "ZA",
            admin1 = "Western Cape",
        )

        val city = dto.toDomain()

        assertEquals(123, city.id)
        assertEquals("Cape Town", city.name)
        assertEquals("South Africa", city.country)
        assertEquals("Western Cape", city.admin1)
        assertEquals(-33.9249, city.latitude)
        assertEquals(18.4241, city.longitude)
    }

    @Test
    fun `maps null country to Unknown`() {
        val dto = GeocodingResultDto(
            id = 1,
            name = "Test City",
            latitude = 0.0,
            longitude = 0.0,
            country = null,
            countryCode = null,
            admin1 = null,
        )

        val city = dto.toDomain()

        assertEquals("Unknown", city.country)
    }

    @Test
    fun `maps list of DTOs to list of Cities`() {
        val dtos = listOf(
            GeocodingResultDto(id = 1, name = "City1", latitude = 0.0, longitude = 0.0, country = "Country1"),
            GeocodingResultDto(id = 2, name = "City2", latitude = 1.0, longitude = 1.0, country = "Country2"),
        )

        val cities = dtos.toDomain()

        assertEquals(2, cities.size)
        assertEquals("City1", cities[0].name)
        assertEquals("City2", cities[1].name)
    }
}
