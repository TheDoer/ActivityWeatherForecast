package com.adonis.activityweatherforecast.data.mapper

import com.adonis.activityweatherforecast.data.dto.ForecastResponseDto
import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.Forecast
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
            suitabilityScores = calculateSuitabilityScores(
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

private fun calculateSuitabilityScores(
    temperatureMax: Double,
    temperatureMin: Double,
    precipitationProbability: Int,
    windSpeedMax: Double,
    uvIndexMax: Double,
    cloudCoverAvg: Int,
    snowfallSum: Double,
): Map<ActivityType, ActivitySuitability> {
    return mapOf(
        ActivityType.SKIING to ActivitySuitability(
            activityType = ActivityType.SKIING,
            score = calculateSkiingScore(temperatureMax, snowfallSum, windSpeedMax),
        ),
        ActivityType.SURFING to ActivitySuitability(
            activityType = ActivityType.SURFING,
            score = calculateSurfingScore(temperatureMax, windSpeedMax, precipitationProbability),
        ),
        ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(
            activityType = ActivityType.OUTDOOR_SIGHTSEEING,
            score = calculateOutdoorScore(
                temperatureMax,
                temperatureMin,
                precipitationProbability,
                windSpeedMax,
                uvIndexMax,
                cloudCoverAvg,
            ),
        ),
        ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(
            activityType = ActivityType.INDOOR_SIGHTSEEING,
            score = calculateIndoorScore(precipitationProbability, cloudCoverAvg),
        ),
    )
}

/**
 * Skiing: Best with cold temps (< 5°C), snow, low wind.
 *
 * Without fresh snowfall, skiing conditions are poor regardless of temperature.
 * The API provides snowfall (new snow) but not snow depth (existing snow on ground),
 * so we require fresh snowfall for good scores.
 */
private fun calculateSkiingScore(tempMax: Double, snowfall: Double, wind: Double): Int {
    // No fresh snow means poor skiing conditions (max score 20)
    if (snowfall < 1.0) {
        return calculateSkiingScoreWithoutSnow(tempMax, wind)
    }

    var score = 0

    // Temperature: ideal -10 to 0°C
    score += when {
        tempMax < -10 -> 20
        tempMax < 0 -> 30
        tempMax < 5 -> 25
        tempMax < 10 -> 10
        else -> 0
    }

    // Snowfall: more is better (only reached if snowfall >= 1cm)
    score += when {
        snowfall > 20 -> 40
        snowfall > 10 -> 35
        snowfall > 5 -> 30
        else -> 20
    }

    // Wind: lower is better
    score += when {
        wind < 10 -> 30
        wind < 20 -> 25
        wind < 30 -> 15
        wind < 40 -> 5
        else -> 0
    }

    return score.coerceIn(0, 100)
}

/**
 * Calculates skiing score when there's no fresh snowfall.
 * Maximum possible score is 20 (Poor rating) since you can't ski without snow.
 */
private fun calculateSkiingScoreWithoutSnow(tempMax: Double, wind: Double): Int {
    var score = 0

    // Some points for cold temps (snow preservation potential)
    score += when {
        tempMax < 0 -> 10
        tempMax < 5 -> 5
        else -> 0
    }

    // Some points for calm conditions
    score += when {
        wind < 15 -> 10
        wind < 25 -> 5
        else -> 0
    }

    // Cap at 20 (Poor) - no snow means poor conditions
    return score.coerceIn(0, 20)
}

/**
 * Surfing: Best with moderate wind (15-25 km/h), warm temps, no rain
 */
private fun calculateSurfingScore(tempMax: Double, wind: Double, precipitation: Int): Int {
    var score = 0

    // Temperature: ideal 20-30°C
    score += when {
        tempMax in 20.0..30.0 -> 30
        tempMax in 15.0..20.0 || tempMax in 30.0..35.0 -> 20
        tempMax in 10.0..15.0 -> 10
        else -> 0
    }

    // Wind: ideal 15-25 km/h for waves
    score += when {
        wind in 15.0..25.0 -> 40
        wind in 10.0..15.0 || wind in 25.0..35.0 -> 30
        wind in 5.0..10.0 || wind in 35.0..45.0 -> 15
        else -> 5
    }

    // Precipitation: less is better
    score += when {
        precipitation < 10 -> 30
        precipitation < 30 -> 20
        precipitation < 50 -> 10
        else -> 0
    }

    return score.coerceIn(0, 100)
}

/**
 * Outdoor sightseeing: Best with pleasant weather overall
 */
private fun calculateOutdoorScore(
    tempMax: Double,
    tempMin: Double,
    precipitation: Int,
    wind: Double,
    uvIndex: Double,
    cloudCover: Int,
): Int {
    var score = 0

    // Temperature: ideal 18-26°C
    val avgTemp = (tempMax + tempMin) / 2
    score += when {
        avgTemp in 18.0..26.0 -> 25
        avgTemp in 14.0..18.0 || avgTemp in 26.0..30.0 -> 20
        avgTemp in 10.0..14.0 || avgTemp in 30.0..35.0 -> 10
        else -> 0
    }

    // Precipitation: less is better
    score += when {
        precipitation < 10 -> 25
        precipitation < 25 -> 20
        precipitation < 50 -> 10
        else -> 0
    }

    // Wind: lower is better
    score += when {
        wind < 15 -> 20
        wind < 25 -> 15
        wind < 35 -> 10
        else -> 0
    }

    // UV Index: moderate is best (3-6)
    score += when {
        uvIndex in 3.0..6.0 -> 15
        uvIndex in 1.0..3.0 || uvIndex in 6.0..8.0 -> 10
        else -> 5
    }

    // Cloud cover: some clouds are nice
    score += when {
        cloudCover in 10..40 -> 15
        cloudCover < 10 -> 10
        cloudCover in 40..70 -> 10
        else -> 5
    }

    return score.coerceIn(0, 100)
}

/**
 * Indoor sightseeing: Better when outdoor conditions are poor
 */
private fun calculateIndoorScore(precipitation: Int, cloudCover: Int): Int {
    var score = 50 // Base score - indoor is always decent

    // High precipitation makes indoor better
    score += when {
        precipitation > 70 -> 30
        precipitation > 50 -> 25
        precipitation > 30 -> 15
        precipitation > 10 -> 5
        else -> 0
    }

    // High cloud cover makes indoor better
    score += when {
        cloudCover > 80 -> 20
        cloudCover > 60 -> 15
        cloudCover > 40 -> 10
        else -> 0
    }

    return score.coerceIn(0, 100)
}
