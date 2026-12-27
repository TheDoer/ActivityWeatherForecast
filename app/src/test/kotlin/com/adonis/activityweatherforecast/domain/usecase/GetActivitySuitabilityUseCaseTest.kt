package com.adonis.activityweatherforecast.domain.usecase

import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.Forecast
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetActivitySuitabilityUseCaseTest {

    private lateinit var useCase: GetActivitySuitabilityUseCase

    private val testCity = City(
        id = 5427946,
        name = "Aspen",
        country = "USA",
        admin1 = "Colorado",
        latitude = 39.1911,
        longitude = -106.8175
    )

    private fun createDailyWeather(
        date: LocalDate,
        skiingScore: Int,
        surfingScore: Int,
        outdoorScore: Int,
        indoorScore: Int
    ) = DailyWeather(
        date = date,
        temperatureMax = 5.0,
        temperatureMin = -2.0,
        precipitationProbability = 20,
        precipitationSum = 10.0,
        windSpeedMax = 20.0,
        uvIndexMax = 3.0,
        cloudCoverAvg = 50,
        snowfallSum = 15.0,
        weatherCode = 71,
        suitabilityScores = mapOf(
            ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, skiingScore),
            ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, surfingScore),
            ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, outdoorScore),
            ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.INDOOR_SIGHTSEEING, indoorScore)
        )
    )

    private val testDate = LocalDate(2024, 1, 15)

    @BeforeEach
    fun setup() {
        useCase = GetActivitySuitabilityUseCase()
    }

    @Test
    fun `invoke returns days sorted by activity suitability`() {
        val forecast = Forecast(
            city = testCity,
            dailyWeather = listOf(
                createDailyWeather(testDate, skiingScore = 70, surfingScore = 30, outdoorScore = 45, indoorScore = 85),
                createDailyWeather(testDate.plus(DatePeriod(days = 1)), skiingScore = 90, surfingScore = 40, outdoorScore = 50, indoorScore = 80),
                createDailyWeather(testDate.plus(DatePeriod(days = 2)), skiingScore = 60, surfingScore = 50, outdoorScore = 55, indoorScore = 75)
            )
        )

        val result = useCase(forecast, ActivityType.SKIING)

        assertEquals(3, result.size)
        assertEquals(90, result[0].getSuitability(ActivityType.SKIING).score)
        assertEquals(70, result[1].getSuitability(ActivityType.SKIING).score)
        assertEquals(60, result[2].getSuitability(ActivityType.SKIING).score)
    }

    @Test
    fun `invoke sorts by surfing suitability correctly`() {
        val forecast = Forecast(
            city = testCity,
            dailyWeather = listOf(
                createDailyWeather(testDate, skiingScore = 90, surfingScore = 30, outdoorScore = 45, indoorScore = 85),
                createDailyWeather(testDate.plus(DatePeriod(days = 1)), skiingScore = 70, surfingScore = 80, outdoorScore = 50, indoorScore = 80)
            )
        )

        val result = useCase(forecast, ActivityType.SURFING)

        assertEquals(80, result[0].getSuitability(ActivityType.SURFING).score)
        assertEquals(30, result[1].getSuitability(ActivityType.SURFING).score)
    }

    @Test
    fun `getBestDay returns day with highest score for activity`() {
        val forecast = Forecast(
            city = testCity,
            dailyWeather = listOf(
                createDailyWeather(testDate, skiingScore = 70, surfingScore = 30, outdoorScore = 45, indoorScore = 85),
                createDailyWeather(testDate.plus(DatePeriod(days = 1)), skiingScore = 90, surfingScore = 40, outdoorScore = 50, indoorScore = 80),
                createDailyWeather(testDate.plus(DatePeriod(days = 2)), skiingScore = 60, surfingScore = 50, outdoorScore = 55, indoorScore = 75)
            )
        )

        val bestDay = useCase.getBestDay(forecast, ActivityType.SKIING)

        assertEquals(90, bestDay.getSuitability(ActivityType.SKIING).score)
    }

    @Test
    fun `getGoodDaysCount returns count of days with score 60 or above`() {
        val forecast = Forecast(
            city = testCity,
            dailyWeather = listOf(
                createDailyWeather(testDate, skiingScore = 70, surfingScore = 30, outdoorScore = 45, indoorScore = 85),
                createDailyWeather(testDate.plus(DatePeriod(days = 1)), skiingScore = 90, surfingScore = 40, outdoorScore = 65, indoorScore = 80),
                createDailyWeather(testDate.plus(DatePeriod(days = 2)), skiingScore = 50, surfingScore = 55, outdoorScore = 55, indoorScore = 75)
            )
        )

        assertEquals(2, useCase.getGoodDaysCount(forecast, ActivityType.SKIING))
        assertEquals(0, useCase.getGoodDaysCount(forecast, ActivityType.SURFING))
        assertEquals(1, useCase.getGoodDaysCount(forecast, ActivityType.OUTDOOR_SIGHTSEEING))
        assertEquals(3, useCase.getGoodDaysCount(forecast, ActivityType.INDOOR_SIGHTSEEING))
    }

    @Test
    fun `invoke with single day forecast returns that day`() {
        val forecast = Forecast(
            city = testCity,
            dailyWeather = listOf(
                createDailyWeather(testDate, skiingScore = 75, surfingScore = 45, outdoorScore = 60, indoorScore = 70)
            )
        )

        val result = useCase(forecast, ActivityType.OUTDOOR_SIGHTSEEING)

        assertEquals(1, result.size)
        assertEquals(60, result[0].getSuitability(ActivityType.OUTDOOR_SIGHTSEEING).score)
    }
}
