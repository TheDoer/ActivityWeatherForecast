package com.adonis.activityweatherforecast.domain.model

import androidx.annotation.StringRes
import com.adonis.activityweatherforecast.R

enum class SuitabilityFactor(
    @StringRes val labelResId: Int,
) {
    BASE(R.string.score_base),
    TEMPERATURE(R.string.temperature),
    SNOWFALL(R.string.snowfall),
    WIND(R.string.wind),
    PRECIPITATION(R.string.rain),
    UV_INDEX(R.string.uv_index),
    CLOUD_COVER(R.string.cloud),
}

data class FactorScore(
    val factor: SuitabilityFactor,
    val points: Int,
    val maxPoints: Int,
) {
    init {
        require(maxPoints > 0) { "maxPoints must be positive, was $maxPoints" }
        require(points in 0..maxPoints) { "points must be between 0 and $maxPoints, was $points" }
    }

    val isFavourable: Boolean
        get() = points * 2 >= maxPoints
}
