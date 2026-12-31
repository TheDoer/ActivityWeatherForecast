package com.adonis.activityweatherforecast.presentation.daydetail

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
fun DayDetailRoute(
    day: DailyWeather,
    city: City,
    initialActivity: ActivityType,
    initialFavorite: Boolean,
    bestForActivities: Set<ActivityType>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DayDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(city, initialActivity) {
        viewModel.initialize(city, initialFavorite, initialActivity, bestForActivities)
    }

    val cityDisplayName = city.admin1?.let { "${city.name}, $it" } ?: "${city.name}, ${city.country}"

    DayDetailScreen(
        day = day,
        cityName = cityDisplayName,
        uiState = uiState,
        onActivitySelected = viewModel::onActivitySelected,
        onBackClick = onBackClick,
        onToggleFavorite = viewModel::toggleFavorite,
        modifier = modifier
    )
}
