package com.adonis.activityweatherforecast.presentation.forecast

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.domain.model.City
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.SuitabilityCalculator
import com.adonis.activityweatherforecast.presentation.components.ErrorView
import com.adonis.activityweatherforecast.presentation.components.LoadingView
import com.adonis.activityweatherforecast.presentation.components.ActivitySelector
import com.adonis.activityweatherforecast.presentation.ui.theme.ActivityWeatherForecastTheme
import com.adonis.activityweatherforecast.presentation.ui.theme.Dimensions
import com.adonis.activityweatherforecast.presentation.ui.theme.SuitabilityColors
import com.adonis.activityweatherforecast.presentation.util.formatCloudCover
import com.adonis.activityweatherforecast.presentation.util.formatDayName
import com.adonis.activityweatherforecast.presentation.util.formatPrecipitationChance
import com.adonis.activityweatherforecast.presentation.util.getRelativeTimeComponents
import com.adonis.activityweatherforecast.presentation.util.RelativeTime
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
                            modifier = Modifier.padding(vertical = Dimensions.SpaceS)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimensions.SpaceL, vertical = Dimensions.SpaceM),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                val activityName = stringResource(uiState.selectedActivity.labelResId).lowercase()
                                Text(
                                    text = if (uiState.goodDaysCount > 0) {
                                        stringResource(R.string.good_days_summary, uiState.goodDaysCount)
                                    } else {
                                        stringResource(R.string.no_good_days, activityName)
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                
                                uiState.lastUpdated?.let { timestamp ->
                                    val relativeTimeText = when (val time = timestamp.getRelativeTimeComponents()) {
                                        is RelativeTime.JustNow -> stringResource(R.string.time_just_now)
                                        is RelativeTime.MinutesAgo -> stringResource(R.string.time_minutes_ago, time.minutes)
                                        is RelativeTime.HoursAgo -> stringResource(R.string.time_hours_ago, time.hours)
                                        is RelativeTime.DaysAgo -> stringResource(R.string.time_days_ago, time.days)
                                    }
                                    Text(
                                        text = relativeTimeText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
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
                            days = uiState.daysChronological,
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
private fun DaysList(
    days: List<DailyWeather>,
    selectedActivity: ActivityType,
    bestDay: DailyWeather?,
    onDayClick: (DailyWeather) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Dimensions.SpaceL,
            end = Dimensions.SpaceL,
            top = Dimensions.SpaceS,
            bottom = Dimensions.Space3XL
        ),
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
    val ratingLabel = stringResource(suitability.rating.labelResId)
    val ratingColor = SuitabilityColors.forRating(suitability.rating)
    
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val elevation by animateDpAsState(
        targetValue = if (isPressed) Dimensions.CardElevationPressed else Dimensions.CardElevationDefault,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "cardElevation"
    )
    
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
                elevation = elevation,
                shape = RoundedCornerShape(Dimensions.SpaceL),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(Dimensions.SpaceL))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {
                contentDescription = cardDescription
            },
        shape = RoundedCornerShape(Dimensions.SpaceL),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = Dimensions.CardTonalElevation
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.SpaceL)
        ) {
            // Top row: Weather icon + Date info + Score circle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceM),
                verticalAlignment = Alignment.Top
            ) {
                // Weather condition icon — visual anchor on the left
                WeatherIcon(
                    weatherCode = day.weatherCode,
                    modifier = Modifier.size(Dimensions.Space5XL)
                )
                
                // Date and condition text
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceS)
                    ) {
                        Text(
                            text = day.date.formatDayName(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isBestDay) {
                            Surface(
                                shape = RoundedCornerShape(Dimensions.Space5XL),
                                color = ratingColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = stringResource(R.string.best_day_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ratingColor,
                                    modifier = Modifier.padding(
                                        horizontal = Dimensions.SpaceS,
                                        vertical = Dimensions.SpaceXXS
                                    )
                                )
                            }
                        }
                    }
                    
                    Text(
                        text = day.date.formatShortDate(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(Dimensions.SpaceXS))
                    
                    // Weather condition text
                    Text(
                        text = getWeatherConditionText(day.weatherCode),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Score circle — prominent visual anchor on the right
                ScoreCircle(
                    score = suitability.score,
                    color = ratingColor
                )
            }
            
            Spacer(modifier = Modifier.height(Dimensions.SpaceM))
            
            // Weather metrics row — activity-aware, compact
            WeatherMetricsRow(
                day = day,
                selectedActivity = selectedActivity
            )
            
            Spacer(modifier = Modifier.height(Dimensions.SpaceM))
            
            // Bottom: Rating with contextual reason
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rating indicator dot
                Box(
                    modifier = Modifier
                        .size(Dimensions.SpaceS)
                        .background(ratingColor, CircleShape)
                )
                
                Spacer(modifier = Modifier.width(Dimensions.SpaceS))
                
                Text(
                    text = ratingLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = ratingColor
                )
                
                Text(
                    text = " · ",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Text(
                    text = getReasonText(day, selectedActivity),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Weather condition icon with subtle background — the visual that tells 
 * you sunny vs rainy at a glance.
 */
@Composable
private fun WeatherIcon(
    weatherCode: Int,
    modifier: Modifier = Modifier
) {
    val icon = getWeatherIcon(weatherCode)
    val iconColor = MaterialTheme.colorScheme.onSurfaceVariant
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(
                color = iconColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(Dimensions.SpaceM)
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null, // Described by text below
            modifier = Modifier.size(Dimensions.IconL),
            tint = iconColor
        )
    }
}

/**
 * Maps weather codes (WMO standard) to Material icons.
 * Same mapping as DayDetailScreen for consistency.
 */
@Composable
private fun getWeatherIcon(weatherCode: Int): ImageVector {
    return when (weatherCode) {
        0, 1 -> Icons.Default.WbSunny
        2, 3 -> Icons.Default.WbCloudy
        in 45..48 -> Icons.Default.Cloud
        in 51..67 -> Icons.Default.WaterDrop
        in 71..77, in 85..86 -> Icons.Default.AcUnit
        in 80..82 -> Icons.Default.WaterDrop
        else -> Icons.Default.WbSunny
    }
}

/**
 * Human-readable weather condition text from WMO weather code.
 */
@Composable
private fun getWeatherConditionText(weatherCode: Int): String {
    return when (weatherCode) {
        0 -> stringResource(R.string.weather_clear)
        1 -> stringResource(R.string.weather_mainly_clear)
        2 -> stringResource(R.string.weather_partly_cloudy)
        3 -> stringResource(R.string.weather_overcast)
        in 45..48 -> stringResource(R.string.weather_fog)
        in 51..55 -> stringResource(R.string.weather_drizzle)
        in 56..67 -> stringResource(R.string.weather_rain)
        in 71..77 -> stringResource(R.string.weather_snow)
        in 80..82 -> stringResource(R.string.weather_showers)
        in 85..86 -> stringResource(R.string.weather_snow_showers)
        else -> stringResource(R.string.weather_clear)
    }
}

/**
 * Prominent score circle — the visual anchor that draws the eye.
 * Inspired by Airbnb's rating circles and review scores.
 */
@Composable
private fun ScoreCircle(
    score: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(Dimensions.Space5XL)
            .background(
                color = color.copy(alpha = 0.12f),
                shape = CircleShape
            )
    ) {
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

/**
 * Compact weather metrics — shows the 3 most relevant data points.
 * Activity-aware: skiing shows snow, surfing shows wind, etc.
 */
@Composable
private fun WeatherMetricsRow(
    day: DailyWeather,
    selectedActivity: ActivityType,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceL)
    ) {
        // Temperature — always relevant
        MetricChip(
            icon = Icons.Default.WbSunny,
            value = day.temperatureMax.formatTemperatureRange(day.temperatureMin)
        )
        
        // Activity-specific metrics
        when (selectedActivity) {
            ActivityType.SKIING -> {
                val snowfallText = if (day.snowfallSum > 0) {
                    stringResource(R.string.snowfall_amount, day.snowfallSum.toInt())
                } else {
                    stringResource(R.string.no_fresh_snow)
                }
                MetricChip(
                    icon = Icons.Default.AcUnit,
                    value = snowfallText
                )
                MetricChip(
                    icon = Icons.Default.Air,
                    value = day.windSpeedMax.formatWindSpeed()
                )
            }
            ActivityType.SURFING -> {
                MetricChip(
                    icon = Icons.Default.Air,
                    value = day.windSpeedMax.formatWindSpeed()
                )
                MetricChip(
                    icon = Icons.Default.WaterDrop,
                    value = day.precipitationProbability.formatPrecipitationChance()
                )
            }
            ActivityType.OUTDOOR_SIGHTSEEING -> {
                MetricChip(
                    icon = Icons.Default.WaterDrop,
                    value = day.precipitationProbability.formatPrecipitationChance()
                )
                MetricChip(
                    icon = Icons.Default.Air,
                    value = day.windSpeedMax.formatWindSpeed()
                )
            }
            ActivityType.INDOOR_SIGHTSEEING -> {
                MetricChip(
                    icon = Icons.Default.WaterDrop,
                    value = day.precipitationProbability.formatPrecipitationChance()
                )
                MetricChip(
                    icon = Icons.Default.Cloud,
                    value = day.cloudCoverAvg.formatCloudCover()
                )
            }
        }
    }
}

/**
 * Minimal metric display — icon + value, no labels.
 * The icon is self-explanatory; labels add noise.
 */
@Composable
private fun MetricChip(
    icon: ImageVector,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceXS)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(Dimensions.SpaceM),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
    tempMax: Double = 22.0,
    tempMin: Double = 14.0,
    precipProb: Int = 15,
    windSpeed: Double = 18.0,
    uvIndex: Double = 5.0,
    cloudCover: Int = 30,
    snowfall: Double = 0.0
): DailyWeather {
    val date = LocalDate(2024, 7, 15 + daysFromNow)
    return DailyWeather(
        date = date,
        temperatureMax = tempMax,
        temperatureMin = tempMin,
        precipitationProbability = precipProb,
        precipitationSum = 0.0,
        windSpeedMax = windSpeed,
        uvIndexMax = uvIndex,
        cloudCoverAvg = cloudCover,
        snowfallSum = snowfall,
        weatherCode = 1,
        suitabilityScores = SuitabilityCalculator.calculateScores(
            temperatureMax = tempMax,
            temperatureMin = tempMin,
            precipitationProbability = precipProb,
            windSpeedMax = windSpeed,
            uvIndexMax = uvIndex,
            cloudCoverAvg = cloudCover,
            snowfallSum = snowfall
        )
    )
}

private val previewDailyWeather = listOf(
    createPreviewDailyWeather(0, tempMax = 24.0, tempMin = 16.0, precipProb = 5, windSpeed = 12.0, cloudCover = 20),
    createPreviewDailyWeather(1, tempMax = 22.0, tempMin = 15.0, precipProb = 0, windSpeed = 8.0, cloudCover = 25),
    createPreviewDailyWeather(2, tempMax = 18.0, tempMin = 12.0, precipProb = 75, windSpeed = 20.0, cloudCover = 85),
    createPreviewDailyWeather(3, tempMax = 15.0, tempMin = 10.0, precipProb = 90, windSpeed = 35.0, cloudCover = 95),
    createPreviewDailyWeather(4, tempMax = 26.0, tempMin = 18.0, precipProb = 10, windSpeed = 22.0, cloudCover = 15),
    createPreviewDailyWeather(5, tempMax = 20.0, tempMin = 13.0, precipProb = 25, windSpeed = 15.0, cloudCover = 45),
    createPreviewDailyWeather(6, tempMax = 19.0, tempMin = 12.0, precipProb = 40, windSpeed = 18.0, cloudCover = 70)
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
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(Dimensions.SpaceL),
            verticalArrangement = Arrangement.spacedBy(Dimensions.SpaceM)
        ) {
            DayCard(
                day = previewDailyWeather.first(),
                selectedActivity = ActivityType.OUTDOOR_SIGHTSEEING,
                isBestDay = true,
                onClick = {}
            )
            DayCard(
                day = previewDailyWeather[2],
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
            onActivitySelected = {}
        )
    }
}
