package com.adonis.activityweatherforecast.domain.repository

import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result

/**
 * Repository interface for city search operations.
 */
interface CityRepository {
    suspend fun searchCities(query: String): Result<List<City>>
}
