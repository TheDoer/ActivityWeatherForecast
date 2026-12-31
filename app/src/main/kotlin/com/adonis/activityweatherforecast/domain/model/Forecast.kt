package com.adonis.activityweatherforecast.domain.model

data class Forecast(
    val city: City,
    val dailyWeather: List<DailyWeather>,
) {
    init {
        require(dailyWeather.isNotEmpty()) { "Forecast must have at least one day" }
    }
}
