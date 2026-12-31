package com.adonis.activityweatherforecast.presentation.forecast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather

@Composable
fun ForecastRoute(
    city: City,
    onBackClick: () -> Unit,
    onDayClick: (DailyWeather, ActivityType, Boolean, Set<ActivityType>) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForecastViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(city) {
        viewModel.loadForecast(city)
    }

    ForecastScreen(
        uiState = uiState,
        onActivitySelected = viewModel::onActivitySelected,
        onSortOrderSelected = viewModel::onSortOrderSelected,
        onBackClick = onBackClick,
        onDayClick = { day ->
            onDayClick(
                day,
                uiState.selectedActivity,
                uiState.isFavorite,
                uiState.bestActivitiesFor(day)
            )
        },
        onRetry = viewModel::onRetry,
        onToggleFavorite = viewModel::toggleFavorite,
        onRefresh = viewModel::onRefresh,
        modifier = modifier
    )
}
