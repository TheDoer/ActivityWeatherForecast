package com.adonis.activityweatherforecast.presentation.forecast

import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import androidx.annotation.StringRes
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.domain.model.SuitabilityRating
import kotlinx.datetime.Instant

data class ForecastUiState(
    val city: City? = null,
    val dailyWeather: List<DailyWeather> = emptyList(),
    val selectedActivity: ActivityType = ActivityType.SKIING,
    val sortOrder: ForecastSortOrder = ForecastSortOrder.BEST_FIRST,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
    val isFavorite: Boolean = false,
    val lastUpdated: Instant? = null,
) {
    val daysChronological: List<DailyWeather>
        get() = dailyWeather.sortedBy { it.date }

    val displayedDays: List<DailyWeather>
        get() = when (sortOrder) {
            ForecastSortOrder.BY_DATE -> daysChronological
            ForecastSortOrder.BEST_FIRST -> daysChronological.sortedWith(
                compareByDescending<DailyWeather> { it.getSuitability(selectedActivity).score }
                    .thenBy { it.date }
            )
        }

    fun bestDayFor(activityType: ActivityType): DailyWeather? {
        return dailyWeather.maxByOrNull { it.getSuitability(activityType).score }
    }

    fun bestActivitiesFor(day: DailyWeather): Set<ActivityType> {
        return ActivityType.entries.filter { bestDayFor(it)?.date == day.date }.toSet()
    }

    fun badgeFor(day: DailyWeather, activityType: ActivityType): BestDayBadge? {
        if (bestDayFor(activityType)?.date != day.date) {
            return null
        }
        return if (day.getSuitability(activityType).score >= SuitabilityRating.GOOD.minScore) {
            BestDayBadge.BEST_DAY
        } else {
            BestDayBadge.BEST_AVAILABLE
        }
    }

    val goodDaysCount: Int
        get() = dailyWeather.count { it.isGoodFor(selectedActivity) }

    val showContent: Boolean
        get() = city != null && dailyWeather.isNotEmpty() && !isLoading

    companion object {
        val Initial = ForecastUiState()
    }
}

enum class BestDayBadge(
    @StringRes val labelResId: Int,
) {
    BEST_DAY(R.string.best_day_label),
    BEST_AVAILABLE(R.string.best_available_day),
}
