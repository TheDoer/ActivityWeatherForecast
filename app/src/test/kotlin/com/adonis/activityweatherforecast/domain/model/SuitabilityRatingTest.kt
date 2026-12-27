package com.adonis.activityweatherforecast.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SuitabilityRatingTest {

    @ParameterizedTest
    @CsvSource(
        "100, EXCELLENT",
        "95, EXCELLENT",
        "80, EXCELLENT",
        "79, GOOD",
        "70, GOOD",
        "60, GOOD",
        "59, FAIR",
        "50, FAIR",
        "40, FAIR",
        "39, POOR",
        "20, POOR",
        "0, POOR",
    )
    fun `fromScore returns correct rating`(score: Int, expectedRating: SuitabilityRating) {
        assertEquals(expectedRating, SuitabilityRating.fromScore(score))
    }

    @Test
    fun `EXCELLENT has correct score range`() {
        assertEquals(80, SuitabilityRating.EXCELLENT.minScore)
        assertEquals(100, SuitabilityRating.EXCELLENT.maxScore)
    }

    @Test
    fun `GOOD has correct score range`() {
        assertEquals(60, SuitabilityRating.GOOD.minScore)
        assertEquals(79, SuitabilityRating.GOOD.maxScore)
    }

    @Test
    fun `FAIR has correct score range`() {
        assertEquals(40, SuitabilityRating.FAIR.minScore)
        assertEquals(59, SuitabilityRating.FAIR.maxScore)
    }

    @Test
    fun `POOR has correct score range`() {
        assertEquals(0, SuitabilityRating.POOR.minScore)
        assertEquals(39, SuitabilityRating.POOR.maxScore)
    }
}
