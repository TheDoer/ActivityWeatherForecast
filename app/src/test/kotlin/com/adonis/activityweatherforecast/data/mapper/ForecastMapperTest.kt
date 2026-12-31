package com.adonis.activityweatherforecast.data.mapper

import com.adonis.activityweatherforecast.data.dto.DailyDto
import com.adonis.activityweatherforecast.data.dto.ForecastResponseDto
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ForecastMapperTest {

    private val testCity = City(
        id = 1,
        name = "Cape Town",
        country = "South Africa",
        admin1 = "Western Cape",
        latitude = -33.9249,
        longitude = 18.4241,
    )

    @Test
    fun `maps ForecastResponseDto to Forecast correctly`() {
        val dto = createForecastDto(days = 3)

        val forecast = dto.toDomain(testCity)

        assertEquals(testCity, forecast.city)
        assertEquals(3, forecast.dailyWeather.size)
    }

    @Test
    fun `parses dates correctly`() {
        val dto = createForecastDto(days = 1)

        val forecast = dto.toDomain(testCity)

        assertEquals(LocalDate(2024, 1, 1), forecast.dailyWeather[0].date)
    }

    @Test
    fun `maps weather data correctly`() {
        val dto = createForecastDto(days = 1)

        val forecast = dto.toDomain(testCity)
        val day = forecast.dailyWeather[0]

        assertEquals(25.0, day.temperatureMax)
        assertEquals(15.0, day.temperatureMin)
        assertEquals(20, day.precipitationProbability)
        assertEquals(0.5, day.precipitationSum)
        assertEquals(15.0, day.windSpeedMax)
        assertEquals(5.0, day.uvIndexMax)
        assertEquals(30, day.cloudCoverAvg)
        assertEquals(0.0, day.snowfallSum)
        assertEquals(1, day.weatherCode)
    }

    @Test
    fun `calculates suitability scores for all activity types`() {
        val dto = createForecastDto(days = 1)

        val forecast = dto.toDomain(testCity)
        val day = forecast.dailyWeather[0]

        assertTrue(day.suitabilityScores.containsKey(ActivityType.SKIING))
        assertTrue(day.suitabilityScores.containsKey(ActivityType.SURFING))
        assertTrue(day.suitabilityScores.containsKey(ActivityType.OUTDOOR_SIGHTSEEING))
        assertTrue(day.suitabilityScores.containsKey(ActivityType.INDOOR_SIGHTSEEING))
    }

    @Test
    fun `skiing score is low for warm weather without snow`() {
        val dto = createForecastDto(
            days = 1,
            tempMax = 25.0,
            snowfall = 0.0,
        )

        val forecast = dto.toDomain(testCity)
        val skiingScore = forecast.dailyWeather[0].getSuitability(ActivityType.SKIING).score

        assertTrue(skiingScore < 50, "Skiing score should be low for warm weather: $skiingScore")
    }

    @Test
    fun `skiing score is capped at 20 when no fresh snowfall`() {
        // Even with ideal cold temperature and low wind, no snow means poor skiing
        val dto = createForecastDto(
            days = 1,
            tempMax = -5.0,
            snowfall = 0.0,
            wind = 5.0,
        )

        val forecast = dto.toDomain(testCity)
        val skiingScore = forecast.dailyWeather[0].getSuitability(ActivityType.SKIING).score

        assertTrue(
            skiingScore <= 20,
            "Skiing score must be <= 20 without snow, but was $skiingScore"
        )
    }

    @Test
    fun `skiing score allows good rating with minimal fresh snow`() {
        // 1cm+ of fresh snow should unlock higher scores
        val dto = createForecastDto(
            days = 1,
            tempMax = -5.0,
            snowfall = 2.0,
            wind = 5.0,
        )

        val forecast = dto.toDomain(testCity)
        val skiingScore = forecast.dailyWeather[0].getSuitability(ActivityType.SKIING).score

        assertTrue(
            skiingScore > 20,
            "Skiing score should be > 20 with 2cm snowfall, but was $skiingScore"
        )
    }

    @Test
    fun `skiing score is high for cold weather with snow`() {
        val dto = createForecastDto(
            days = 1,
            tempMax = -5.0,
            snowfall = 15.0,
            wind = 10.0,
        )

        val forecast = dto.toDomain(testCity)
        val skiingScore = forecast.dailyWeather[0].getSuitability(ActivityType.SKIING).score

        assertTrue(skiingScore >= 70, "Skiing score should be high for cold snowy weather: $skiingScore")
    }

    @Test
    fun `outdoor sightseeing score is high for pleasant weather`() {
        val dto = createForecastDto(
            days = 1,
            tempMax = 24.0,
            tempMin = 18.0,
            precipitation = 5,
            wind = 10.0,
            uvIndex = 4.0,
            cloudCover = 25,
        )

        val forecast = dto.toDomain(testCity)
        val outdoorScore = forecast.dailyWeather[0].getSuitability(ActivityType.OUTDOOR_SIGHTSEEING).score

        assertTrue(outdoorScore >= 70, "Outdoor score should be high for pleasant weather: $outdoorScore")
    }

    @Test
    fun `indoor sightseeing score increases with bad weather`() {
        val goodWeatherDto = createForecastDto(days = 1, precipitation = 5, cloudCover = 20)
        val badWeatherDto = createForecastDto(days = 1, precipitation = 80, cloudCover = 90)

        val goodWeatherScore = goodWeatherDto.toDomain(testCity)
            .dailyWeather[0].getSuitability(ActivityType.INDOOR_SIGHTSEEING).score
        val badWeatherScore = badWeatherDto.toDomain(testCity)
            .dailyWeather[0].getSuitability(ActivityType.INDOOR_SIGHTSEEING).score

        assertTrue(
            badWeatherScore > goodWeatherScore,
            "Indoor score should be higher in bad weather: good=$goodWeatherScore, bad=$badWeatherScore"
        )
    }

    @Test
    fun `null precipitation probability maps to zero`() {
        val base = createForecastDto(days = 1)
        val dto = base.copy(daily = base.daily.copy(precipitationProbability = null))

        val day = dto.toDomain(testCity).dailyWeather[0]

        assertEquals(0, day.precipitationProbability)
    }

    @Test
    fun `null elements in daily arrays map to defaults`() {
        val base = createForecastDto(days = 1)
        val dto = base.copy(
            daily = base.daily.copy(
                temperatureMax = listOf(null),
                precipitationProbability = listOf(null),
                windSpeedMax = listOf(null),
                weatherCode = listOf(null),
            )
        )

        val day = dto.toDomain(testCity).dailyWeather[0]

        assertEquals(0.0, day.temperatureMax)
        assertEquals(0, day.precipitationProbability)
        assertEquals(0.0, day.windSpeedMax)
        assertEquals(0, day.weatherCode)
    }

    @Test
    fun `arrays shorter than time map missing days to defaults`() {
        val base = createForecastDto(days = 3)
        val dto = base.copy(
            daily = base.daily.copy(
                temperatureMax = listOf(25.0),
                snowfallSum = listOf(0.0),
            )
        )

        val forecast = dto.toDomain(testCity)

        assertEquals(3, forecast.dailyWeather.size)
        assertEquals(25.0, forecast.dailyWeather[0].temperatureMax)
        assertEquals(0.0, forecast.dailyWeather[1].temperatureMax)
        assertEquals(0.0, forecast.dailyWeather[2].snowfallSum)
    }

    private fun createForecastDto(
        days: Int,
        tempMax: Double = 25.0,
        tempMin: Double = 15.0,
        precipitation: Int = 20,
        wind: Double = 15.0,
        uvIndex: Double = 5.0,
        cloudCover: Int = 30,
        snowfall: Double = 0.0,
    ): ForecastResponseDto {
        return ForecastResponseDto(
            latitude = testCity.latitude,
            longitude = testCity.longitude,
            timezone = "Africa/Johannesburg",
            daily = DailyDto(
                time = (0 until days).map { "2024-01-0${it + 1}" },
                temperatureMax = List(days) { tempMax },
                temperatureMin = List(days) { tempMin },
                precipitationProbability = List(days) { precipitation },
                precipitationSum = List(days) { 0.5 },
                windSpeedMax = List(days) { wind },
                uvIndexMax = List(days) { uvIndex },
                cloudCoverMean = List(days) { cloudCover },
                snowfallSum = List(days) { snowfall },
                weatherCode = List(days) { 1 },
            ),
        )
    }
}
