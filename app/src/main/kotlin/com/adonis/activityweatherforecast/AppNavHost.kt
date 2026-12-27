package com.adonis.activityweatherforecast

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "search",
        modifier = modifier
    ) {
        composable("search") {
            // Placeholder - SearchScreenRoute will replace this
            PlaceholderScreen("Search Screen")
        }
        composable("forecast/{cityId}") { backStackEntry ->
            val cityId = backStackEntry.arguments?.getString("cityId") ?: ""
            // Placeholder - ForecastScreenRoute will replace this
            PlaceholderScreen("Forecast Screen for city: $cityId")
        }
        composable("activity/{activityType}/{cityId}") { backStackEntry ->
            val activityType = backStackEntry.arguments?.getString("activityType") ?: ""
            val cityId = backStackEntry.arguments?.getString("cityId") ?: ""
            // Placeholder - ActivityDetailScreenRoute will replace this
            PlaceholderScreen("Activity Detail: $activityType for city: $cityId")
        }
    }
}

@Composable
private fun PlaceholderScreen(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text)
    }
}
