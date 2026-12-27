package com.adonis.activityweatherforecast.domain.usecase

import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.Result
import com.adonis.activityweatherforecast.domain.repository.CityRepository
import javax.inject.Inject
import kotlin.math.abs

class SearchCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    suspend operator fun invoke(query: String): Result<List<City>> {
        val trimmedQuery = query.trim()
        if (trimmedQuery.length < 2) {
            return Result.Success(emptyList())
        }
        return when (val result = cityRepository.searchCities(trimmedQuery)) {
            is Result.Success -> Result.Success(deduplicateCities(result.data))
            is Result.Error -> result
        }
    }

    private fun deduplicateCities(cities: List<City>): List<City> {
        val seen = mutableSetOf<String>()
        return cities.filter { city ->
            val key = createDeduplicationKey(city)
            seen.add(key)
        }
    }

    private fun createDeduplicationKey(city: City): String {
        val roundedLat = roundToDecimal(city.latitude, 2)
        val roundedLon = roundToDecimal(city.longitude, 2)
        return "${city.name.lowercase()}_${roundedLat}_${roundedLon}"
    }

    private fun roundToDecimal(value: Double, decimals: Int): Double {
        val factor = Math.pow(10.0, decimals.toDouble())
        return Math.round(value * factor) / factor
    }
}
