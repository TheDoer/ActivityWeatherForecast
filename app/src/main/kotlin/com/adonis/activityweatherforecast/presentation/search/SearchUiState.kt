package com.adonis.activityweatherforecast.presentation.search

import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City

data class SearchUiState(
    val query: String = "",
    val cities: List<City> = emptyList(),
    val favorites: List<City> = emptyList(),
    val isLoading: Boolean = false,
    val error: AppError? = null,
) {
    val showEmptyState: Boolean
        get() = query.length >= 2 && cities.isEmpty() && !isLoading && error == null

    val showResults: Boolean
        get() = cities.isNotEmpty()

    val showFavorites: Boolean
        get() = query.isEmpty() && favorites.isNotEmpty() && error == null

    companion object {
        val Initial = SearchUiState()
    }
}
