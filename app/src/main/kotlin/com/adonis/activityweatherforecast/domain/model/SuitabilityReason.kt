package com.adonis.activityweatherforecast.domain.model

import androidx.annotation.StringRes
import com.adonis.activityweatherforecast.R

enum class SuitabilityReason(
    @StringRes val resId: Int,
) {
    SKIING_EXCELLENT(R.string.reason_skiing_excellent),
    SKIING_GOOD_SNOW(R.string.reason_skiing_good_snow),
    SKIING_NO_SNOW(R.string.reason_skiing_no_snow),
    SKIING_TOO_WARM(R.string.reason_skiing_too_warm),
    SKIING_TOO_WINDY(R.string.reason_skiing_too_windy),
    SURFING_IDEAL(R.string.reason_surfing_ideal),
    SURFING_GOOD_WIND(R.string.reason_surfing_good_wind),
    SURFING_RAIN(R.string.reason_surfing_rain),
    SURFING_COLD(R.string.reason_surfing_cold),
    SURFING_WIND_CONDITIONS(R.string.reason_surfing_wind_conditions),
    OUTDOOR_IDEAL(R.string.reason_outdoor_ideal),
    OUTDOOR_RAIN(R.string.reason_outdoor_rain_likely),
    OUTDOOR_WINDY(R.string.reason_outdoor_windy),
    OUTDOOR_HOT(R.string.reason_outdoor_hot),
    OUTDOOR_COLD(R.string.reason_outdoor_cold),
    OUTDOOR_MIXED(R.string.reason_outdoor_mixed),
    INDOOR_RAIN(R.string.reason_indoor_rain),
    INDOOR_CLOUDY(R.string.reason_indoor_cloudy),
    INDOOR_NICE_OUTSIDE(R.string.reason_indoor_nice_outside),
    INDOOR_DEFAULT(R.string.reason_indoor_default),
    ;

    companion object {
        fun defaultFor(activityType: ActivityType): SuitabilityReason {
            return when (activityType) {
                ActivityType.SKIING -> SKIING_NO_SNOW
                ActivityType.SURFING -> SURFING_WIND_CONDITIONS
                ActivityType.OUTDOOR_SIGHTSEEING -> OUTDOOR_MIXED
                ActivityType.INDOOR_SIGHTSEEING -> INDOOR_DEFAULT
            }
        }
    }
}
