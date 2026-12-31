package com.adonis.activityweatherforecast.domain.model

import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ForecastTest {

    private val testCity = City(
        id = 1,
        name = "Cape Town",
        country = "South Africa",
        admin1 = "Western Cape",
        latitude = -33.9249,
        longitude = 18.4241,
    )

    private fun createDailyWeather(dayOffset: Int): DailyWeather {
        return DailyWeather(
            date = LocalDate(2024, 1, 1 + dayOffset),
            temperatureMax = 25.0,
            temperatureMin = 15.0,
            precipitationProbability = 20,
            precipitationSum = 0.0,
            windSpeedMax = 15.0,
            uvIndexMax = 5.0,
            cloudCoverAvg = 30,
            snowfallSum = 0.0,
            weatherCode = 1,
            suitabilityScores = mapOf(
                ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, 50),
                ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, 50),
                ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, 50),
                ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.INDOOR_SIGHTSEEING, 50),
            ),
        )
    }

    @Test
    fun `creates forecast with valid data`() {
        val dailyWeather = listOf(createDailyWeather(0))
        val forecast = Forecast(testCity, dailyWeather)

        assertEquals(testCity, forecast.city)
        assertEquals(1, forecast.dailyWeather.size)
    }

    @Test
    fun `throws exception for empty daily weather list`() {
        assertThrows<IllegalArgumentException> {
            Forecast(testCity, emptyList())
        }
    }
}
