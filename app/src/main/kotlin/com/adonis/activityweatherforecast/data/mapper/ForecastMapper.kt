package com.adonis.activityweatherforecast.data.mapper

import com.adonis.activityweatherforecast.data.dto.ForecastResponseDto
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.Forecast
import com.adonis.activityweatherforecast.domain.model.SuitabilityCalculator
import kotlinx.datetime.LocalDate

fun ForecastResponseDto.toDomain(city: City): Forecast {
    val dailyWeather = daily.time.indices.map { index ->
        DailyWeather(
            date = LocalDate.parse(daily.time[index]),
            temperatureMax = daily.temperatureMax[index],
            temperatureMin = daily.temperatureMin[index],
            precipitationProbability = daily.precipitationProbability[index],
            precipitationSum = daily.precipitationSum[index],
            windSpeedMax = daily.windSpeedMax[index],
            uvIndexMax = daily.uvIndexMax[index],
            cloudCoverAvg = daily.cloudCoverMean[index],
            snowfallSum = daily.snowfallSum[index],
            weatherCode = daily.weatherCode[index],
            suitabilityScores = SuitabilityCalculator.calculateScores(
                temperatureMax = daily.temperatureMax[index],
                temperatureMin = daily.temperatureMin[index],
                precipitationProbability = daily.precipitationProbability[index],
                windSpeedMax = daily.windSpeedMax[index],
                uvIndexMax = daily.uvIndexMax[index],
                cloudCoverAvg = daily.cloudCoverMean[index],
                snowfallSum = daily.snowfallSum[index],
            ),
        )
    }
    return Forecast(city = city, dailyWeather = dailyWeather)
}
