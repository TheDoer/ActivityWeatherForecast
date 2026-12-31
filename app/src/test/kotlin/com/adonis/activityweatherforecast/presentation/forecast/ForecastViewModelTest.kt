package com.adonis.activityweatherforecast.presentation.forecast

import androidx.lifecycle.SavedStateHandle
import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.Forecast
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import com.adonis.activityweatherforecast.domain.usecase.GetForecastUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForecastViewModelTest {

    private lateinit var getForecastUseCase: GetForecastUseCase
    private lateinit var favoritesRepository: FavoritesRepository
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: ForecastViewModel
    private val testDispatcher = StandardTestDispatcher()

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
        Dispatchers.setMain(testDispatcher)
        getForecastUseCase = mockk()
        favoritesRepository = mockk()
        savedStateHandle = SavedStateHandle()
        every { favoritesRepository.isFavorite(any()) } returns flowOf(false)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is correct`() {
        viewModel = ForecastViewModel(getForecastUseCase, favoritesRepository, savedStateHandle)

        val state = viewModel.uiState.value
        assertNull(state.city)
        assertTrue(state.dailyWeather.isEmpty())
        assertEquals(ActivityType.SKIING, state.selectedActivity)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `loadForecast fetches and updates state on success`() = runTest {
        coEvery { getForecastUseCase(testCity) } returns Result.Success(testForecast)
        viewModel = ForecastViewModel(getForecastUseCase, favoritesRepository, savedStateHandle)

        viewModel.loadForecast(testCity)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(testCity, state.city)
        assertEquals(testForecast.dailyWeather, state.dailyWeather)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `loadForecast shows error on failure`() = runTest {
        val error = AppError.Network(message = "API error")
        coEvery { getForecastUseCase(testCity) } returns Result.Error(error)
        viewModel = ForecastViewModel(getForecastUseCase, favoritesRepository, savedStateHandle)

        viewModel.loadForecast(testCity)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(error, state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun `loadForecast does not refetch if same city and data exists`() = runTest {
        coEvery { getForecastUseCase(testCity) } returns Result.Success(testForecast)
        viewModel = ForecastViewModel(getForecastUseCase, favoritesRepository, savedStateHandle)

        viewModel.loadForecast(testCity)
        advanceUntilIdle()

        viewModel.loadForecast(testCity)
        advanceUntilIdle()

        coVerify(exactly = 1) { getForecastUseCase(testCity) }
    }

    @Test
    fun `onActivitySelected updates selected activity`() {
        viewModel = ForecastViewModel(getForecastUseCase, favoritesRepository, savedStateHandle)

        viewModel.onActivitySelected(ActivityType.SKIING)

        assertEquals(ActivityType.SKIING, viewModel.uiState.value.selectedActivity)
    }

    @Test
    fun `onSortOrderSelected updates sort order`() {
        viewModel = ForecastViewModel(getForecastUseCase, favoritesRepository, savedStateHandle)

        viewModel.onSortOrderSelected(ForecastSortOrder.BEST_FIRST)

        assertEquals(ForecastSortOrder.BEST_FIRST, viewModel.uiState.value.sortOrder)
    }

    @Test
    fun `onRetry refetches forecast for current city`() = runTest {
        coEvery { getForecastUseCase(testCity) } returns Result.Error(AppError.Network())
        viewModel = ForecastViewModel(getForecastUseCase, favoritesRepository, savedStateHandle)

        viewModel.loadForecast(testCity)
        advanceUntilIdle()

        coEvery { getForecastUseCase(testCity) } returns Result.Success(testForecast)
        viewModel.onRetry()
        advanceUntilIdle()

        assertEquals(testCity, viewModel.uiState.value.city)
        coVerify(exactly = 2) { getForecastUseCase(testCity) }
    }

    @Test
    fun `clearError removes error`() = runTest {
        coEvery { getForecastUseCase(testCity) } returns Result.Error(AppError.Network(message = "Error"))
        viewModel = ForecastViewModel(getForecastUseCase, favoritesRepository, savedStateHandle)

        viewModel.loadForecast(testCity)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.error != null)

        viewModel.clearError()

        assertNull(viewModel.uiState.value.error)
    }
}
