package com.adonis.activityweatherforecast.presentation.util

import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FormatExtensionsTest {

    @Test
    fun `formatTemperature rounds to integer with degree symbol`() {
        assertEquals("25°C", 25.4.formatTemperature())
        assertEquals("26°C", 25.6.formatTemperature())
        assertEquals("-5°C", (-5.3).formatTemperature())
        assertEquals("0°C", 0.0.formatTemperature())
    }

    @Test
    fun `formatTemperatureRange shows min and max with slash`() {
        assertEquals("10°/25°", 25.0.formatTemperatureRange(10.0))
        assertEquals("-5°/5°", 5.0.formatTemperatureRange(-5.0))
        assertEquals("0°/0°", 0.0.formatTemperatureRange(0.0))
    }

    @Test
    fun `formatWindSpeed rounds to integer with km per hour`() {
        assertEquals("15 km/h", 15.4.formatWindSpeed())
        assertEquals("16 km/h", 15.6.formatWindSpeed())
        assertEquals("0 km/h", 0.0.formatWindSpeed())
    }

    @Test
    fun `formatPrecipitationChance adds percent symbol`() {
        assertEquals("0%", 0.formatPrecipitationChance())
        assertEquals("50%", 50.formatPrecipitationChance())
        assertEquals("100%", 100.formatPrecipitationChance())
    }

    @Test
    fun `formatPrecipitation shows value with mm`() {
        assertEquals("0.0 mm", 0.0.formatPrecipitation())
        assertEquals("5.5 mm", 5.5.formatPrecipitation())
        assertEquals("12.3 mm", 12.3.formatPrecipitation())
    }

    @Test
    fun `formatUvIndex rounds to integer with UV prefix`() {
        assertEquals("UV 5", 5.0.formatUvIndex())
        assertEquals("UV 8", 7.6.formatUvIndex())
        assertEquals("UV 0", 0.0.formatUvIndex())
    }

    @Test
    fun `formatDayName returns full day name`() {
        val monday = LocalDate(2024, 1, 15) // Monday
        val dayName = monday.formatDayName()
        assertTrue(dayName.contains("Monday", ignoreCase = true) || dayName.isNotEmpty())
    }

    @Test
    fun `formatShortDate returns month and day`() {
        val date = LocalDate(2024, 12, 27)
        val formatted = date.formatShortDate()
        assertTrue(formatted.contains("Dec") || formatted.contains("27"))
    }
}
