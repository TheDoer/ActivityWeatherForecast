package com.adonis.activityweatherforecast.presentation.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.presentation.components.EmptyStateView
import com.adonis.activityweatherforecast.presentation.components.ErrorView
import com.adonis.activityweatherforecast.presentation.ui.theme.ActivityWeatherForecastTheme
import com.adonis.activityweatherforecast.presentation.ui.theme.Dimensions

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChanged: (String) -> Unit,
    onCityClick: (City) -> Unit,
    onRetry: () -> Unit,
    onClearError: () -> Unit,
    onRemoveFavorite: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            SearchHeader(
                query = uiState.query,
                onQueryChanged = onQueryChanged,
                isLoading = uiState.isLoading,
                modifier = Modifier.padding(Dimensions.Default)
            )

            SearchContent(
                uiState = uiState,
                onCityClick = onCityClick,
                onRetry = onRetry,
                onRemoveFavorite = onRemoveFavorite,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SearchHeader(
    query: String,
    onQueryChanged: (String) -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.search_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )

        Spacer(modifier = Modifier.height(Dimensions.XSmall))

        Text(
            text = stringResource(R.string.search_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(Dimensions.Default))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(stringResource(R.string.search_placeholder))
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(Dimensions.IconMedium)
                            .semantics {
                                contentDescription = "Loading search results"
                                liveRegion = LiveRegionMode.Polite
                            },
                        strokeWidth = Dimensions.StrokeWidth
                    )
                } else if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChanged("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = stringResource(R.string.cd_clear_search)
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { keyboardController?.hide() }
            )
        )
    }
}

@Composable
private fun SearchContent(
    uiState: SearchUiState,
    onCityClick: (City) -> Unit,
    onRetry: () -> Unit,
    onRemoveFavorite: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            uiState.error != null -> {
                ErrorView(
                    error = uiState.error,
                    onRetry = onRetry
                )
            }
            uiState.showEmptyState -> {
                EmptyStateView(
                    message = stringResource(R.string.no_results_for, uiState.query)
                )
            }
            uiState.showResults -> {
                CityList(
                    cities = uiState.cities,
                    onCityClick = onCityClick
                )
            }
            uiState.showFavorites -> {
                FavoritesList(
                    favorites = uiState.favorites,
                    onCityClick = onCityClick,
                    onRemoveFavorite = onRemoveFavorite
                )
            }
            uiState.query.isEmpty() -> {
                SearchPrompt()
            }
        }
    }
}

@Composable
private fun FavoritesList(
    favorites: List<City>,
    onCityClick: (City) -> Unit,
    onRemoveFavorite: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Dimensions.Default, vertical = Dimensions.Small),
        verticalArrangement = Arrangement.spacedBy(Dimensions.Small)
    ) {
        item {
            Text(
                text = stringResource(R.string.favorites),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = Dimensions.Small)
            )
        }
        items(
            items = favorites,
            key = { it.id }
        ) { city ->
            FavoriteItem(
                city = city,
                onClick = { onCityClick(city) },
                onRemove = { onRemoveFavorite(city.id) }
            )
        }
    }
}

@Composable
private fun FavoriteItem(
    city: City,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locationDescription = city.admin1?.let { "$it, ${city.country}" } ?: city.country
    val itemDescription = stringResource(R.string.cd_favorite_item, city.name, locationDescription)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = itemDescription
            }
            .clickable(
                onClick = onClick,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(
                    bounded = true,
                    color = MaterialTheme.colorScheme.primary
                )
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.Default),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Dimensions.IconMedium)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = Dimensions.Medium)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = locationDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(Dimensions.IconLarge)
                    .clearAndSetSemantics {
                        contentDescription = "Remove ${city.name} from favorites"
                    }
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CityList(
    cities: List<City>,
    onCityClick: (City) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Dimensions.Default, vertical = Dimensions.Small),
        verticalArrangement = Arrangement.spacedBy(Dimensions.Small)
    ) {
        items(
            items = cities,
            key = { it.id }
        ) { city ->
            CityItem(
                city = city,
                onClick = { onCityClick(city) }
            )
        }
    }
}

@Composable
private fun CityItem(
    city: City,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locationDescription = city.admin1?.let { "$it, ${city.country}" } ?: city.country
    val itemDescription = stringResource(R.string.cd_city_item, city.name, locationDescription)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = itemDescription
            }
            .clickable(
                onClick = onClick,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(
                    bounded = true,
                    color = MaterialTheme.colorScheme.primary
                )
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.Default),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Dimensions.IconMedium)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = Dimensions.Medium)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = locationDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Dimensions.IconSmall)
            )
        }
    }
}

@Composable
private fun SearchPrompt(
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.XLarge)
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(Dimensions.IconXXLarge),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        )

        Spacer(modifier = Modifier.height(Dimensions.Default))

        Text(
            text = stringResource(R.string.search_prompt),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Preview parameter provider for different UI states
class SearchUiStatePreviewProvider : PreviewParameterProvider<SearchUiState> {
    override val values = sequenceOf(
        SearchUiState.Initial,
        SearchUiState(query = "Lon", isLoading = true),
        SearchUiState(
            query = "London",
            cities = listOf(
                City(
                    id = 2643743,
                    name = "London",
                    country = "United Kingdom",
                    admin1 = "England",
                    latitude = 51.5074,
                    longitude = -0.1278
                ),
                City(
                    id = 4517009,
                    name = "London",
                    country = "United States",
                    admin1 = "Ohio",
                    latitude = 39.8864,
                    longitude = -83.4483
                )
            )
        ),
        SearchUiState(query = "XYZ123", cities = emptyList()),
        SearchUiState(query = "Test", error = AppError.Network(message = "Network error. Please check your connection."))
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SearchScreenPreview(
    @PreviewParameter(SearchUiStatePreviewProvider::class) uiState: SearchUiState
) {
    ActivityWeatherForecastTheme {
        SearchScreen(
            uiState = uiState,
            onQueryChanged = {},
            onCityClick = {},
            onRetry = {},
            onClearError = {},
            onRemoveFavorite = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CityItemPreview() {
    ActivityWeatherForecastTheme {
        CityItem(
            city = City(
                id = 2643743,
                name = "London",
                country = "United Kingdom",
                admin1 = "England",
                latitude = 51.5074,
                longitude = -0.1278
            ),
            onClick = {}
        )
    }
}
