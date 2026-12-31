package com.adonis.activityweatherforecast.data.mapper

import com.adonis.activityweatherforecast.data.dto.ForecastResponseDto
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.Forecast
import com.adonis.activityweatherforecast.domain.model.SuitabilityCalculator
import kotlinx.datetime.LocalDate

fun ForecastResponseDto.toDomain(city: City): Forecast {
    val dailyWeather = daily.time.indices.map { index ->
        val temperatureMax = daily.temperatureMax.getOrNull(index) ?: 0.0
        val temperatureMin = daily.temperatureMin.getOrNull(index) ?: 0.0
        val precipitationProbability = daily.precipitationProbability?.getOrNull(index) ?: 0
        val precipitationSum = daily.precipitationSum.getOrNull(index) ?: 0.0
        val windSpeedMax = daily.windSpeedMax.getOrNull(index) ?: 0.0
        val uvIndexMax = daily.uvIndexMax.getOrNull(index) ?: 0.0
        val cloudCoverAvg = daily.cloudCoverMean.getOrNull(index) ?: 0
        val snowfallSum = daily.snowfallSum.getOrNull(index) ?: 0.0
        val weatherCode = daily.weatherCode.getOrNull(index) ?: 0

        DailyWeather(
            date = LocalDate.parse(daily.time[index]),
            temperatureMax = temperatureMax,
            temperatureMin = temperatureMin,
            precipitationProbability = precipitationProbability,
            precipitationSum = precipitationSum,
            windSpeedMax = windSpeedMax,
            uvIndexMax = uvIndexMax,
            cloudCoverAvg = cloudCoverAvg,
            snowfallSum = snowfallSum,
            weatherCode = weatherCode,
            suitabilityScores = SuitabilityCalculator.calculateScores(
                temperatureMax = temperatureMax,
                temperatureMin = temperatureMin,
                precipitationProbability = precipitationProbability,
                windSpeedMax = windSpeedMax,
                uvIndexMax = uvIndexMax,
                cloudCoverAvg = cloudCoverAvg,
                snowfallSum = snowfallSum,
            ),
        )
    }
    return Forecast(city = city, dailyWeather = dailyWeather)
}
