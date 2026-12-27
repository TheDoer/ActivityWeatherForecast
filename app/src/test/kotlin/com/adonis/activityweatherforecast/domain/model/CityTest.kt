package com.adonis.activityweatherforecast.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CityTest {

    @Test
    fun `displayName includes name, admin1, and country when admin1 is present`() {
        val city = City(
            id = 1,
            name = "Cape Town",
            country = "South Africa",
            admin1 = "Western Cape",
            latitude = -33.9249,
            longitude = 18.4241,
        )

        assertEquals("Cape Town, Western Cape, South Africa", city.displayName)
    }

    @Test
    fun `displayName includes only name and country when admin1 is null`() {
        val city = City(
            id = 1,
            name = "Singapore",
            country = "Singapore",
            admin1 = null,
            latitude = 1.3521,
            longitude = 103.8198,
        )

        assertEquals("Singapore, Singapore", city.displayName)
    }

    @Test
    fun `displayName handles empty admin1 as present`() {
        val city = City(
            id = 1,
            name = "Paris",
            country = "France",
            admin1 = "",
            latitude = 48.8566,
            longitude = 2.3522,
        )

        // Empty string is not null, so it's included
        assertEquals("Paris, , France", city.displayName)
    }
}
