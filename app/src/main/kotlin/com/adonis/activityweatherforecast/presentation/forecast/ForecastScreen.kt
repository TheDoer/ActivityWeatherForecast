package com.adonis.activityweatherforecast.presentation.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.SuitabilityRating
import com.adonis.activityweatherforecast.presentation.components.ErrorView
import com.adonis.activityweatherforecast.presentation.components.LoadingView
import com.adonis.activityweatherforecast.presentation.ui.theme.ActivityWeatherForecastTheme
import com.adonis.activityweatherforecast.presentation.ui.theme.Dimensions
import com.adonis.activityweatherforecast.presentation.util.formatDayName
import com.adonis.activityweatherforecast.presentation.util.formatPrecipitationChance
import com.adonis.activityweatherforecast.presentation.util.formatRelativeTime
import com.adonis.activityweatherforecast.presentation.util.formatShortDate
import com.adonis.activityweatherforecast.presentation.util.formatTemperatureRange
import com.adonis.activityweatherforecast.presentation.util.formatWindSpeed
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen(
    uiState: ForecastUiState,
    onActivitySelected: (ActivityType) -> Unit,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onDayClick: (DailyWeather) -> Unit,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.city?.name ?: "",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        uiState.city?.let { city ->
                            Text(
                                text = city.admin1?.let { "$it, ${city.country}" } ?: city.country,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (uiState.isFavorite) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = if (uiState.isFavorite) {
                                stringResource(R.string.cd_remove_favorite)
                            } else {
                                stringResource(R.string.cd_favorite)
                            },
                            tint = if (uiState.isFavorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        ForecastContent(
            uiState = uiState,
            onActivitySelected = onActivitySelected,
            onRetry = onRetry,
            onDayClick = onDayClick,
            onRefresh = onRefresh,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForecastContent(
    uiState: ForecastUiState,
    onActivitySelected: (ActivityType) -> Unit,
    onRetry: () -> Unit,
    onDayClick: (DailyWeather) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> {
                LoadingView()
            }

            uiState.error != null -> {
                ErrorView(
                    error = uiState.error,
                    onRetry = onRetry
                )
            }

            uiState.showContent -> {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ActivitySelector(
                            selectedActivity = uiState.selectedActivity,
                            onActivitySelected = onActivitySelected,
                            getBestScore = { uiState.getBestScoreFor(it) },
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        uiState.lastUpdated?.let { timestamp ->
                            Text(
                                text = stringResource(R.string.last_updated, timestamp.formatRelativeTime()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        ForecastSummary(
                            bestDay = uiState.bestDay,
                            goodDaysCount = uiState.goodDaysCount,
                            selectedActivity = uiState.selectedActivity,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = stringResource(R.string.all_days_best_first),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        DaysList(
                            days = uiState.sortedByActivity,
                            selectedActivity = uiState.selectedActivity,
                            onDayClick = onDayClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActivitySelector(
    selectedActivity: ActivityType,
    onActivitySelected: (ActivityType) -> Unit,
    getBestScore: (ActivityType) -> Int,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val showEndFade by remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            val totalItems = listState.layoutInfo.totalItemsCount
            lastVisibleItem != null && lastVisibleItem.index < totalItems - 1
        }
    }

    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(ActivityType.entries.toList()) { activity ->
                ActivityChip(
                    activity = activity,
                    isSelected = activity == selectedActivity,
                    bestScore = getBestScore(activity),
                    onClick = { onActivitySelected(activity) }
                )
            }
        }

        if (showEndFade) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(Dimensions.FadeEdgeWidth)
                    .height(Dimensions.ChipHeight)
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    surfaceColor
                                )
                            ),
                            topLeft = Offset.Zero,
                            size = Size(size.width, size.height)
                        )
                    }
            )
        }
    }
}

@Composable
private fun ActivityChip(
    activity: ActivityType,
    isSelected: Boolean,
    bestScore: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scoreColor = when {
        bestScore >= 80 -> Color(0xFF4CAF50)
        bestScore >= 60 -> Color(0xFF8BC34A)
        bestScore >= 40 -> Color(0xFFFFC107)
        else -> Color(0xFFFF5722)
    }

    val activityName = stringResource(activity.labelResId)
    val selectionState = if (isSelected) "Selected" else "Not selected"
    val chipDescription = stringResource(R.string.cd_activity_chip, activityName, bestScore, selectionState)

    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = activityName,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = bestScore.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        scoreColor
                    }
                )
            }
        },
        modifier = modifier.semantics {
            contentDescription = chipDescription
            stateDescription = selectionState
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Composable
private fun ForecastSummary(
    bestDay: DailyWeather?,
    goodDaysCount: Int,
    selectedActivity: ActivityType,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            bestDay?.let { day ->
                val suitability = day.getSuitability(selectedActivity)
                val activityName = stringResource(selectedActivity.labelResId)
                val ratingLabel = stringResource(suitability.rating.labelResId)
                val hasNoFavorableDays = goodDaysCount == 0

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.best_available_day),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.semantics { heading() }
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${day.date.formatDayName()}, ${day.date.formatShortDate()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = stringResource(R.string.conditions_label, ratingLabel),
                            style = MaterialTheme.typography.bodySmall,
                            color = getSuitabilityColor(suitability.rating)
                        )

                        Text(
                            text = stringResource(R.string.score_out_of, suitability.score),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SuitabilityBadge(
                        suitability = suitability,
                        size = SuitabilityBadgeSize.Large
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (hasNoFavorableDays) {
                    Text(
                        text = stringResource(R.string.no_favorable_days, activityName.lowercase()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = stringResource(R.string.good_days_summary, goodDaysCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (selectedActivity == ActivityType.SURFING) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.activity_surfing_disclaimer),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun getSuitabilityColor(rating: SuitabilityRating): Color {
    return when (rating) {
        SuitabilityRating.EXCELLENT -> Color(0xFF4CAF50)
        SuitabilityRating.GOOD -> Color(0xFF8BC34A)
        SuitabilityRating.FAIR -> Color(0xFFFFC107)
        SuitabilityRating.POOR -> Color(0xFFFF5722)
    }
}

@Composable
private fun DaysList(
    days: List<DailyWeather>,
    selectedActivity: ActivityType,
    onDayClick: (DailyWeather) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(
            items = days,
            key = { it.date.toString() }
        ) { day ->
            DayCard(
                day = day,
                selectedActivity = selectedActivity,
                onClick = { onDayClick(day) }
            )
        }
    }
}

/**
 * Polished DayCard following Airbnb-inspired design:
 * - White surface with subtle layered elevation
 * - 16dp rounded corners
 * - Clickable with ripple and chevron affordance
 * - Clean visual hierarchy with score badge as focal point
 */
@Composable
fun DayCard(
    day: DailyWeather,
    selectedActivity: ActivityType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val suitability = day.getSuitability(selectedActivity)
    val reasonText = getReasonText(day, selectedActivity)
    val ratingLabel = stringResource(suitability.rating.labelResId)
    
    val cardDescription = stringResource(
        R.string.cd_day_card,
        day.date.formatDayName(),
        day.date.formatShortDate(),
        ratingLabel,
        suitability.score,
        day.temperatureMax.toInt(),
        day.temperatureMin.toInt(),
        day.precipitationProbability
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(16.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = cardDescription
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = day.date.formatDayName(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = day.date.formatShortDate(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = ratingLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = getSuitabilityColor(suitability.rating)
                    )

                    SuitabilityBadge(
                        suitability = suitability,
                        size = SuitabilityBadgeSize.Medium
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = reasonText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            WeatherDetailsRow(
                day = day,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun getReasonText(day: DailyWeather, activityType: ActivityType): String {
    val tempAvg = (day.temperatureMax + day.temperatureMin) / 2

    return when (activityType) {
        ActivityType.SKIING -> {
            when {
                day.snowfallSum > 10 && day.temperatureMax < 5 -> stringResource(R.string.reason_skiing_excellent)
                day.snowfallSum > 0 && day.temperatureMax < 10 -> stringResource(R.string.reason_skiing_good_snow)
                day.temperatureMax < 5 && day.windSpeedMax < 20 -> stringResource(R.string.reason_skiing_cold_calm)
                day.temperatureMax >= 10 -> stringResource(R.string.reason_skiing_too_warm)
                day.windSpeedMax >= 30 -> stringResource(R.string.reason_skiing_too_windy)
                else -> stringResource(R.string.reason_skiing_no_snow)
            }
        }
        ActivityType.SURFING -> {
            when {
                day.windSpeedMax in 15.0..25.0 && day.temperatureMax >= 20 -> stringResource(R.string.reason_surfing_ideal)
                day.windSpeedMax in 10.0..35.0 && day.precipitationProbability < 30 -> stringResource(R.string.reason_surfing_good_wind)
                day.precipitationProbability >= 50 -> stringResource(R.string.reason_surfing_rain)
                day.temperatureMax < 15 -> stringResource(R.string.reason_surfing_cold)
                else -> stringResource(R.string.reason_surfing_wind_conditions)
            }
        }
        ActivityType.OUTDOOR_SIGHTSEEING -> {
            when {
                tempAvg in 18.0..26.0 && day.precipitationProbability < 20 -> stringResource(R.string.reason_outdoor_ideal)
                day.precipitationProbability >= 50 -> stringResource(R.string.reason_outdoor_rain_likely)
                day.windSpeedMax >= 30 -> stringResource(R.string.reason_outdoor_windy)
                tempAvg > 30 -> stringResource(R.string.reason_outdoor_hot)
                tempAvg < 10 -> stringResource(R.string.reason_outdoor_cold)
                else -> stringResource(R.string.reason_outdoor_mixed)
            }
        }
        ActivityType.INDOOR_SIGHTSEEING -> {
            when {
                day.precipitationProbability >= 60 -> stringResource(R.string.reason_indoor_rain)
                day.cloudCoverAvg >= 70 -> stringResource(R.string.reason_indoor_cloudy)
                day.precipitationProbability < 20 && day.cloudCoverAvg < 40 -> stringResource(R.string.reason_indoor_nice_outside)
                else -> stringResource(R.string.reason_indoor_default)
            }
        }
    }
}

enum class SuitabilityBadgeSize {
    Medium, Large
}

@Composable
fun SuitabilityBadge(
    suitability: ActivitySuitability,
    size: SuitabilityBadgeSize,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = when (suitability.rating) {
        SuitabilityRating.EXCELLENT -> Color(0xFF4CAF50)
        SuitabilityRating.GOOD -> Color(0xFF8BC34A)
        SuitabilityRating.FAIR -> Color(0xFFFFC107)
        SuitabilityRating.POOR -> Color(0xFFFF5722)
    }

    val badgeSize = when (size) {
        SuitabilityBadgeSize.Medium -> 48.dp
        SuitabilityBadgeSize.Large -> 56.dp
    }

    val textStyle = when (size) {
        SuitabilityBadgeSize.Medium -> MaterialTheme.typography.titleMedium
        SuitabilityBadgeSize.Large -> MaterialTheme.typography.titleLarge
    }

    val accessibilityDescription = stringResource(
        R.string.cd_suitability_score,
        suitability.score.toString(),
        stringResource(suitability.rating.labelResId)
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(backgroundColor)
            .semantics { contentDescription = accessibilityDescription }
    ) {
        Text(
            text = suitability.score.toString(),
            style = textStyle,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WeatherDetailsRow(
    day: DailyWeather,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        WeatherDetailItem(
            icon = Icons.Default.Thermostat,
            value = day.temperatureMax.formatTemperatureRange(day.temperatureMin),
            label = stringResource(R.string.temperature)
        )

        WeatherDetailItem(
            icon = Icons.Default.Air,
            value = day.windSpeedMax.formatWindSpeed(),
            label = stringResource(R.string.wind)
        )

        WeatherDetailItem(
            icon = Icons.Default.WaterDrop,
            value = day.precipitationProbability.formatPrecipitationChance(),
            label = stringResource(R.string.rain)
        )

        WeatherDetailItem(
            icon = Icons.Default.Cloud,
            value = "${day.cloudCoverAvg}%",
            label = stringResource(R.string.cloud)
        )
    }
}

@Composable
private fun WeatherDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val detailDescription = stringResource(R.string.cd_weather_detail, label, value)
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clearAndSetSemantics {
            contentDescription = detailDescription
        }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Preview data
private val previewCity = City(
    id = 2643743,
    name = "London",
    country = "United Kingdom",
    admin1 = "England",
    latitude = 51.5074,
    longitude = -0.1278
)

private fun createPreviewDailyWeather(
    daysFromNow: Int,
    skiingScore: Int,
    surfingScore: Int,
    outdoorScore: Int,
    indoorScore: Int,
    tempMax: Double = 20.0,
    tempMin: Double = 12.0,
    precipProb: Int = 20,
    windSpeed: Double = 15.0,
    cloudCover: Int = 40
): DailyWeather {
    val date = LocalDate(2024, 7, 15 + daysFromNow)
    return DailyWeather(
        date = date,
        temperatureMax = tempMax,
        temperatureMin = tempMin,
        precipitationProbability = precipProb,
        precipitationSum = 0.0,
        windSpeedMax = windSpeed,
        uvIndexMax = 5.0,
        cloudCoverAvg = cloudCover,
        snowfallSum = 0.0,
        weatherCode = 1,
        suitabilityScores = mapOf(
            ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, skiingScore),
            ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, surfingScore),
            ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, outdoorScore),
            ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.INDOOR_SIGHTSEEING, indoorScore)
        )
    )
}

private val previewDailyWeather = listOf(
    createPreviewDailyWeather(0, skiingScore = 20, surfingScore = 65, outdoorScore = 85, indoorScore = 25),
    createPreviewDailyWeather(1, skiingScore = 15, surfingScore = 70, outdoorScore = 90, indoorScore = 20),
    createPreviewDailyWeather(2, skiingScore = 25, surfingScore = 55, outdoorScore = 60, indoorScore = 50, precipProb = 60),
    createPreviewDailyWeather(3, skiingScore = 30, surfingScore = 45, outdoorScore = 45, indoorScore = 65, precipProb = 80),
    createPreviewDailyWeather(4, skiingScore = 18, surfingScore = 75, outdoorScore = 78, indoorScore = 30),
    createPreviewDailyWeather(5, skiingScore = 22, surfingScore = 60, outdoorScore = 72, indoorScore = 35),
    createPreviewDailyWeather(6, skiingScore = 28, surfingScore = 50, outdoorScore = 55, indoorScore = 55, precipProb = 50)
)

class ForecastUiStatePreviewProvider : PreviewParameterProvider<ForecastUiState> {
    override val values = sequenceOf(
        ForecastUiState(isLoading = true, city = previewCity),
        ForecastUiState(
            city = previewCity,
            dailyWeather = previewDailyWeather,
            selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING
        ),
        ForecastUiState(
            city = previewCity,
            dailyWeather = previewDailyWeather,
            selectedActivity = ActivityType.SURFING
        ),
        ForecastUiState(
            city = previewCity,
            error = AppError.Network(message = "Failed to load forecast. Please check your connection.")
        )
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ForecastScreenPreview(
    @PreviewParameter(ForecastUiStatePreviewProvider::class) uiState: ForecastUiState
) {
    ActivityWeatherForecastTheme {
        ForecastScreen(
            uiState = uiState,
            onActivitySelected = {},
            onBackClick = {},
            onRetry = {},
            onDayClick = {},
            onToggleFavorite = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DayCardPreview() {
    ActivityWeatherForecastTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            DayCard(
                day = previewDailyWeather.first(),
                selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivitySelectorPreview() {
    ActivityWeatherForecastTheme {
        ActivitySelector(
            selectedActivity = ActivityType.SURFING,
            onActivitySelected = {},
            getBestScore = { activity ->
                when (activity) {
                    ActivityType.SKIING -> 30
                    ActivityType.SURFING -> 75
                    ActivityType.OUTDOOR_SIGHTSEEING -> 90
                    ActivityType.INDOOR_SIGHTSEEING -> 65
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SuitabilityBadgePreview() {
    ActivityWeatherForecastTheme {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            SuitabilityBadge(
                suitability = ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, 92),
                size = SuitabilityBadgeSize.Large
            )
            SuitabilityBadge(
                suitability = ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, 72),
                size = SuitabilityBadgeSize.Medium
            )
            SuitabilityBadge(
                suitability = ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, 48),
                size = SuitabilityBadgeSize.Medium
            )
            SuitabilityBadge(
                suitability = ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, 25),
                size = SuitabilityBadgeSize.Medium
            )
        }
    }
}
