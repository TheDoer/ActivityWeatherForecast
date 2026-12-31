package com.adonis.activityweatherforecast.presentation.daydetail

import com.adonis.activityweatherforecast.domain.model.ActivityType

data class DayDetailUiState(
    val selectedActivity: ActivityType = ActivityType.OUTDOOR_SIGHTSEEING,
    val isFavorite: Boolean = false,
    val bestForActivities: Set<ActivityType> = emptySet(),
) {
    val isBestDay: Boolean
        get() = selectedActivity in bestForActivities
}
