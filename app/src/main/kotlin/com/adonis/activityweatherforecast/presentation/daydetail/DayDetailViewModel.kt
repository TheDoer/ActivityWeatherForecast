package com.adonis.activityweatherforecast.presentation.daydetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DayDetailViewModel @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DayDetailUiState())
    val uiState: StateFlow<DayDetailUiState> = _uiState.asStateFlow()

    private var city: City? = null
    private var initialized = false

    fun initialize(
        city: City,
        initialFavorite: Boolean,
        initialActivity: ActivityType,
        bestForActivities: Set<ActivityType> = emptySet(),
    ) {
        if (initialized) {
            return
        }
        initialized = true
        this.city = city
        _uiState.update {
            it.copy(
                selectedActivity = initialActivity,
                isFavorite = initialFavorite,
                bestForActivities = bestForActivities
            )
        }

        viewModelScope.launch {
            favoritesRepository.isFavorite(city.id).collect { favorite ->
                _uiState.update { it.copy(isFavorite = favorite) }
            }
        }
    }

    fun onActivitySelected(activityType: ActivityType) {
        _uiState.update { it.copy(selectedActivity = activityType) }
    }

    fun toggleFavorite() {
        city?.let { currentCity ->
            viewModelScope.launch {
                favoritesRepository.toggleFavorite(currentCity)
            }
        }
    }
}
