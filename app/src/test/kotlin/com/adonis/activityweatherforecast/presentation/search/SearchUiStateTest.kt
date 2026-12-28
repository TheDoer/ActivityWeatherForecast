package com.adonis.activityweatherforecast.presentation.search

import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SearchUiStateTest {

    private val testCity = City(
        id = 2643743,
        name = "London",
        country = "United Kingdom",
        admin1 = "England",
        latitude = 51.5074,
        longitude = -0.1278
    )

    @Test
    fun `showEmptyState is true when query has 2+ chars and no results`() {
        val state = SearchUiState(query = "XY", cities = emptyList(), isLoading = false)

        assertTrue(state.showEmptyState)
    }

    @Test
    fun `showEmptyState is false when query is too short`() {
        val state = SearchUiState(query = "X", cities = emptyList(), isLoading = false)

        assertFalse(state.showEmptyState)
    }

    @Test
    fun `showEmptyState is false when loading`() {
        val state = SearchUiState(query = "XY", cities = emptyList(), isLoading = true)

        assertFalse(state.showEmptyState)
    }

    @Test
    fun `showEmptyState is false when has error`() {
        val state = SearchUiState(query = "XY", cities = emptyList(), error = AppError.Network())

        assertFalse(state.showEmptyState)
    }

    @Test
    fun `showEmptyState is false when has results`() {
        val state = SearchUiState(query = "London", cities = listOf(testCity))

        assertFalse(state.showEmptyState)
    }

    @Test
    fun `showResults is true when cities list is not empty`() {
        val state = SearchUiState(cities = listOf(testCity))

        assertTrue(state.showResults)
    }

    @Test
    fun `showResults is false when cities list is empty`() {
        val state = SearchUiState(cities = emptyList())

        assertFalse(state.showResults)
    }

    @Test
    fun `Initial state has empty defaults`() {
        val state = SearchUiState.Initial

        assertTrue(state.query.isEmpty())
        assertTrue(state.cities.isEmpty())
        assertFalse(state.isLoading)
        assertTrue(state.error == null)
    }
}
