package com.adonis.activityweatherforecast.presentation.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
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
    onRemoveFavorite: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SearchHeader(
            query = uiState.query,
            onQueryChanged = onQueryChanged,
            isLoading = uiState.isLoading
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

@Composable
private fun SearchHeader(
    query: String,
    onQueryChanged: (String) -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = Dimensions.SpaceL)
            .padding(top = Dimensions.Space6XL, bottom = Dimensions.SpaceXXL)
    ) {
        SearchField(
            query = query,
            onQueryChanged = onQueryChanged,
            isLoading = isLoading,
            onSearch = { keyboardController?.hide() }
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChanged: (String) -> Unit,
    isLoading: Boolean,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimensions.SearchBarCornerRadius),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimensions.SpaceM, vertical = Dimensions.SpaceS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Dimensions.IconL)
            )

            Spacer(modifier = Modifier.width(Dimensions.SpaceM))

            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                )
            }

            val loadingDescription = stringResource(R.string.cd_loading)
            
            when {
                isLoading -> {
                    Spacer(modifier = Modifier.width(Dimensions.SpaceS))
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(Dimensions.IconM)
                            .semantics {
                                contentDescription = loadingDescription
                                liveRegion = LiveRegionMode.Polite
                            },
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                query.isNotEmpty() -> {
                    IconButton(
                        onClick = { onQueryChanged("") },
                        modifier = Modifier.size(Dimensions.IconL)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(Dimensions.IconM)
                        )
                    }
                }
            }
        }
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
    val keyboardController = LocalSoftwareKeyboardController.current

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
                    onCityClick = onCityClick,
                    onScrollStarted = { keyboardController?.hide() }
                )
            }
            uiState.showFavorites -> {
                FavoritesList(
                    favorites = uiState.favorites,
                    onCityClick = onCityClick,
                    onRemoveFavorite = onRemoveFavorite,
                    onScrollStarted = { keyboardController?.hide() }
                )
            }
            uiState.query.isEmpty() && uiState.favorites.isEmpty() -> {
                WelcomeState()
            }
        }
    }
}

@Composable
private fun WelcomeState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.SpaceXXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.search_welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceS))

        Text(
            text = stringResource(R.string.search_welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FavoritesList(
    favorites: List<City>,
    onCityClick: (City) -> Unit,
    onRemoveFavorite: (Long) -> Unit,
    onScrollStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            onScrollStarted()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = Dimensions.SpaceL, bottom = Dimensions.SpaceXXL)
    ) {
        item {
            SectionHeader(
                title = stringResource(R.string.favorites),
                count = favorites.size,
                modifier = Modifier.padding(bottom = Dimensions.SpaceS)
            )
        }
        itemsIndexed(
            items = favorites,
            key = { _, city -> city.id }
        ) { index, city ->
            FavoriteItem(
                city = city,
                onClick = { onCityClick(city) },
                onRemove = { onRemoveFavorite(city.id) },
                showDivider = index < favorites.size - 1
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimensions.SpaceL)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(Dimensions.SpaceS))
        Surface(
            shape = RoundedCornerShape(Dimensions.SpaceM),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Dimensions.SpaceS, vertical = Dimensions.SpaceXXS)
            )
        }
    }
}

@Composable
private fun FavoriteItem(
    city: City,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    val locationDescription = city.admin1?.let { "$it, ${city.country}" } ?: city.country
    val itemDescription = stringResource(R.string.cd_favorite_item, city.name, locationDescription)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = onClick,
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true)
                )
                .padding(horizontal = Dimensions.SpaceL, vertical = Dimensions.SpaceM)
                .semantics(mergeDescendants = true) {
                    contentDescription = itemDescription
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(Dimensions.SpaceS),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(Dimensions.ListItemIconSize)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(Dimensions.IconM)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimensions.SpaceM)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))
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
                    .size(Dimensions.IconL)
                    .clearAndSetSemantics {
                        contentDescription = "Remove ${city.name} from favorites"
                    }
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(Dimensions.IconM)
                )
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = Dimensions.ListItemDividerIndent),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@Composable
private fun CityList(
    cities: List<City>,
    onCityClick: (City) -> Unit,
    onScrollStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            onScrollStarted()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = Dimensions.SpaceL, bottom = Dimensions.SpaceXXL)
    ) {
        item {
            SectionHeader(
                title = stringResource(R.string.search_results),
                count = cities.size,
                modifier = Modifier.padding(bottom = Dimensions.SpaceS)
            )
        }
        itemsIndexed(
            items = cities,
            key = { _, city -> city.id }
        ) { index, city ->
            CityItem(
                city = city,
                onClick = { onCityClick(city) },
                showDivider = index < cities.size - 1
            )
        }
    }
}

@Composable
private fun CityItem(
    city: City,
    onClick: () -> Unit,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    val locationDescription = city.admin1?.let { "$it, ${city.country}" } ?: city.country
    val itemDescription = stringResource(R.string.cd_city_item, city.name, locationDescription)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = onClick,
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true)
                )
                .padding(horizontal = Dimensions.SpaceL, vertical = Dimensions.SpaceM)
                .semantics(mergeDescendants = true) {
                    contentDescription = itemDescription
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(Dimensions.SpaceS),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(Dimensions.ListItemIconSize)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(Dimensions.IconM)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimensions.SpaceM)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))
                Text(
                    text = locationDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Dimensions.IconM)
            )
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = Dimensions.ListItemDividerIndent),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

class SearchUiStatePreviewProvider : PreviewParameterProvider<SearchUiState> {
    override val values = sequenceOf(
        SearchUiState.Initial,
        SearchUiState(query = "Lon", isLoading = true),
        SearchUiState(
            query = "London",
            cities = listOf(
                City(2643743, "London", "United Kingdom", "England", 51.5074, -0.1278),
                City(4517009, "London", "United States", "Ohio", 39.8864, -83.4483),
                City(6058560, "London", "Canada", "Ontario", 42.9834, -81.2330)
            )
        ),
        SearchUiState(
            favorites = listOf(
                City(2643743, "London", "United Kingdom", "England", 51.5074, -0.1278),
                City(5128581, "New York", "United States", "New York", 40.7128, -74.0060),
                City(1850147, "Tokyo", "Japan", "Tokyo", 35.6762, 139.6503)
            )
        ),
        SearchUiState(query = "XYZ123", cities = emptyList()),
        SearchUiState(query = "Test", error = AppError.Network(message = "Network error"))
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
            onRemoveFavorite = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoriteItemPreview() {
    ActivityWeatherForecastTheme {
        FavoriteItem(
            city = City(2643743, "London", "United Kingdom", "England", 51.5074, -0.1278),
            onClick = {},
            onRemove = {},
            showDivider = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CityItemPreview() {
    ActivityWeatherForecastTheme {
        CityItem(
            city = City(2643743, "London", "United Kingdom", "England", 51.5074, -0.1278),
            onClick = {},
            showDivider = true
        )
    }
}
