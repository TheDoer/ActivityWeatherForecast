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
    fun `daysChronological returns days sorted by date in chronological order`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 60)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 90)
        val day3 = createDailyWeather(LocalDate(2024, 1, 17), outdoorScore = 75)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day2, day3, day1), // out of order input
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        )

        val sorted = state.daysChronological
        assertEquals(LocalDate(2024, 1, 15), sorted[0].date)
        assertEquals(LocalDate(2024, 1, 16), sorted[1].date)
        assertEquals(LocalDate(2024, 1, 17), sorted[2].date)
    }

    @Test
    fun `displayedDays defaults to best first order`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 60)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 90)
        val day3 = createDailyWeather(LocalDate(2024, 1, 17), outdoorScore = 75)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day2, day3, day1),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        )

        assertEquals(
            listOf(LocalDate(2024, 1, 16), LocalDate(2024, 1, 17), LocalDate(2024, 1, 15)),
            state.displayedDays.map { it.date }
        )
    }

    @Test
    fun `displayedDays by date returns chronological order`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 60)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 90)
        val day3 = createDailyWeather(LocalDate(2024, 1, 17), outdoorScore = 75)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day2, day3, day1),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING,
            sortOrder = ForecastSortOrder.BY_DATE
        )

        assertEquals(
            listOf(LocalDate(2024, 1, 15), LocalDate(2024, 1, 16), LocalDate(2024, 1, 17)),
            state.displayedDays.map { it.date }
        )
    }

    @Test
    fun `displayedDays best first sorts by score descending with date tie break`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 75)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 90)
        val day3 = createDailyWeather(LocalDate(2024, 1, 17), outdoorScore = 75)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day1, day2, day3),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING,
            sortOrder = ForecastSortOrder.BEST_FIRST
        )

        assertEquals(
            listOf(LocalDate(2024, 1, 16), LocalDate(2024, 1, 15), LocalDate(2024, 1, 17)),
            state.displayedDays.map { it.date }
        )
    }

    @Test
    fun `displayedDays best first re-ranks when activity changes`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 90)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 60)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day1, day2),
            selectedActivity = ActivityType.SKIING,
            sortOrder = ForecastSortOrder.BEST_FIRST
        )

        assertEquals(
            listOf(LocalDate(2024, 1, 15), LocalDate(2024, 1, 16)),
            state.displayedDays.map { it.date }
        )
    }

    @Test
    fun `bestDayFor returns day with highest score for the activity`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 60)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 90)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day1, day2),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        )

        val bestDay = state.bestDayFor(ActivityType.OUTDOOR_SIGHTSEEING)

        assertEquals(90, bestDay?.getSuitability(ActivityType.OUTDOOR_SIGHTSEEING)?.score)
    }

    @Test
    fun `bestActivitiesFor returns activities this day is best for`() {
        val day1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 60)
        val day2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 90)

        val state = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(day1, day2),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        )

        assertEquals(
            setOf(ActivityType.OUTDOOR_SIGHTSEEING),
            state.bestActivitiesFor(day2)
        )
        assertEquals(
            setOf(
                ActivityType.SKIING,
                ActivityType.SURFING,
                ActivityType.INDOOR_SIGHTSEEING,
            ),
            state.bestActivitiesFor(day1)
        )
    }

    @Test
    fun `badgeFor returns BestDay for a good best day and BestAvailable for a poor one`() {
        val poorDay1 = createDailyWeather(LocalDate(2024, 1, 15), outdoorScore = 20)
        val poorDay2 = createDailyWeather(LocalDate(2024, 1, 16), outdoorScore = 35)
        val poorState = ForecastUiState(
            city = testCity,
            dailyWeather = listOf(poorDay1, poorDay2),
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        )

        assertEquals(
            BestDayBadge.BEST_AVAILABLE,
            poorState.badgeFor(poorDay2, ActivityType.OUTDOOR_SIGHTSEEING)
        )
        assertEquals(null, poorState.badgeFor(poorDay1, ActivityType.OUTDOOR_SIGHTSEEING))

        val goodDay = createDailyWeather(LocalDate(2024, 1, 17), outdoorScore = 85)
        val goodState = poorState.copy(dailyWeather = listOf(poorDay1, goodDay))

        assertEquals(
            BestDayBadge.BEST_DAY,
            goodState.badgeFor(goodDay, ActivityType.OUTDOOR_SIGHTSEEING)
        )
    }

    @Test
    fun `bestDayFor is null when no daily weather`() {
        val state = ForecastUiState(city = testCity, dailyWeather = emptyList())

        assertNull(state.bestDayFor(ActivityType.OUTDOOR_SIGHTSEEING))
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
        assertEquals(ActivityType.SKIING, state.selectedActivity)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }
}
