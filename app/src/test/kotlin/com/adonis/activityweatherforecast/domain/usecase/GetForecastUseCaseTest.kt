package com.adonis.activityweatherforecast.domain.usecase

import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.Forecast
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.ForecastRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetForecastUseCaseTest {

    private lateinit var forecastRepository: ForecastRepository
    private lateinit var useCase: GetForecastUseCase

    private val testCity = City(
        id = 1850147,
        name = "Tokyo",
        country = "Japan",
        admin1 = "Tokyo",
        latitude = 35.6762,
        longitude = 139.6503
    )

    private val testForecast = Forecast(
        city = testCity,
        dailyWeather = listOf(
            DailyWeather(
                date = LocalDate(2024, 1, 15),
                temperatureMax = 10.0,
                temperatureMin = 2.0,
                precipitationProbability = 10,
                precipitationSum = 0.0,
                windSpeedMax = 15.0,
                uvIndexMax = 4.0,
                cloudCoverAvg = 30,
                snowfallSum = 0.0,
                weatherCode = 0,
                suitabilityScores = mapOf(
                    ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, 70),
                    ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, 40),
                    ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, 85),
                    ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.INDOOR_SIGHTSEEING, 50)
                )
            )
        )
    )

    @BeforeEach
    fun setup() {
        forecastRepository = mockk()
        useCase = GetForecastUseCase(forecastRepository)
    }

    @Test
    fun `invoke calls repository with city`() = runTest {
        coEvery { forecastRepository.getForecast(testCity) } returns Result.Success(testForecast)

        val result = useCase(testCity)

        assertTrue(result is Result.Success)
        assertEquals(testForecast, (result as Result.Success).data)
        coVerify(exactly = 1) { forecastRepository.getForecast(testCity) }
    }

    @Test
    fun `invoke propagates repository error`() = runTest {
        val error = AppError.Network(message = "API error")
        coEvery { forecastRepository.getForecast(testCity) } returns Result.Error(error)

        val result = useCase(testCity)

        assertTrue(result is Result.Error)
        assertEquals(error, (result as Result.Error).error)
    }

    @Test
    fun `invoke with southern hemisphere city works correctly`() = runTest {
        val southernCity = City(
            id = 2147714,
            name = "Sydney",
            country = "Australia",
            admin1 = "New South Wales",
            latitude = -33.8688,
            longitude = 151.2093
        )
        val sydneyForecast = testForecast.copy(city = southernCity)
        coEvery { forecastRepository.getForecast(southernCity) } returns Result.Success(sydneyForecast)

        val result = useCase(southernCity)

        assertTrue(result is Result.Success)
        assertEquals(southernCity, (result as Result.Success).data.city)
        coVerify(exactly = 1) { forecastRepository.getForecast(southernCity) }
    }
}
