package com.adonis.activityweatherforecast.data.repository

import com.adonis.activityweatherforecast.data.api.GeocodingApi
import com.adonis.activityweatherforecast.data.mapper.toDomain
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.CityRepository
import com.adonis.activityweatherforecast.util.logging.Log
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class CityRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApi,
) : CityRepository {

    override suspend fun searchCities(query: String): Result<List<City>> {
        return try {
            val response = geocodingApi.searchCities(name = query)
            val cities = response.results?.toDomain() ?: emptyList()
            Result.Success(cities)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error("City search failed", e)
            Result.fromException(e)
        }
    }
}
