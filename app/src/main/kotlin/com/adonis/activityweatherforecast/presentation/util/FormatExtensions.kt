package com.adonis.activityweatherforecast.presentation.util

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

fun Double.formatPrecipitation(): String = "$this mm"

fun Double.formatUvIndex(): String = "UV ${roundToInt()}"

fun LocalDate.formatDayName(): String {
    return toJavaLocalDate().dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
}

fun LocalDate.formatShortDate(): String {
    return toJavaLocalDate().format(DateTimeFormatter.ofPattern("MMM d"))
}
