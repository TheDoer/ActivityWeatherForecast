package com.adonis.activityweatherforecast.domain.usecase

import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.CityRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SearchCitiesUseCaseTest {

    private lateinit var cityRepository: CityRepository
    private lateinit var useCase: SearchCitiesUseCase

    @BeforeEach
    fun setup() {
        cityRepository = mockk()
        useCase = SearchCitiesUseCase(cityRepository)
    }

    @Test
    fun `invoke with valid query calls repository`() = runTest {
        val cities = listOf(
            City(
                id = 2643743,
                name = "London",
                country = "United Kingdom",
                admin1 = "England",
                latitude = 51.5074,
                longitude = -0.1278
            )
        )
        coEvery { cityRepository.searchCities("London") } returns Result.Success(cities)

        val result = useCase("London")

        assertTrue(result is Result.Success)
        assertEquals(cities, (result as Result.Success).data)
        coVerify(exactly = 1) { cityRepository.searchCities("London") }
    }

    @Test
    fun `invoke with query less than 2 characters returns empty list`() = runTest {
        val result = useCase("L")

        assertTrue(result is Result.Success)
        assertTrue((result as Result.Success).data.isEmpty())
        coVerify(exactly = 0) { cityRepository.searchCities(any()) }
    }

    @Test
    fun `invoke with empty query returns empty list`() = runTest {
        val result = useCase("")

        assertTrue(result is Result.Success)
        assertTrue((result as Result.Success).data.isEmpty())
        coVerify(exactly = 0) { cityRepository.searchCities(any()) }
    }

    @Test
    fun `invoke with whitespace only returns empty list`() = runTest {
        val result = useCase("   ")

        assertTrue(result is Result.Success)
        assertTrue((result as Result.Success).data.isEmpty())
        coVerify(exactly = 0) { cityRepository.searchCities(any()) }
    }

    @Test
    fun `invoke trims whitespace from query`() = runTest {
        val cities = listOf(
            City(
                id = 2988507,
                name = "Paris",
                country = "France",
                admin1 = "Île-de-France",
                latitude = 48.8566,
                longitude = 2.3522
            )
        )
        coEvery { cityRepository.searchCities("Paris") } returns Result.Success(cities)

        val result = useCase("  Paris  ")

        assertTrue(result is Result.Success)
        coVerify(exactly = 1) { cityRepository.searchCities("Paris") }
    }

    @Test
    fun `invoke with exactly 2 characters calls repository`() = runTest {
        val cities = listOf(
            City(
                id = 5368361,
                name = "LA",
                country = "USA",
                admin1 = "California",
                latitude = 34.0522,
                longitude = -118.2437
            )
        )
        coEvery { cityRepository.searchCities("LA") } returns Result.Success(cities)

        val result = useCase("LA")

        assertTrue(result is Result.Success)
        coVerify(exactly = 1) { cityRepository.searchCities("LA") }
    }

    @Test
    fun `invoke propagates repository error`() = runTest {
        val error = AppError.Network(message = "Network error")
        coEvery { cityRepository.searchCities("Berlin") } returns Result.Error(error)

        val result = useCase("Berlin")

        assertTrue(result is Result.Error)
        assertEquals(error, (result as Result.Error).error)
    }

    @Test
    fun `invoke deduplicates cities with same name and coordinates`() = runTest {
        val duplicateCities = listOf(
            City(
                id = 1,
                name = "Chitungwi",
                country = "Zimbabwe",
                admin1 = "Manicaland",
                latitude = -18.5500,
                longitude = 32.6500
            ),
            City(
                id = 2,
                name = "Chitungwi",
                country = "Zimbabwe",
                admin1 = "Manicaland",
                latitude = -18.5500,
                longitude = 32.6500
            )
        )
        coEvery { cityRepository.searchCities("Chitungwi") } returns Result.Success(duplicateCities)

        val result = useCase("Chitungwi")

        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success).data.size)
    }

    @Test
    fun `invoke keeps cities with same name but different coordinates`() = runTest {
        val differentCities = listOf(
            City(
                id = 1,
                name = "London",
                country = "United Kingdom",
                admin1 = "England",
                latitude = 51.5074,
                longitude = -0.1278
            ),
            City(
                id = 2,
                name = "London",
                country = "Canada",
                admin1 = "Ontario",
                latitude = 42.9849,
                longitude = -81.2453
            )
        )
        coEvery { cityRepository.searchCities("London") } returns Result.Success(differentCities)

        val result = useCase("London")

        assertTrue(result is Result.Success)
        assertEquals(2, (result as Result.Success).data.size)
    }

    @Test
    fun `invoke deduplicates cities with slightly different coordinates within threshold`() = runTest {
        val slightlyDifferentCities = listOf(
            City(
                id = 1,
                name = "TestCity",
                country = "Country",
                admin1 = "Region",
                latitude = 51.5074,
                longitude = -0.1278
            ),
            City(
                id = 2,
                name = "TestCity",
                country = "Country",
                admin1 = "Region",
                latitude = 51.5076,
                longitude = -0.1279
            )
        )
        coEvery { cityRepository.searchCities("TestCity") } returns Result.Success(slightlyDifferentCities)

        val result = useCase("TestCity")

        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success).data.size)
    }
}
