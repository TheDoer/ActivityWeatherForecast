package com.adonis.activityweatherforecast.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import com.adonis.activityweatherforecast.domain.usecase.SearchCitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCitiesUseCase: SearchCitiesUseCase,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState.Initial)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)

    init {
        observeSearchQuery()
        observeFavorites()
    }

    @OptIn(FlowPreview::class)
    private fun observeSearchQuery() {
        searchQueryFlow
            .debounce(DEBOUNCE_MILLIS.milliseconds)
            .distinctUntilChanged()
            .onEach { query -> performSearch(query) }
            .launchIn(viewModelScope)
    }

    private fun observeFavorites() {
        favoritesRepository.getFavorites()
            .onEach { favorites ->
                _uiState.update { it.copy(favorites = favorites) }
            }
            .launchIn(viewModelScope)
    }

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query, error = null) }

        if (query.isBlank()) {
            _uiState.update { it.copy(cities = emptyList(), isLoading = false) }
        } else {
            searchQueryFlow.tryEmit(query)
        }
    }

    fun onCitySelected(city: City) {
        // Navigation handled by the UI layer via callback
    }

    fun onRetry() {
        val currentQuery = _uiState.value.query
        if (currentQuery.isNotBlank()) {
            viewModelScope.launch {
                performSearch(currentQuery)
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun removeFavorite(cityId: Long) {
        viewModelScope.launch {
            favoritesRepository.removeFavorite(cityId)
        }
    }

    private suspend fun performSearch(query: String) {
        if (query.length < 2) {
            _uiState.update { it.copy(cities = emptyList(), isLoading = false) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        when (val result = searchCitiesUseCase(query)) {
            is Result.Success -> {
                if (_uiState.value.query == query) {
                    _uiState.update {
                        it.copy(cities = result.data, isLoading = false)
                    }
                }
            }
            is Result.Error -> {
                if (_uiState.value.query == query) {
                    _uiState.update {
                        it.copy(error = result.error, isLoading = false)
                    }
                }
            }
        }
    }

    companion object {
        private const val DEBOUNCE_MILLIS = 300L
    }
}
