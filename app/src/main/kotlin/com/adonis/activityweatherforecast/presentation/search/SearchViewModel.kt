package com.adonis.activityweatherforecast.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import com.adonis.activityweatherforecast.domain.usecase.SearchCitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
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

    private val searchQueryFlow = MutableSharedFlow<SearchRequest>(extraBufferCapacity = 1)

    init {
        observeSearchQuery()
        observeFavorites()
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun observeSearchQuery() {
        searchQueryFlow
            .debounce(DEBOUNCE_MILLIS.milliseconds)
            .distinctUntilChanged { previous, current ->
                previous.query == current.query && !current.force
            }
            .flatMapLatest { request -> search(request.query) }
            .onEach { (query, result) -> applySearchResult(query, result) }
            .launchIn(viewModelScope)
    }

    private fun search(query: String) = flow {
        if (query.length < MIN_QUERY_LENGTH) {
            emit(query to null)
            return@flow
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        emit(query to searchCitiesUseCase(query))
    }

    private fun applySearchResult(query: String, result: Result<List<City>>?) {
        if (_uiState.value.query != query) {
            return
        }

        if (result == null) {
            _uiState.update { it.copy(cities = emptyList(), isLoading = false) }
            return
        }

        when (result) {
            is Result.Success -> {
                _uiState.update {
                    it.copy(cities = result.data, isLoading = false)
                }
            }
            is Result.Error -> {
                _uiState.update {
                    it.copy(error = result.error, isLoading = false)
                }
            }
        }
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
        searchQueryFlow.tryEmit(SearchRequest(query))
    }

    fun onRetry() {
        val currentQuery = _uiState.value.query
        if (currentQuery.isNotBlank()) {
            searchQueryFlow.tryEmit(SearchRequest(currentQuery, force = true))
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

    private data class SearchRequest(
        val query: String,
        val force: Boolean = false,
    )

    companion object {
        private const val DEBOUNCE_MILLIS = 300L
        private const val MIN_QUERY_LENGTH = 2
    }
}
