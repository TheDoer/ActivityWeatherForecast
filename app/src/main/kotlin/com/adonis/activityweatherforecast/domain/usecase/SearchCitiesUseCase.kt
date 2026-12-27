package com.adonis.activityweatherforecast.domain.usecase

import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.CityRepository
import javax.inject.Inject

/**
 * Searches for cities by name with input validation.
 */
class SearchCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    suspend operator fun invoke(query: String): Result<List<City>> {
        val trimmedQuery = query.trim()
        if (trimmedQuery.length < 2) {
            return Result.Success(emptyList())
        }
        return cityRepository.searchCities(trimmedQuery)
    }
}
