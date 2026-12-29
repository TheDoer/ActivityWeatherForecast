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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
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
import com.adonis.activityweatherforecast.presentation.ui.theme.SuitabilityColors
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
                            modifier = Modifier.padding(vertical = Dimensions.SpaceS)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimensions.SpaceL, vertical = Dimensions.SpaceS),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val activityName = stringResource(uiState.selectedActivity.labelResId).lowercase()
                            Text(
                                text = if (uiState.goodDaysCount > 0) {
                                    stringResource(R.string.good_days_summary, uiState.goodDaysCount)
                                } else {
                                    stringResource(R.string.no_good_days, activityName)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            uiState.lastUpdated?.let { timestamp ->
                                Text(
                                    text = timestamp.formatRelativeTime(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (uiState.selectedActivity == ActivityType.SURFING) {
                            Text(
                                text = stringResource(R.string.activity_surfing_disclaimer),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.padding(horizontal = Dimensions.SpaceL)
                            )
                            Spacer(modifier = Modifier.height(Dimensions.SpaceS))
                        }

                        DaysList(
                            days = uiState.sortedByActivity,
                            selectedActivity = uiState.selectedActivity,
                            bestDay = uiState.bestDay,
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
    val selectedIndex = ActivityType.entries.indexOf(selectedActivity)

    LaunchedEffect(selectedActivity) {
        if (selectedIndex >= 0) {
            listState.animateScrollToItem(selectedIndex)
        }
    }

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
            horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceS),
            contentPadding = PaddingValues(horizontal = Dimensions.SpaceL)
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
    val scoreColor = SuitabilityColors.forScore(bestScore)

    val activityName = stringResource(activity.labelResId)
    val shortName = stringResource(activity.shortLabelResId)
    val selectionState = if (isSelected) "Selected" else "Not selected"
    val chipDescription = stringResource(R.string.cd_activity_chip, activityName, bestScore, selectionState)

    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceXS)
            ) {
                Text(
                    text = shortName,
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
        modifier = modifier
            .height(Dimensions.ChipHeight)
            .semantics {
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
private fun DaysList(
    days: List<DailyWeather>,
    selectedActivity: ActivityType,
    bestDay: DailyWeather?,
    onDayClick: (DailyWeather) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Dimensions.SpaceL, vertical = Dimensions.SpaceS),
        verticalArrangement = Arrangement.spacedBy(Dimensions.SpaceM)
    ) {
        items(
            items = days,
            key = { it.date.toString() }
        ) { day ->
            DayCard(
                day = day,
                selectedActivity = selectedActivity,
                isBestDay = day.date == bestDay?.date,
                onClick = { onDayClick(day) }
            )
        }
    }
}

@Composable
fun DayCard(
    day: DailyWeather,
    selectedActivity: ActivityType,
    isBestDay: Boolean = false,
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
                elevation = if (isBestDay) Dimensions.SpaceXS else Dimensions.SpaceXXS,
                shape = RoundedCornerShape(Dimensions.SpaceL),
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(Dimensions.SpaceL))
            .semantics(mergeDescendants = true) {
                contentDescription = cardDescription
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(Dimensions.SpaceL),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.SpaceL)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = day.date.formatDayName(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = day.date.formatShortDate(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isBestDay && suitability.rating in listOf(SuitabilityRating.EXCELLENT, SuitabilityRating.GOOD)) {
                        Spacer(modifier = Modifier.height(Dimensions.SpaceXS))
                        Text(
                            text = stringResource(R.string.best_day_label),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = SuitabilityColors.BestDay
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceS)
                ) {
                    Text(
                        text = ratingLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = SuitabilityColors.forRating(suitability.rating)
                    )

                    SuitabilityBadge(
                        suitability = suitability,
                        size = SuitabilityBadgeSize.Medium
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(Dimensions.IconS)
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceS))

            Text(
                text = reasonText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceM))

            ActivityMetricsRow(
                day = day,
                selectedActivity = selectedActivity,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun getReasonText(day: DailyWeather, activityType: ActivityType): String {
    return when (activityType) {
        ActivityType.SKIING -> {
            when {
                day.snowfallSum > 10 && day.temperatureMax < 5 -> stringResource(R.string.reason_skiing_excellent)
                day.snowfallSum >= 1 && day.temperatureMax < 10 -> stringResource(R.string.reason_skiing_good_snow)
                day.snowfallSum < 1 && day.temperatureMax < 5 -> stringResource(R.string.reason_skiing_no_snow)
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
                day.temperatureAvg in 18.0..26.0 && day.precipitationProbability < 20 -> stringResource(R.string.reason_outdoor_ideal)
                day.precipitationProbability >= 50 -> stringResource(R.string.reason_outdoor_rain_likely)
                day.windSpeedMax >= 30 -> stringResource(R.string.reason_outdoor_windy)
                day.temperatureAvg > 30 -> stringResource(R.string.reason_outdoor_hot)
                day.temperatureAvg < 10 -> stringResource(R.string.reason_outdoor_cold)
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
    val backgroundColor = SuitabilityColors.forRating(suitability.rating)

    val badgeSize = when (size) {
        SuitabilityBadgeSize.Medium -> Dimensions.BadgeM
        SuitabilityBadgeSize.Large -> Dimensions.BadgeL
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
private fun ActivityMetricsRow(
    day: DailyWeather,
    selectedActivity: ActivityType,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceL)
    ) {
        when (selectedActivity) {
            ActivityType.SKIING -> {
                WeatherDetailItem(
                    icon = Icons.Default.AcUnit,
                    value = "${day.snowfallSum.toInt()}cm",
                    label = stringResource(R.string.snowfall)
                )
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
            }
            ActivityType.SURFING -> {
                WeatherDetailItem(
                    icon = Icons.Default.Air,
                    value = day.windSpeedMax.formatWindSpeed(),
                    label = stringResource(R.string.wind)
                )
                WeatherDetailItem(
                    icon = Icons.Default.Thermostat,
                    value = day.temperatureMax.formatTemperatureRange(day.temperatureMin),
                    label = stringResource(R.string.temperature)
                )
                WeatherDetailItem(
                    icon = Icons.Default.WaterDrop,
                    value = day.precipitationProbability.formatPrecipitationChance(),
                    label = stringResource(R.string.rain)
                )
            }
            ActivityType.OUTDOOR_SIGHTSEEING -> {
                WeatherDetailItem(
                    icon = Icons.Default.Thermostat,
                    value = day.temperatureMax.formatTemperatureRange(day.temperatureMin),
                    label = stringResource(R.string.temperature)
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
            ActivityType.INDOOR_SIGHTSEEING -> {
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
    }
}

@Composable
private fun WeatherDetailItem(
    icon: ImageVector,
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
            modifier = Modifier.size(Dimensions.IconS),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceXS))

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
        Box(modifier = Modifier.padding(Dimensions.SpaceL)) {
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
            horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceS),
            modifier = Modifier.padding(Dimensions.SpaceL)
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
