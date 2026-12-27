package com.adonis.activityweatherforecast.presentation.forecast

import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ForecastUiStateTest {

    private val testCity = City(
        id = 1850147,
        name = "Tokyo",
        country = "Japan",
        admin1 = "Tokyo",
        latitude = 35.6762,
        longitude = 139.6503
    )

    private fun createDailyWeather(date: LocalDate, outdoorScore: Int) = DailyWeather(
        date = date,
        temperatureMax = 20.0,
        temperatureMin = 10.0,
        precipitationProbability = 10,
        precipitationSum = 0.0,
        windSpeedMax = 10.0,
        uvIndexMax = 5.0,
        cloudCoverAvg = 30,
        snowfallSum = 0.0,
        weatherCode = 0,
        suitabilityScores = mapOf(
            ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, outdoorScore),
            ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, 50),
            ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, 50),
            ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.INDOOR_SIGHTSEEING, 50)
        )
    )

    @Test
    fun `sortedByActivity returns days sorted by selected activity score descending`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 60)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 90)
        val day3 = createDailyWeather(LocalDate(2024, 1, 17), outdoorScore = 75)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day1, day2, day3),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        )

        val sorted = state.sortedByActivity
        assertEquals(90, sorted[0].getSuitability(ActivityType.OUTDOOR_SIGHTSEEING).score)
        assertEquals(75, sorted[1].getSuitability(ActivityType.OUTDOOR_SIGHTSEEING).score)
        assertEquals(60, sorted[2].getSuitability(ActivityType.OUTDOOR_SIGHTSEEING).score)
    }

    @Test
    fun `bestDay returns day with highest score for selected activity`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 60)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 90)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day1, day2),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        )

        assertEquals(90, state.bestDay?.getSuitability(ActivityType.OUTDOOR_SIGHTSEEING)?.score)
    }

    @Test
    fun `bestDay is null when no daily weather`() {
        val state = ForecastUiState(city = testCity, dailyWeather = emptyList())

        assertNull(state.bestDay)
    }

    @Test
    fun `goodDaysCount returns count of days with score 60 or higher`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 55)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 60)
        val day3 = createDailyWeather(LocalDate(2024, 1, 17), outdoorScore = 75)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day1, day2, day3),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        )

        assertEquals(2, state.goodDaysCount)
    }

    @Test
    fun `showContent is true when city and weather exist and not loading`() {
        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(createDailyWeather(LocalDate(2024, 1, 15), 70)),
            isLoading = false
        )

        assertTrue(state.showContent)
    }

    @Test
    fun `showContent is false when loading`() {
        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(createDailyWeather(LocalDate(2024, 1, 15), 70)),
            isLoading = true
        )

        assertFalse(state.showContent)
    }

    @Test
    fun `showContent is false when no city`() {
        val state = ForecastUiState(
            city = null,
            dailyWeather = listOf(createDailyWeather(LocalDate(2024, 1, 15), 70))
        )

        assertFalse(state.showContent)
    }

    @Test
    fun `Initial state has correct defaults`() {
        val state = ForecastUiState.Initial

        assertNull(state.city)
        assertTrue(state.dailyWeather.isEmpty())
        assertEquals(ActivityType.OUTDOOR_SIGHTSEEING, state.selectedActivity)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }
}
