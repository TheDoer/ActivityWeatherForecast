package com.adonis.activityweatherforecast.presentation.search

import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import com.adonis.activityweatherforecast.domain.usecase.SearchCitiesUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private lateinit var searchCitiesUseCase: SearchCitiesUseCase
    private lateinit var favoritesRepository: FavoritesRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    private val testCities = listOf(
        City(
            id = 2643743,
            name = "London",
            country = "United Kingdom",
            admin1 = "England",
            latitude = 51.5074,
            longitude = -0.1278
        )
    )

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        searchCitiesUseCase = mockk()
        favoritesRepository = mockk()
        coEvery { searchCitiesUseCase(any()) } returns Result.Success(emptyList())
        every { favoritesRepository.getFavorites() } returns flowOf(emptyList())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is correct`() {
        val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

        val state = viewModel.uiState.value
        assertEquals("", state.query)
        assertTrue(state.cities.isEmpty())
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `onQueryChanged updates query in state`() = runTest(testDispatcher) {
        val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

        viewModel.onQueryChanged("Lon")

        assertEquals("Lon", viewModel.uiState.value.query)
    }

    @Test
    fun `search is debounced`() = runTest(testDispatcher) {
        coEvery { searchCitiesUseCase(any()) } returns Result.Success(testCities)
        val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

        viewModel.onQueryChanged("L")
        viewModel.onQueryChanged("Lo")
        viewModel.onQueryChanged("Lon")

        advanceTimeBy(100)
        coVerify(exactly = 0) { searchCitiesUseCase(any()) }

        advanceTimeBy(400)

        coVerify(exactly = 1) { searchCitiesUseCase("Lon") }
    }

    @Test
    fun `successful search updates cities`() = runTest(testDispatcher) {
        coEvery { searchCitiesUseCase("London") } returns Result.Success(testCities)
        val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

        viewModel.onQueryChanged("London")
        advanceTimeBy(400)

        val state = viewModel.uiState.value
        assertEquals(testCities, state.cities)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `failed search shows error`() = runTest(testDispatcher) {
        val error = AppError.Network(message = "Network error")
        coEvery { searchCitiesUseCase("London") } returns Result.Error(error)
        val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

        viewModel.onQueryChanged("London")
        advanceTimeBy(400)

        val state = viewModel.uiState.value
        assertEquals(error, state.error)
        assertFalse(state.isLoading)
        assertTrue(state.cities.isEmpty())
    }

    @Test
    fun `query less than 2 characters clears results without API call`() = runTest(testDispatcher) {
        val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

        viewModel.onQueryChanged("L")
        advanceTimeBy(400)

        assertTrue(viewModel.uiState.value.cities.isEmpty())
        coVerify(exactly = 0) { searchCitiesUseCase("L") }
    }

    @Test
    fun `slow stale search is cancelled and cannot overwrite newer results`() =
        runTest(testDispatcher) {
            val fastCities = listOf(testCities.first().copy(name = "Fast City"))
            coEvery { searchCitiesUseCase("Slow") } coAnswers { awaitCancellation() }
            coEvery { searchCitiesUseCase("Fast") } returns Result.Success(fastCities)
            val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

            viewModel.onQueryChanged("Slow")
            advanceTimeBy(400)

            viewModel.onQueryChanged("Fast")
            advanceTimeBy(400)

            assertEquals(fastCities, viewModel.uiState.value.cities)
            coVerify(exactly = 1) { searchCitiesUseCase("Slow") }
            coVerify(exactly = 1) { searchCitiesUseCase("Fast") }
        }

    @Test
    fun `onRetry performs search with current query`() = runTest(testDispatcher) {
        coEvery { searchCitiesUseCase("Paris") } returns Result.Success(emptyList())
        val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

        viewModel.onQueryChanged("Paris")
        advanceTimeBy(400)

        coEvery { searchCitiesUseCase("Paris") } returns Result.Success(testCities)
        viewModel.onRetry()
        advanceTimeBy(400)

        assertEquals(testCities, viewModel.uiState.value.cities)
    }

    @Test
    fun `clearError removes error`() = runTest(testDispatcher) {
        coEvery { searchCitiesUseCase("Test") } returns Result.Error(AppError.Network(message = "Error"))
        val viewModel = SearchViewModel(searchCitiesUseCase, favoritesRepository)

        viewModel.onQueryChanged("Test")
        advanceTimeBy(400)

        assertTrue(viewModel.uiState.value.error != null)

        viewModel.clearError()

        assertNull(viewModel.uiState.value.error)
    }
}
