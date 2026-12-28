package com.adonis.activityweatherforecast.data.repository

import com.adonis.activityweatherforecast.data.api.ForecastApi
import com.adonis.activityweatherforecast.data.dto.DailyDto
import com.adonis.activityweatherforecast.data.dto.ForecastResponseDto
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException

class ForecastRepositoryImplTest {

    private lateinit var forecastApi: ForecastApi
    private lateinit var repository: ForecastRepositoryImpl

    private val testCity = City(
        id = 1,
        name = "Cape Town",
        country = "South Africa",
        admin1 = "Western Cape",
        latitude = -33.9249,
        longitude = 18.4241,
    )

    @BeforeEach
    fun setup() {
        forecastApi = mockk()
        repository = ForecastRepositoryImpl(forecastApi)
    }

    @Test
    fun `getForecast returns Success with forecast on successful API call`() = runTest {
        val dto = createForecastResponseDto()
        coEvery {
            forecastApi.getForecast(
                latitude = testCity.latitude,
                longitude = testCity.longitude,
            )
        } returns dto

        val result = repository.getForecast(testCity)

        assertTrue(result is Result.Success)
        val forecast = (result as Result.Success).data
        assertEquals(testCity, forecast.city)
        assertEquals(1, forecast.dailyWeather.size)
        coVerify {
            forecastApi.getForecast(
                latitude = testCity.latitude,
                longitude = testCity.longitude,
            )
        }
    }

    @Test
    fun `getForecast returns Error on API exception`() = runTest {
        coEvery {
            forecastApi.getForecast(
                latitude = testCity.latitude,
                longitude = testCity.longitude,
            )
        } throws IOException("Network error")

        val result = repository.getForecast(testCity)

        assertTrue(result is Result.Error)
        // IOException is mapped to Network error with standard message
        assertEquals("Network error. Check your connection.", (result as Result.Error).message)
    }

    @Test
    fun `getForecast returns Error with default message when exception message is null`() = runTest {
        coEvery {
            forecastApi.getForecast(
                latitude = testCity.latitude,
                longitude = testCity.longitude,
            )
        } throws RuntimeException()

        val result = repository.getForecast(testCity)

        assertTrue(result is Result.Error)
        // RuntimeException with no message maps to Unknown error
        assertEquals("An unexpected error occurred", (result as Result.Error).message)
    }

    private fun createForecastResponseDto(): ForecastResponseDto {
        return ForecastResponseDto(
            latitude = testCity.latitude,
            longitude = testCity.longitude,
            timezone = "Africa/Johannesburg",
            daily = DailyDto(
                time = listOf("2024-01-01"),
                temperatureMax = listOf(25.0),
                temperatureMin = listOf(15.0),
                precipitationProbability = listOf(20),
                precipitationSum = listOf(0.5),
                windSpeedMax = listOf(15.0),
                uvIndexMax = listOf(5.0),
                cloudCoverMean = listOf(30),
                snowfallSum = listOf(0.0),
                weatherCode = listOf(1),
            ),
        )
    }
}
