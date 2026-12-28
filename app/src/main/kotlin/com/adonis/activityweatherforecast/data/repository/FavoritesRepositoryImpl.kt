package com.adonis.activityweatherforecast.data.repository

import com.adonis.activityweatherforecast.data.local.dao.FavoriteCityDao
import com.adonis.activityweatherforecast.data.local.mapper.toCity
import com.adonis.activityweatherforecast.data.local.mapper.toFavoriteCityEntity
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteCityDao: FavoriteCityDao,
) : FavoritesRepository {

    override fun getFavorites(): Flow<List<City>> =
        favoriteCityDao.getAllFavorites().map { entities ->
            entities.map { it.toCity() }
        }

    override fun isFavorite(cityId: Long): Flow<Boolean> =
        favoriteCityDao.isFavorite(cityId)

    override suspend fun addFavorite(city: City) {
        favoriteCityDao.insert(city.toFavoriteCityEntity())
    }

    override suspend fun removeFavorite(cityId: Long) {
        favoriteCityDao.deleteById(cityId)
    }

    override suspend fun toggleFavorite(city: City) {
        if (favoriteCityDao.isFavoriteSync(city.id)) {
            favoriteCityDao.deleteById(city.id)
        } else {
            favoriteCityDao.insert(city.toFavoriteCityEntity())
        }
    }
}
