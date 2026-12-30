package com.adonis.activityweatherforecast.presentation.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
import com.adonis.activityweatherforecast.presentation.ui.theme.Primary
import com.adonis.activityweatherforecast.presentation.ui.theme.PrimaryLight

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChanged: (String) -> Unit,
    onCityClick: (City) -> Unit,
    onRetry: () -> Unit,
    onRemoveFavorite: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SearchHeader(
                query = uiState.query,
                onQueryChanged = onQueryChanged,
                isLoading = uiState.isLoading,
                showHero = uiState.query.isEmpty() && uiState.favorites.isEmpty() && uiState.error == null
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
    showHero: Boolean,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PrimaryLight.copy(alpha = 0.3f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(horizontal = Dimensions.SpaceL)
            .padding(top = Dimensions.Space3XL, bottom = Dimensions.SpaceL)
    ) {
        AnimatedVisibility(
            visible = showHero,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 }
        ) {
            HeroSection(modifier = Modifier.padding(bottom = Dimensions.SpaceXXL))
        }

        AnimatedVisibility(
            visible = !showHero,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CompactHeader(modifier = Modifier.padding(bottom = Dimensions.SpaceL))
        }

        SearchField(
            query = query,
            onQueryChanged = onQueryChanged,
            isLoading = isLoading,
            onSearch = { keyboardController?.hide() }
        )
    }
}

@Composable
private fun HeroSection(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(120.dp)
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceS))

        Text(
            text = stringResource(R.string.search_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceS))

        Text(
            text = stringResource(R.string.search_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CompactHeader(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.search_title),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
private fun SearchField(
    query: String,
    onQueryChanged: (String) -> Unit,
    isLoading: Boolean,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                stringResource(R.string.search_placeholder),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = if (query.isNotEmpty()) Primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(Dimensions.IconM)
                            .semantics {
                                contentDescription = "Loading search results"
                                liveRegion = LiveRegionMode.Polite
                            },
                        strokeWidth = Dimensions.SpaceXXS,
                        color = Primary
                    )
                }
                query.isNotEmpty() -> {
                    IconButton(onClick = { onQueryChanged("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(Dimensions.SpaceM),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() })
    )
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
        contentPadding = PaddingValues(
            horizontal = Dimensions.SpaceL,
            vertical = Dimensions.SpaceS
        ),
        verticalArrangement = Arrangement.spacedBy(Dimensions.SpaceS)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = Dimensions.SpaceS)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(Dimensions.IconS)
                )
                Spacer(modifier = Modifier.width(Dimensions.SpaceS))
                Text(
                    text = stringResource(R.string.favorites),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(Dimensions.SpaceS))
                Surface(
                    shape = RoundedCornerShape(Dimensions.SpaceXS),
                    color = Primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "${favorites.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Primary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(
                            horizontal = Dimensions.SpaceS,
                            vertical = Dimensions.SpaceXXS
                        )
                    )
                }
            }
        }
        itemsIndexed(
            items = favorites,
            key = { _, city -> city.id }
        ) { index, city ->
            FavoriteItem(
                city = city,
                onClick = { onCityClick(city) },
                onRemove = { onRemoveFavorite(city.id) },
                index = index
            )
        }
    }
}

@Composable
private fun FavoriteItem(
    city: City,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    index: Int,
    modifier: Modifier = Modifier,
) {
    val locationDescription = city.admin1?.let { "$it, ${city.country}" } ?: city.country
    val itemDescription = stringResource(R.string.cd_favorite_item, city.name, locationDescription)

    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .semantics(mergeDescendants = true) {
                contentDescription = itemDescription
            }
            .clickable(
                onClick = onClick,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = Primary)
            ),
        shape = RoundedCornerShape(Dimensions.SpaceM),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.SpaceL),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Dimensions.IconL)
                    .clip(CircleShape)
                    .background(Primary.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(Dimensions.IconS)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimensions.SpaceM)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))
                Text(
                    text = locationDescription,
                    style = MaterialTheme.typography.bodySmall,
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
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(Dimensions.IconS)
                )
            }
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
        contentPadding = PaddingValues(
            horizontal = Dimensions.SpaceL,
            vertical = Dimensions.SpaceS
        ),
        verticalArrangement = Arrangement.spacedBy(Dimensions.SpaceS)
    ) {
        item {
            Text(
                text = stringResource(R.string.search_results),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = Dimensions.SpaceXS)
            )
        }
        itemsIndexed(
            items = cities,
            key = { _, city -> city.id }
        ) { index, city ->
            CityItem(
                city = city,
                onClick = { onCityClick(city) },
                index = index
            )
        }
    }
}

@Composable
private fun CityItem(
    city: City,
    onClick: () -> Unit,
    index: Int,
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
                indication = ripple(bounded = true, color = Primary)
            ),
        shape = RoundedCornerShape(Dimensions.SpaceM),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.SpaceL),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Dimensions.IconL)
                    .clip(CircleShape)
                    .background(Primary.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(Dimensions.IconS)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimensions.SpaceM)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))
                Text(
                    text = locationDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(Dimensions.IconM)
            )
        }
    }
}

@Composable
private fun SearchPrompt(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.SpaceXXL)
            .alpha(0.6f)
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(Dimensions.IconXL),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceL))

        Text(
            text = stringResource(R.string.search_prompt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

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
        SearchUiState(
            favorites = listOf(
                City(
                    id = 2643743,
                    name = "London",
                    country = "United Kingdom",
                    admin1 = "England",
                    latitude = 51.5074,
                    longitude = -0.1278
                ),
                City(
                    id = 5128581,
                    name = "New York",
                    country = "United States",
                    admin1 = "New York",
                    latitude = 40.7128,
                    longitude = -74.0060
                ),
                City(
                    id = 1850147,
                    name = "Tokyo",
                    country = "Japan",
                    admin1 = "Tokyo",
                    latitude = 35.6762,
                    longitude = 139.6503
                )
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
private fun HeroSectionPreview() {
    ActivityWeatherForecastTheme {
        HeroSection()
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoriteItemPreview() {
    ActivityWeatherForecastTheme {
        FavoriteItem(
            city = City(
                id = 2643743,
                name = "London",
                country = "United Kingdom",
                admin1 = "England",
                latitude = 51.5074,
                longitude = -0.1278
            ),
            onClick = {},
            onRemove = {},
            index = 0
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
            onClick = {},
            index = 0
        )
    }
}
