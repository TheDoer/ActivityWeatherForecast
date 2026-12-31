package com.adonis.activityweatherforecast.presentation.daydetail

import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DayDetailViewModelTest {

    private lateinit var favoritesRepository: FavoritesRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    private val testCity = City(
        id = 1,
        name = "Moscow",
        country = "Russia",
        admin1 = "Moscow",
        latitude = 55.7558,
        longitude = 37.6173,
    )

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        favoritesRepository = mockk(relaxed = true)
        every { favoritesRepository.isFavorite(any()) } returns flowOf(true)
        coEvery { favoritesRepository.toggleFavorite(any()) } returns Unit
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initialize sets initial activity and favorite status`() = runTest(testDispatcher) {
        val viewModel = DayDetailViewModel(favoritesRepository)

        viewModel.initialize(testCity, initialFavorite = false, ActivityType.SURFING)

        val state = viewModel.uiState.value
        assertEquals(ActivityType.SURFING, state.selectedActivity)
        assertTrue(state.isFavorite)
    }

    @Test
    fun `isBestDay follows the selected activity`() = runTest(testDispatcher) {
        val viewModel = DayDetailViewModel(favoritesRepository)
        viewModel.initialize(
            testCity,
            initialFavorite = false,
            ActivityType.SKIING,
            bestForActivities = setOf(ActivityType.SURFING),
        )

        assertEquals(false, viewModel.uiState.value.isBestDay)

        viewModel.onActivitySelected(ActivityType.SURFING)

        assertEquals(true, viewModel.uiState.value.isBestDay)
    }

    @Test
    fun `onActivitySelected updates selected activity in state`() = runTest(testDispatcher) {
        val viewModel = DayDetailViewModel(favoritesRepository)
        viewModel.initialize(testCity, initialFavorite = false, ActivityType.SKIING)

        viewModel.onActivitySelected(ActivityType.INDOOR_SIGHTSEEING)

        assertEquals(
            ActivityType.INDOOR_SIGHTSEEING,
            viewModel.uiState.value.selectedActivity,
        )
    }

    @Test
    fun `initialize only runs once so duplicate favourite collectors are not launched`() =
        runTest(testDispatcher) {
            val viewModel = DayDetailViewModel(favoritesRepository)

            viewModel.initialize(testCity, initialFavorite = false, ActivityType.SKIING)
            viewModel.initialize(testCity, initialFavorite = false, ActivityType.SURFING)

            assertEquals(ActivityType.SKIING, viewModel.uiState.value.selectedActivity)
            coVerify(exactly = 1) { favoritesRepository.isFavorite(testCity.id) }
        }

    @Test
    fun `toggleFavorite delegates to repository for initialized city`() =
        runTest(testDispatcher) {
            val viewModel = DayDetailViewModel(favoritesRepository)
            viewModel.initialize(testCity, initialFavorite = false, ActivityType.SKIING)

            viewModel.toggleFavorite()

            coVerify { favoritesRepository.toggleFavorite(testCity) }
        }
}
