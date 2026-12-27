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

    private fun createDailyWeather(
        dayOffset: Int,
        skiingScore: Int = 50,
        surfingScore: Int = 50,
        outdoorScore: Int = 50,
        indoorScore: Int = 50,
    ): DailyWeather {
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
                ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, skiingScore),
                ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, surfingScore),
                ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, outdoorScore),
                ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.INDOOR_SIGHTSEEING, indoorScore),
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

    @Test
    fun `getBestDayFor returns day with highest score`() {
        val dailyWeather = listOf(
            createDailyWeather(0, skiingScore = 30),
            createDailyWeather(1, skiingScore = 90),
            createDailyWeather(2, skiingScore = 60),
        )
        val forecast = Forecast(testCity, dailyWeather)

        val bestDay = forecast.getBestDayFor(ActivityType.SKIING)

        assertEquals(LocalDate(2024, 1, 2), bestDay.date)
        assertEquals(90, bestDay.getSuitability(ActivityType.SKIING).score)
    }

    @Test
    fun `getDaysSortedBy returns days in descending score order`() {
        val dailyWeather = listOf(
            createDailyWeather(0, surfingScore = 30),
            createDailyWeather(1, surfingScore = 90),
            createDailyWeather(2, surfingScore = 60),
        )
        val forecast = Forecast(testCity, dailyWeather)

        val sorted = forecast.getDaysSortedBy(ActivityType.SURFING)

        assertEquals(90, sorted[0].getSuitability(ActivityType.SURFING).score)
        assertEquals(60, sorted[1].getSuitability(ActivityType.SURFING).score)
        assertEquals(30, sorted[2].getSuitability(ActivityType.SURFING).score)
    }

    @Test
    fun `countGoodDaysFor returns count of days with score 60 or higher`() {
        val dailyWeather = listOf(
            createDailyWeather(0, outdoorScore = 59), // Not good (below 60)
            createDailyWeather(1, outdoorScore = 60), // Good (exactly 60)
            createDailyWeather(2, outdoorScore = 80), // Good
            createDailyWeather(3, outdoorScore = 39), // Not good
            createDailyWeather(4, outdoorScore = 75), // Good
        )
        val forecast = Forecast(testCity, dailyWeather)

        assertEquals(3, forecast.countGoodDaysFor(ActivityType.OUTDOOR_SIGHTSEEING))
    }

    @Test
    fun `countGoodDaysFor returns zero when no good days`() {
        val dailyWeather = listOf(
            createDailyWeather(0, indoorScore = 30),
            createDailyWeather(1, indoorScore = 45),
            createDailyWeather(2, indoorScore = 59),
        )
        val forecast = Forecast(testCity, dailyWeather)

        assertEquals(0, forecast.countGoodDaysFor(ActivityType.INDOOR_SIGHTSEEING))
    }
}
