package com.adonis.activityweatherforecast.data.repository

import com.adonis.activityweatherforecast.data.api.GeocodingApi
import com.adonis.activityweatherforecast.data.dto.GeocodingResponseDto
import com.adonis.activityweatherforecast.data.dto.GeocodingResultDto
import com.adonis.activityweatherforecast.domain.model.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException

class CityRepositoryImplTest {

    private lateinit var geocodingApi: GeocodingApi
    private lateinit var repository: CityRepositoryImpl

    @BeforeEach
    fun setup() {
        geocodingApi = mockk()
        repository = CityRepositoryImpl(geocodingApi)
    }

    @Test
    fun `searchCities returns Success with cities on successful API call`() = runTest {
        val dto = GeocodingResponseDto(
            results = listOf(
                GeocodingResultDto(
                    id = 1,
                    name = "Cape Town",
                    latitude = -33.9,
                    longitude = 18.4,
                    country = "South Africa",
                    admin1 = "Western Cape",
                ),
            )
        )
        coEvery { geocodingApi.searchCities(name = "cape") } returns dto

        val result = repository.searchCities("cape")

        assertTrue(result is Result.Success)
        val cities = (result as Result.Success).data
        assertEquals(1, cities.size)
        assertEquals("Cape Town", cities[0].name)
        coVerify { geocodingApi.searchCities(name = "cape") }
    }

    @Test
    fun `searchCities returns empty list when results is null`() = runTest {
        val dto = GeocodingResponseDto(results = null)
        coEvery { geocodingApi.searchCities(name = "xyz") } returns dto

        val result = repository.searchCities("xyz")

        assertTrue(result is Result.Success)
        assertEquals(emptyList<Any>(), (result as Result.Success).data)
    }

    @Test
    fun `searchCities returns Error on API exception`() = runTest {
        coEvery { geocodingApi.searchCities(name = "test") } throws IOException("Network error")

        val result = repository.searchCities("test")

        assertTrue(result is Result.Error)
        // IOException is mapped to Network error with standard message
        assertEquals("Network error. Check your connection.", (result as Result.Error).message)
    }

    @Test
    fun `searchCities rethrows CancellationException instead of mapping it to Error`() = runTest {
        coEvery { geocodingApi.searchCities(name = "test") } throws CancellationException()

        assertThrows<CancellationException> {
            repository.searchCities("test")
        }
    }

    @Test
    fun `searchCities returns Error with default message when exception message is null`() = runTest {
        coEvery { geocodingApi.searchCities(name = "test") } throws RuntimeException()

        val result = repository.searchCities("test")

        assertTrue(result is Result.Error)
        // RuntimeException with no message maps to Unknown error
        assertEquals("An unexpected error occurred", (result as Result.Error).message)
    }
}
