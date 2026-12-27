package com.adonis.activityweatherforecast.presentation.forecast

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.usecase.GetForecastUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val getForecastUseCase: GetForecastUseCase,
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
        fetchForecast(city)
    }

    fun onActivitySelected(activityType: ActivityType) {
        _uiState.update { it.copy(selectedActivity = activityType) }
    }

    fun onRetry() {
        currentCity?.let { fetchForecast(it) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun fetchForecast(city: City) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = getForecastUseCase(city)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            city = result.data.city,
                            dailyWeather = result.data.dailyWeather,
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(errorMessage = result.message, isLoading = false)
                    }
                }
            }
        }
    }
}
