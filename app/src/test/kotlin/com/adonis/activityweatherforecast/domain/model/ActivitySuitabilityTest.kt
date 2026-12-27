package com.adonis.activityweatherforecast.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ActivitySuitabilityTest {

    @Test
    fun `creates suitability with valid score`() {
        val suitability = ActivitySuitability(ActivityType.SKIING, 75)

        assertEquals(ActivityType.SKIING, suitability.activityType)
        assertEquals(75, suitability.score)
    }

    @Test
    fun `rating is derived from score`() {
        assertEquals(SuitabilityRating.EXCELLENT, ActivitySuitability(ActivityType.SKIING, 85).rating)
        assertEquals(SuitabilityRating.GOOD, ActivitySuitability(ActivityType.SKIING, 65).rating)
        assertEquals(SuitabilityRating.FAIR, ActivitySuitability(ActivityType.SKIING, 45).rating)
        assertEquals(SuitabilityRating.POOR, ActivitySuitability(ActivityType.SKIING, 25).rating)
    }

    @Test
    fun `normalizedScore returns value between 0 and 1`() {
        assertEquals(0.75f, ActivitySuitability(ActivityType.SURFING, 75).normalizedScore)
        assertEquals(0.0f, ActivitySuitability(ActivityType.SURFING, 0).normalizedScore)
        assertEquals(1.0f, ActivitySuitability(ActivityType.SURFING, 100).normalizedScore)
    }

    @Test
    fun `throws exception for score below 0`() {
        assertThrows<IllegalArgumentException> {
            ActivitySuitability(ActivityType.SKIING, -1)
        }
    }

    @Test
    fun `throws exception for score above 100`() {
        assertThrows<IllegalArgumentException> {
            ActivitySuitability(ActivityType.SKIING, 101)
        }
    }

    @Test
    fun `accepts boundary scores 0 and 100`() {
        val minSuitability = ActivitySuitability(ActivityType.SKIING, 0)
        val maxSuitability = ActivitySuitability(ActivityType.SKIING, 100)

        assertEquals(0, minSuitability.score)
        assertEquals(100, maxSuitability.score)
    }
}
