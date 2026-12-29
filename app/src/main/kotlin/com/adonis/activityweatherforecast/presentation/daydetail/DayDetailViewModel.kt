package com.adonis.activityweatherforecast.presentation.daydetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DayDetailViewModel @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private var city: City? = null

    fun initialize(city: City, initialFavorite: Boolean) {
        this.city = city
        _isFavorite.value = initialFavorite

        viewModelScope.launch {
            favoritesRepository.isFavorite(city.id).collect { favorite ->
                _isFavorite.value = favorite
            }
        }
    }

    fun toggleFavorite() {
        city?.let { c ->
            viewModelScope.launch {
                favoritesRepository.toggleFavorite(c)
            }
        }
    }
}
