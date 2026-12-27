package com.adonis.activityweatherforecast.domain.model

import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DailyWeatherTest {

    private fun createDailyWeather(
        skiingScore: Int = 50,
        surfingScore: Int = 50,
    ): DailyWeather {
        return DailyWeather(
            date = LocalDate(2024, 1, 15),
            temperatureMax = 28.0,
            temperatureMin = 18.0,
            precipitationProbability = 20,
            precipitationSum = 0.5,
            windSpeedMax = 15.0,
            uvIndexMax = 7.0,
            cloudCoverAvg = 40,
            snowfallSum = 0.0,
            weatherCode = 2,
            suitabilityScores = mapOf(
                ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, skiingScore),
                ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, surfingScore),
            ),
        )
    }

    @Test
    fun `temperatureAvg calculates average of min and max`() {
        val weather = createDailyWeather()

        assertEquals(23.0, weather.temperatureAvg)
    }

    @Test
    fun `getSuitability returns score for existing activity`() {
        val weather = createDailyWeather(skiingScore = 75)

        val suitability = weather.getSuitability(ActivityType.SKIING)

        assertEquals(75, suitability.score)
        assertEquals(ActivityType.SKIING, suitability.activityType)
    }

    @Test
    fun `getSuitability returns zero score for missing activity`() {
        val weather = createDailyWeather()

        val suitability = weather.getSuitability(ActivityType.OUTDOOR_SIGHTSEEING)

        assertEquals(0, suitability.score)
        assertEquals(ActivityType.OUTDOOR_SIGHTSEEING, suitability.activityType)
    }

    @Test
    fun `isGoodFor returns true when score is 60 or higher`() {
        val weather = createDailyWeather(skiingScore = 60)

        assertTrue(weather.isGoodFor(ActivityType.SKIING))
    }

    @Test
    fun `isGoodFor returns true when score is higher than 60`() {
        val weather = createDailyWeather(skiingScore = 85)

        assertTrue(weather.isGoodFor(ActivityType.SKIING))
    }

    @Test
    fun `isGoodFor returns false when score is below 60`() {
        val weather = createDailyWeather(skiingScore = 59)

        assertFalse(weather.isGoodFor(ActivityType.SKIING))
    }

    @Test
    fun `isGoodFor returns false for missing activity with zero score`() {
        val weather = createDailyWeather()

        assertFalse(weather.isGoodFor(ActivityType.OUTDOOR_SIGHTSEEING))
    }
}
