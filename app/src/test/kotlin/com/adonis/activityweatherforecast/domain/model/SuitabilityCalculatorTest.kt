package com.adonis.activityweatherforecast.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SuitabilityCalculatorTest {

    private fun scores(
        temperatureMax: Double = 22.0,
        temperatureMin: Double = 14.0,
        precipitationProbability: Int = 10,
        windSpeedMax: Double = 12.0,
        uvIndexMax: Double = 5.0,
        cloudCoverAvg: Int = 30,
        snowfallSum: Double = 0.0,
    ): Map<ActivityType, ActivitySuitability> {
        return SuitabilityCalculator.calculateScores(
            temperatureMax = temperatureMax,
            temperatureMin = temperatureMin,
            precipitationProbability = precipitationProbability,
            windSpeedMax = windSpeedMax,
            uvIndexMax = uvIndexMax,
            cloudCoverAvg = cloudCoverAvg,
            snowfallSum = snowfallSum,
        )
    }

    @Test
    fun `factor points sum to total score for every activity`() {
        val result = scores(
            temperatureMax = -2.0,
            temperatureMin = -8.0,
            precipitationProbability = 85,
            windSpeedMax = 17.0,
            uvIndexMax = 1.0,
            cloudCoverAvg = 100,
            snowfallSum = 15.0,
        )

        ActivityType.entries.forEach { activity ->
            val suitability = result.getValue(activity)
            assertEquals(suitability.score, suitability.factors.sumOf { it.points }, activity.name)
        }
    }

    @Test
    fun `every activity has a breakdown and a reason`() {
        val result = scores()

        ActivityType.entries.forEach { activity ->
            assertTrue(result.getValue(activity).factors.isNotEmpty(), activity.name)
        }
        assertEquals(
            SuitabilityReason.OUTDOOR_IDEAL,
            result.getValue(ActivityType.OUTDOOR_SIGHTSEEING).reason,
        )
    }

    @Test
    fun `ideal outdoor day scores 100`() {
        val suitability = scores(
            temperatureMax = 26.0,
            temperatureMin = 18.0,
            precipitationProbability = 0,
            windSpeedMax = 10.0,
            uvIndexMax = 5.0,
            cloudCoverAvg = 25,
        ).getValue(ActivityType.OUTDOOR_SIGHTSEEING)

        assertEquals(100, suitability.score)
        assertEquals(SuitabilityRating.EXCELLENT, suitability.rating)
    }

    @ParameterizedTest
    @CsvSource(
        "0.0, 0",
        "0.9, 0",
        "1.0, 20",
        "6.0, 30",
        "11.0, 35",
        "21.0, 40",
    )
    fun `skiing snowfall factor follows thresholds`(snowfall: Double, expectedPoints: Int) {
        val suitability = scores(
            temperatureMax = -2.0,
            windSpeedMax = 5.0,
            snowfallSum = snowfall,
        ).getValue(ActivityType.SKIING)

        val snowfallFactor = suitability.factors.first { it.factor == SuitabilityFactor.SNOWFALL }
        assertEquals(expectedPoints, snowfallFactor.points)
    }

    @Test
    fun `skiing without fresh snow is capped at 20`() {
        val suitability = scores(
            temperatureMax = -5.0,
            windSpeedMax = 5.0,
            snowfallSum = 0.5,
        ).getValue(ActivityType.SKIING)

        assertEquals(20, suitability.score)
        assertEquals(SuitabilityRating.POOR, suitability.rating)
        assertEquals(SuitabilityReason.SKIING_NO_SNOW, suitability.reason)
    }

    @ParameterizedTest
    @CsvSource(
        "4.9, 5",
        "5.0, 15",
        "14.9, 30",
        "15.0, 40",
        "25.0, 40",
        "25.1, 30",
        "44.9, 15",
        "45.1, 5",
    )
    fun `surfing wind factor follows bands`(wind: Double, expectedPoints: Int) {
        val suitability = scores(
            temperatureMax = 25.0,
            precipitationProbability = 0,
            windSpeedMax = wind,
        ).getValue(ActivityType.SURFING)

        val windFactor = suitability.factors.first { it.factor == SuitabilityFactor.WIND }
        assertEquals(expectedPoints, windFactor.points)
    }

    @Test
    fun `indoor score never drops below its 50 point base`() {
        val suitability = scores(
            precipitationProbability = 0,
            cloudCoverAvg = 0,
        ).getValue(ActivityType.INDOOR_SIGHTSEEING)

        assertEquals(50, suitability.score)
        assertEquals(SuitabilityRating.FAIR, suitability.rating)
    }

    @Test
    fun `indoor score reaches 100 in poor outdoor weather`() {
        val suitability = scores(
            precipitationProbability = 85,
            cloudCoverAvg = 90,
        ).getValue(ActivityType.INDOOR_SIGHTSEEING)

        assertEquals(100, suitability.score)
        assertEquals(SuitabilityReason.INDOOR_RAIN, suitability.reason)
    }

    @ParameterizedTest
    @CsvSource(
        "80, EXCELLENT",
        "79, GOOD",
        "60, GOOD",
        "59, FAIR",
        "40, FAIR",
        "39, POOR",
    )
    fun `rating boundaries are respected`(score: Int, expectedRating: SuitabilityRating) {
        val suitability = ActivitySuitability(ActivityType.SKIING, score)

        assertEquals(expectedRating, suitability.rating)
    }
}
