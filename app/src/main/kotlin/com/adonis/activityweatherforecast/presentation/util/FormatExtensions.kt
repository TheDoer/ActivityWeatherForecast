package com.adonis.activityweatherforecast.presentation.util

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

fun Double.formatTemperature(): String = "${roundToInt()}°C"

fun Double.formatTemperatureRange(min: Double): String = "${min.roundToInt()}°/${roundToInt()}°"

fun Double.formatWindSpeed(): String = "${roundToInt()} km/h"

fun Int.formatPrecipitationChance(): String = "$this%"

fun Int.formatCloudCover(): String = "$this%"

fun Double.formatPrecipitation(): String = "$this mm"

fun Double.formatUvIndex(): String = "UV ${roundToInt()}"

fun LocalDate.formatDayName(): String {
    return toJavaLocalDate().dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
}

fun LocalDate.formatShortDate(): String {
    return toJavaLocalDate().format(DateTimeFormatter.ofPattern("MMM d"))
}

fun Instant.formatRelativeTime(): String {
    val now = Clock.System.now()
    val diffSeconds = (now - this).inWholeSeconds

    return when {
        diffSeconds < 60 -> "just now"
        diffSeconds < 3600 -> "${diffSeconds / 60}m ago"
        diffSeconds < 86400 -> "${diffSeconds / 3600}h ago"
        else -> "${diffSeconds / 86400}d ago"
    }
}

/**
 * Returns the relative time components for use with string resources.
 * Call site should use stringResource with the appropriate format string.
 */
fun Instant.getRelativeTimeComponents(): RelativeTime {
    val now = Clock.System.now()
    val diffSeconds = (now - this).inWholeSeconds

    return when {
        diffSeconds < 60 -> RelativeTime.JustNow
        diffSeconds < 3600 -> RelativeTime.MinutesAgo((diffSeconds / 60).toInt())
        diffSeconds < 86400 -> RelativeTime.HoursAgo((diffSeconds / 3600).toInt())
        else -> RelativeTime.DaysAgo((diffSeconds / 86400).toInt())
    }
}

sealed class RelativeTime {
    data object JustNow : RelativeTime()
    data class MinutesAgo(val minutes: Int) : RelativeTime()
    data class HoursAgo(val hours: Int) : RelativeTime()
    data class DaysAgo(val days: Int) : RelativeTime()
}
