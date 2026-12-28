package com.adonis.activityweatherforecast.domain.model

import androidx.annotation.StringRes
import com.adonis.activityweatherforecast.R

/**
 * The four activity types supported by the app.
 *
 * Each activity has different weather suitability criteria:
 * - SKIING: Needs cold temps, snow, low wind
 * - SURFING: Needs moderate wind, warm temps, no rain
 * - OUTDOOR_SIGHTSEEING: Needs pleasant weather overall
 * - INDOOR_SIGHTSEEING: Inverse of outdoor - bad weather makes indoor better
 */
enum class ActivityType(
    @StringRes val labelResId: Int,
    @StringRes val shortLabelResId: Int,
    @StringRes val descriptionResId: Int,
) {
    SKIING(
        labelResId = R.string.activity_skiing,
        shortLabelResId = R.string.activity_skiing,
        descriptionResId = R.string.activity_skiing_description,
    ),
    SURFING(
        labelResId = R.string.activity_surfing,
        shortLabelResId = R.string.activity_surfing,
        descriptionResId = R.string.activity_surfing_description,
    ),
    OUTDOOR_SIGHTSEEING(
        labelResId = R.string.activity_outdoor_sightseeing,
        shortLabelResId = R.string.activity_outdoor_short,
        descriptionResId = R.string.activity_outdoor_sightseeing_description,
    ),
    INDOOR_SIGHTSEEING(
        labelResId = R.string.activity_indoor_sightseeing,
        shortLabelResId = R.string.activity_indoor_short,
        descriptionResId = R.string.activity_indoor_sightseeing_description,
    ),
}
