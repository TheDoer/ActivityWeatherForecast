package com.adonis.activityweatherforecast.domain.repository

import com.adonis.activityweatherforecast.domain.model.City
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun getFavorites(): Flow<List<City>>
    fun isFavorite(cityId: Long): Flow<Boolean>
    suspend fun addFavorite(city: City)
    suspend fun removeFavorite(cityId: Long)
    suspend fun toggleFavorite(city: City)
}
