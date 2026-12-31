package com.adonis.activityweatherforecast.presentation.forecast

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import com.adonis.activityweatherforecast.domain.usecase.GetForecastUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import javax.inject.Inject

@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val getForecastUseCase: GetForecastUseCase,
    private val favoritesRepository: FavoritesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForecastUiState.Initial)
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    private var currentCity: City? = null

    fun loadForecast(city: City) {
        if (currentCity == city && _uiState.value.dailyWeather.isNotEmpty()) {
            return
        }
        currentCity = city
        observeFavoriteStatus(city.id)
        fetchForecast(city)
    }

    fun onActivitySelected(activityType: ActivityType) {
        _uiState.update { it.copy(selectedActivity = activityType) }
    }

    fun onSortOrderSelected(sortOrder: ForecastSortOrder) {
        _uiState.update { it.copy(sortOrder = sortOrder) }
    }

    fun onRetry() {
        currentCity?.let { fetchForecast(it) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun toggleFavorite() {
        currentCity?.let { city ->
            viewModelScope.launch {
                favoritesRepository.toggleFavorite(city)
            }
        }
    }

    fun onRefresh() {
        currentCity?.let { city ->
            viewModelScope.launch {
                _uiState.update { it.copy(isRefreshing = true) }

                when (val result = getForecastUseCase(city)) {
                    is Result.Success -> {
                        _uiState.update {
                            it.copy(
                                city = result.data.city,
                                dailyWeather = result.data.dailyWeather,
                                isRefreshing = false,
                                error = null,
                                lastUpdated = Clock.System.now()
                            )
                        }
                    }
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(error = result.error, isRefreshing = false)
                        }
                    }
                }
            }
        }
    }

    private fun observeFavoriteStatus(cityId: Long) {
        favoritesRepository.isFavorite(cityId)
            .onEach { isFavorite ->
                _uiState.update { it.copy(isFavorite = isFavorite) }
            }
            .launchIn(viewModelScope)
    }

    private fun fetchForecast(city: City) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = getForecastUseCase(city)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            city = result.data.city,
                            dailyWeather = result.data.dailyWeather,
                            isLoading = false,
                            lastUpdated = Clock.System.now()
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(error = result.error, isLoading = false)
                    }
                }
            }
        }
    }
}
