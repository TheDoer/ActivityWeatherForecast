package com.adonis.activityweatherforecast.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.presentation.daydetail.DayDetailRoute
import com.adonis.activityweatherforecast.presentation.forecast.ForecastRoute
import com.adonis.activityweatherforecast.presentation.search.SearchRoute
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
object SearchDestination

@Serializable
data class ForecastDestination(
    val cityId: Long,
    val cityName: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
)

@Serializable
data class DayDetailDestination(
    val cityId: Long,
    val cityName: String,
    val cityCountry: String,
    val cityAdmin1: String?,
    val cityLatitude: Double,
    val cityLongitude: Double,
    val isFavorite: Boolean,
    val date: String,
    val temperatureMax: Double,
    val temperatureMin: Double,
    val precipitationProbability: Int,
    val precipitationSum: Double,
    val windSpeedMax: Double,
    val uvIndexMax: Double,
    val cloudCoverAvg: Int,
    val snowfallSum: Double,
    val weatherCode: Int,
    val skiingScore: Int,
    val surfingScore: Int,
    val outdoorScore: Int,
    val indoorScore: Int,
    val selectedActivity: String,
)

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = SearchDestination,
        modifier = modifier
    ) {
        composable<SearchDestination> {
            SearchRoute(
                onCityClick = { city ->
                    navController.navigate(
                        ForecastDestination(
                            cityId = city.id,
                            cityName = city.name,
                            country = city.country,
                            admin1 = city.admin1,
                            latitude = city.latitude,
                            longitude = city.longitude
                        )
                    )
                }
            )
        }

        composable<ForecastDestination> { backStackEntry ->
            val destination = backStackEntry.toRoute<ForecastDestination>()
            val city = City(
                id = destination.cityId,
                name = destination.cityName,
                country = destination.country,
                admin1 = destination.admin1,
                latitude = destination.latitude,
                longitude = destination.longitude
            )

            ForecastRoute(
                city = city,
                onBackClick = { navController.popBackStack() },
                onDayClick = { day, selectedActivity, isFavorite ->
                    navController.navigate(
                        DayDetailDestination(
                            cityId = city.id,
                            cityName = city.name,
                            cityCountry = city.country,
                            cityAdmin1 = city.admin1,
                            cityLatitude = city.latitude,
                            cityLongitude = city.longitude,
                            isFavorite = isFavorite,
                            date = day.date.toString(),
                            temperatureMax = day.temperatureMax,
                            temperatureMin = day.temperatureMin,
                            precipitationProbability = day.precipitationProbability,
                            precipitationSum = day.precipitationSum,
                            windSpeedMax = day.windSpeedMax,
                            uvIndexMax = day.uvIndexMax,
                            cloudCoverAvg = day.cloudCoverAvg,
                            snowfallSum = day.snowfallSum,
                            weatherCode = day.weatherCode,
                            skiingScore = day.getSuitability(ActivityType.SKIING).score,
                            surfingScore = day.getSuitability(ActivityType.SURFING).score,
                            outdoorScore = day.getSuitability(ActivityType.OUTDOOR_SIGHTSEEING).score,
                            indoorScore = day.getSuitability(ActivityType.INDOOR_SIGHTSEEING).score,
                            selectedActivity = selectedActivity.name
                        )
                    )
                }
            )
        }

        composable<DayDetailDestination> { backStackEntry ->
            val destination = backStackEntry.toRoute<DayDetailDestination>()
            val city = City(
                id = destination.cityId,
                name = destination.cityName,
                country = destination.cityCountry,
                admin1 = destination.cityAdmin1,
                latitude = destination.cityLatitude,
                longitude = destination.cityLongitude
            )
            val day = DailyWeather(
                date = LocalDate.parse(destination.date),
                temperatureMax = destination.temperatureMax,
                temperatureMin = destination.temperatureMin,
                precipitationProbability = destination.precipitationProbability,
                precipitationSum = destination.precipitationSum,
                windSpeedMax = destination.windSpeedMax,
                uvIndexMax = destination.uvIndexMax,
                cloudCoverAvg = destination.cloudCoverAvg,
                snowfallSum = destination.snowfallSum,
                weatherCode = destination.weatherCode,
                suitabilityScores = mapOf(
                    ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, destination.skiingScore),
                    ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, destination.surfingScore),
                    ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, destination.outdoorScore),
                    ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.INDOOR_SIGHTSEEING, destination.indoorScore)
                )
            )

            DayDetailRoute(
                day = day,
                city = city,
                initialActivity = ActivityType.valueOf(destination.selectedActivity),
                initialFavorite = destination.isFavorite,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
