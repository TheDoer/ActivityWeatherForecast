package com.adonis.activityweatherforecast.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.presentation.forecast.ForecastRoute
import com.adonis.activityweatherforecast.presentation.search.SearchRoute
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
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
