package com.adonis.activityweatherforecast.presentation.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adonis.activityweatherforecast.domain.model.City

@Composable
fun SearchRoute(
    onCityClick: (City) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreen(
        uiState = uiState,
        onQueryChanged = viewModel::onQueryChanged,
        onCityClick = onCityClick,
        onRetry = viewModel::onRetry,
        onClearError = viewModel::clearError,
        onRemoveFavorite = viewModel::removeFavorite,
        modifier = modifier
    )
}
