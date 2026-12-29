package com.adonis.activityweatherforecast.presentation.daydetail

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Surfing
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.SuitabilityRating
import com.adonis.activityweatherforecast.presentation.ui.theme.ActivityWeatherForecastTheme
import com.adonis.activityweatherforecast.presentation.ui.theme.CloudTileBackground
import com.adonis.activityweatherforecast.presentation.ui.theme.CloudTileIcon
import com.adonis.activityweatherforecast.presentation.ui.theme.Dimensions
import com.adonis.activityweatherforecast.presentation.ui.theme.NegativeFactorBackground
import com.adonis.activityweatherforecast.presentation.ui.theme.PositiveFactorBackground
import com.adonis.activityweatherforecast.presentation.ui.theme.RainTileBackground
import com.adonis.activityweatherforecast.presentation.ui.theme.RainTileIcon
import com.adonis.activityweatherforecast.presentation.ui.theme.SnowTileBackground
import com.adonis.activityweatherforecast.presentation.ui.theme.SnowTileIcon
import com.adonis.activityweatherforecast.presentation.ui.theme.SuitabilityColors
import com.adonis.activityweatherforecast.presentation.ui.theme.TempTileBackground
import com.adonis.activityweatherforecast.presentation.ui.theme.TempTileIcon
import com.adonis.activityweatherforecast.presentation.ui.theme.UvTileBackground
import com.adonis.activityweatherforecast.presentation.ui.theme.UvTileIcon
import com.adonis.activityweatherforecast.presentation.ui.theme.WindTileBackground
import com.adonis.activityweatherforecast.presentation.ui.theme.WindTileIcon
import com.adonis.activityweatherforecast.presentation.util.formatDayName
import com.adonis.activityweatherforecast.presentation.util.formatPrecipitationChance
import com.adonis.activityweatherforecast.presentation.util.formatShortDate
import com.adonis.activityweatherforecast.presentation.util.formatWindSpeed
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    day: DailyWeather,
    cityName: String,
    initialActivity: ActivityType,
    isFavorite: Boolean,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedActivity by remember { mutableStateOf(initialActivity) }
    val suitability = day.getSuitability(selectedActivity)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${day.date.formatDayName()}, ${day.date.formatShortDate()}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = cityName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                            imageVector = if (isFavorite) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = if (isFavorite) {
                                stringResource(R.string.cd_remove_favorite)
                            } else {
                                stringResource(R.string.cd_favorite)
                            },
                            tint = if (isFavorite) {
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(vertical = Dimensions.SpaceL),
            verticalArrangement = Arrangement.spacedBy(Dimensions.SpaceXXL)
        ) {
            item {
                ActivityTabRow(
                    selectedActivity = selectedActivity,
                    onActivitySelected = { selectedActivity = it },
                    day = day,
                    modifier = Modifier.padding(horizontal = Dimensions.SpaceL)
                )
            }

            item {
                HeroScoreCard(
                    day = day,
                    suitability = suitability,
                    activityType = selectedActivity,
                    modifier = Modifier.padding(horizontal = Dimensions.SpaceL)
                )
            }

            item {
                ScoreBreakdownSection(
                    day = day,
                    activityType = selectedActivity
                )
            }

            item {
                Text(
                    text = stringResource(R.string.compare_activities),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = Dimensions.SpaceL)
                )
            }

            item {
                ActivityShowcaseRow(
                    day = day,
                    selectedActivity = selectedActivity
                )
            }

            item {
                ConditionsAtAGlance(
                    day = day,
                    modifier = Modifier.padding(horizontal = Dimensions.SpaceL)
                )
            }
        }
    }
}

@Composable
private fun ActivityTabRow(
    selectedActivity: ActivityType,
    onActivitySelected: (ActivityType) -> Unit,
    day: DailyWeather,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val selectedIndex = ActivityType.entries.indexOf(selectedActivity)

    LaunchedEffect(selectedActivity) {
        if (selectedIndex >= 0) {
            listState.animateScrollToItem(selectedIndex)
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceS)
    ) {
        items(ActivityType.entries.toList()) { activity ->
            val score = day.getSuitability(activity).score
            FilterChip(
                selected = activity == selectedActivity,
                onClick = { onActivitySelected(activity) },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceXS)
                    ) {
                        Text(stringResource(activity.shortLabelResId))
                        Text(
                            text = score.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (activity == selectedActivity) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                SuitabilityColors.forScore(score)
                            }
                        )
                    }
                },
                modifier = Modifier.height(Dimensions.ChipHeight),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
private fun HeroScoreCard(
    day: DailyWeather,
    suitability: ActivitySuitability,
    activityType: ActivityType,
    modifier: Modifier = Modifier,
) {
    val scoreColor = SuitabilityColors.forRating(suitability.rating)
    val ratingLabel = stringResource(suitability.rating.labelResId)
    val activityName = stringResource(activityType.labelResId)

    val cardDescription = stringResource(
        R.string.cd_activity_score,
        activityName,
        suitability.score,
        ratingLabel
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = Dimensions.SpaceXS,
                shape = RoundedCornerShape(Dimensions.SpaceXXL),
                ambientColor = scoreColor.copy(alpha = 0.1f),
                spotColor = scoreColor.copy(alpha = 0.2f)
            )
            .semantics { contentDescription = cardDescription },
        shape = RoundedCornerShape(Dimensions.SpaceXXL),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.SpaceXXL),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = activityName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = ratingLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = scoreColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                WeatherIllustration(
                    weatherCode = day.weatherCode,
                    modifier = Modifier.size(Dimensions.IconXXL)
                )
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceXXL))

            AnimatedScoreRing(
                score = suitability.score,
                color = scoreColor,
                modifier = Modifier.size(Dimensions.ScoreRingSize)
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceL))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HeroStatItem(
                    icon = Icons.Default.Thermostat,
                    value = "${day.temperatureMax.toInt()}°/${day.temperatureMin.toInt()}°",
                    label = stringResource(R.string.temperature)
                )
                HeroStatItem(
                    icon = Icons.Default.WaterDrop,
                    value = day.precipitationProbability.formatPrecipitationChance(),
                    label = stringResource(R.string.rain)
                )
                HeroStatItem(
                    icon = Icons.Default.Air,
                    value = day.windSpeedMax.formatWindSpeed(),
                    label = stringResource(R.string.wind)
                )
            }
        }
    }
}

@Composable
private fun AnimatedScoreRing(
    score: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    var animationPlayed by remember { mutableStateOf(false) }
    var targetProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(score) {
        animationPlayed = false
        targetProgress = score / 100f
        animationPlayed = true
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) targetProgress else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "score_animation"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = Dimensions.SpaceL.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            val center = Offset(size.width / 2, size.height / 2)

            drawCircle(
                color = SuitabilityColors.RingBackground,
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp),
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = stringResource(R.string.score_out_of_100),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeatherIllustration(
    weatherCode: Int,
    modifier: Modifier = Modifier,
) {
    val (icon, label) = when (weatherCode) {
        0 -> Icons.Default.WbSunny to stringResource(R.string.weather_clear)
        1 -> Icons.Default.WbSunny to stringResource(R.string.weather_mainly_clear)
        2 -> Icons.Default.WbCloudy to stringResource(R.string.weather_partly_cloudy)
        3 -> Icons.Default.WbCloudy to stringResource(R.string.weather_overcast)
        in 45..48 -> Icons.Default.Cloud to stringResource(R.string.weather_fog)
        in 51..55 -> Icons.Default.WaterDrop to stringResource(R.string.weather_drizzle)
        in 56..67 -> Icons.Default.WaterDrop to stringResource(R.string.weather_rain)
        in 71..77 -> Icons.Default.AcUnit to stringResource(R.string.weather_snow)
        in 80..82 -> Icons.Default.WaterDrop to stringResource(R.string.weather_showers)
        in 85..86 -> Icons.Default.AcUnit to stringResource(R.string.weather_snow_showers)
        else -> Icons.Default.WbSunny to stringResource(R.string.weather_clear)
    }

    val iconColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(Dimensions.IconXL),
                tint = iconColor
            )
        }
        Spacer(modifier = Modifier.height(Dimensions.SpaceXS))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HeroStatItem(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(Dimensions.SpaceXXL),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(Dimensions.SpaceXS))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ScoreBreakdownSection(
    day: DailyWeather,
    activityType: ActivityType,
    modifier: Modifier = Modifier,
) {
    val factors = getScoreFactors(day, activityType)

    Column(modifier = modifier.padding(horizontal = Dimensions.SpaceL)) {
        Text(
            text = stringResource(R.string.what_affects_score),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceM))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceM)
        ) {
            factors.forEach { factor ->
                FactorPill(
                    factor = factor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

data class ScoreFactor(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val isPositive: Boolean,
)

@Composable
private fun getScoreFactors(day: DailyWeather, activityType: ActivityType): List<ScoreFactor> {
    return when (activityType) {
        ActivityType.SKIING -> listOf(
            ScoreFactor(
                icon = Icons.Default.AcUnit,
                label = stringResource(R.string.snowfall),
                value = "${day.snowfallSum.toInt()}cm",
                isPositive = day.snowfallSum >= 1
            ),
            ScoreFactor(
                icon = Icons.Default.Thermostat,
                label = stringResource(R.string.temperature),
                value = "${day.temperatureMax.toInt()}°",
                isPositive = day.temperatureMax < 5
            ),
            ScoreFactor(
                icon = Icons.Default.Air,
                label = stringResource(R.string.wind),
                value = day.windSpeedMax.formatWindSpeed(),
                isPositive = day.windSpeedMax < 30
            )
        )
        ActivityType.SURFING -> listOf(
            ScoreFactor(
                icon = Icons.Default.Air,
                label = stringResource(R.string.wind),
                value = day.windSpeedMax.formatWindSpeed(),
                isPositive = day.windSpeedMax in 10.0..35.0
            ),
            ScoreFactor(
                icon = Icons.Default.Thermostat,
                label = stringResource(R.string.temperature),
                value = "${day.temperatureMax.toInt()}°",
                isPositive = day.temperatureMax >= 15
            ),
            ScoreFactor(
                icon = Icons.Default.WaterDrop,
                label = stringResource(R.string.rain),
                value = day.precipitationProbability.formatPrecipitationChance(),
                isPositive = day.precipitationProbability < 50
            )
        )
        ActivityType.OUTDOOR_SIGHTSEEING -> listOf(
            ScoreFactor(
                icon = Icons.Default.Thermostat,
                label = stringResource(R.string.temperature),
                value = "${day.temperatureAvg.toInt()}°",
                isPositive = day.temperatureAvg in 15.0..28.0
            ),
            ScoreFactor(
                icon = Icons.Default.WaterDrop,
                label = stringResource(R.string.rain),
                value = day.precipitationProbability.formatPrecipitationChance(),
                isPositive = day.precipitationProbability < 30
            ),
            ScoreFactor(
                icon = Icons.Default.Air,
                label = stringResource(R.string.wind),
                value = day.windSpeedMax.formatWindSpeed(),
                isPositive = day.windSpeedMax < 25
            )
        )
        ActivityType.INDOOR_SIGHTSEEING -> listOf(
            ScoreFactor(
                icon = Icons.Default.WaterDrop,
                label = stringResource(R.string.rain),
                value = day.precipitationProbability.formatPrecipitationChance(),
                isPositive = day.precipitationProbability >= 50
            ),
            ScoreFactor(
                icon = Icons.Default.Cloud,
                label = stringResource(R.string.cloud),
                value = "${day.cloudCoverAvg}%",
                isPositive = day.cloudCoverAvg >= 60
            )
        )
    }
}

@Composable
private fun FactorPill(
    factor: ScoreFactor,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (factor.isPositive) {
        PositiveFactorBackground
    } else {
        NegativeFactorBackground
    }
    val accentColor = if (factor.isPositive) SuitabilityColors.Good else SuitabilityColors.Poor

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Dimensions.SpaceL),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.SpaceM),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = factor.icon,
                contentDescription = null,
                modifier = Modifier.size(Dimensions.SpaceXXL),
                tint = accentColor
            )
            Spacer(modifier = Modifier.height(Dimensions.SpaceS))
            Text(
                text = factor.value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = factor.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActivityShowcaseRow(
    day: DailyWeather,
    selectedActivity: ActivityType,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceL),
        contentPadding = PaddingValues(horizontal = Dimensions.SpaceL)
    ) {
        items(ActivityType.entries.toList()) { activity ->
            val suitability = day.getSuitability(activity)
            val isSelected = activity == selectedActivity

            ActivityShowcaseCard(
                activityType = activity,
                suitability = suitability,
                isSelected = isSelected
            )
        }
    }
}

@Composable
private fun ActivityShowcaseCard(
    activityType: ActivityType,
    suitability: ActivitySuitability,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val scoreColor = SuitabilityColors.forRating(suitability.rating)
    val activityName = stringResource(activityType.labelResId)
    val ratingLabel = stringResource(suitability.rating.labelResId)
    val tagline = getActivityTagline(activityType, suitability.rating)

    val gradientColors = SuitabilityColors.gradientForRating(suitability.rating)

    Surface(
        modifier = modifier
            .width(Dimensions.ShowcaseCardWidth)
            .height(Dimensions.ShowcaseCardHeight),
        shape = RoundedCornerShape(Dimensions.CardCornerRadius),
        shadowElevation = if (isSelected) Dimensions.SpaceS else Dimensions.SpaceXXS
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(gradientColors)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimensions.SpaceL),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = getActivityIcon(activityType),
                        contentDescription = null,
                        modifier = Modifier.size(Dimensions.Space3XL),
                        tint = Color.White
                    )

                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Dimensions.SpaceS))
                                .background(Color.White.copy(alpha = 0.3f))
                                .padding(horizontal = Dimensions.SpaceS, vertical = Dimensions.SpaceXS)
                        ) {
                            Text(
                                text = stringResource(R.string.selected),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = activityName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(Dimensions.SpaceXS))
                    Text(
                        text = tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceS)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(Dimensions.IconXL)
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Text(
                            text = suitability.score.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }
                    Text(
                        text = ratingLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun getActivityTagline(activityType: ActivityType, rating: SuitabilityRating): String {
    return when (activityType) {
        ActivityType.SKIING -> when (rating) {
            SuitabilityRating.EXCELLENT -> stringResource(R.string.tagline_skiing_excellent)
            SuitabilityRating.GOOD -> stringResource(R.string.tagline_skiing_good)
            SuitabilityRating.FAIR -> stringResource(R.string.tagline_skiing_fair)
            SuitabilityRating.POOR -> stringResource(R.string.tagline_skiing_poor)
        }
        ActivityType.SURFING -> when (rating) {
            SuitabilityRating.EXCELLENT -> stringResource(R.string.tagline_surfing_excellent)
            SuitabilityRating.GOOD -> stringResource(R.string.tagline_surfing_good)
            SuitabilityRating.FAIR -> stringResource(R.string.tagline_surfing_fair)
            SuitabilityRating.POOR -> stringResource(R.string.tagline_surfing_poor)
        }
        ActivityType.OUTDOOR_SIGHTSEEING -> when (rating) {
            SuitabilityRating.EXCELLENT -> stringResource(R.string.tagline_outdoor_excellent)
            SuitabilityRating.GOOD -> stringResource(R.string.tagline_outdoor_good)
            SuitabilityRating.FAIR -> stringResource(R.string.tagline_outdoor_fair)
            SuitabilityRating.POOR -> stringResource(R.string.tagline_outdoor_poor)
        }
        ActivityType.INDOOR_SIGHTSEEING -> when (rating) {
            SuitabilityRating.EXCELLENT -> stringResource(R.string.tagline_indoor_excellent)
            SuitabilityRating.GOOD -> stringResource(R.string.tagline_indoor_good)
            SuitabilityRating.FAIR -> stringResource(R.string.tagline_indoor_fair)
            SuitabilityRating.POOR -> stringResource(R.string.tagline_indoor_poor)
        }
    }
}

private fun getActivityIcon(activityType: ActivityType): ImageVector {
    return when (activityType) {
        ActivityType.SKIING -> Icons.Default.AcUnit
        ActivityType.SURFING -> Icons.Default.Surfing
        ActivityType.OUTDOOR_SIGHTSEEING -> Icons.Default.Park
        ActivityType.INDOOR_SIGHTSEEING -> Icons.Default.Museum
    }
}

@Composable
private fun ConditionsAtAGlance(
    day: DailyWeather,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.conditions_at_glance),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(Dimensions.SpaceL))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceM)
        ) {
            ConditionTile(
                icon = Icons.Default.AcUnit,
                title = stringResource(R.string.snowfall),
                primary = "${day.snowfallSum.toInt()}cm",
                secondary = if (day.snowfallSum >= 1) stringResource(R.string.fresh_snow) else stringResource(R.string.none_expected),
                backgroundColor = SnowTileBackground,
                iconTint = SnowTileIcon,
                modifier = Modifier.weight(1f)
            )

            ConditionTile(
                icon = Icons.Default.Thermostat,
                title = stringResource(R.string.temperature),
                primary = "${day.temperatureMin.toInt()}°/${day.temperatureMax.toInt()}°",
                secondary = stringResource(R.string.low_high),
                backgroundColor = TempTileBackground,
                iconTint = TempTileIcon,
                modifier = Modifier.weight(1f)
            )

            ConditionTile(
                icon = Icons.Default.Air,
                title = stringResource(R.string.wind),
                primary = day.windSpeedMax.formatWindSpeed(),
                secondary = getWindDescription(day.windSpeedMax),
                backgroundColor = WindTileBackground,
                iconTint = WindTileIcon,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(Dimensions.SpaceM))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceM)
        ) {
            ConditionTile(
                icon = Icons.Default.WaterDrop,
                title = stringResource(R.string.precipitation),
                primary = day.precipitationProbability.formatPrecipitationChance(),
                secondary = if (day.precipitationSum > 0) "${day.precipitationSum}mm" else stringResource(R.string.none_expected),
                backgroundColor = RainTileBackground,
                iconTint = RainTileIcon,
                modifier = Modifier.weight(1f)
            )

            ConditionTile(
                icon = Icons.Default.WbSunny,
                title = stringResource(R.string.uv_index),
                primary = day.uvIndexMax.toInt().toString(),
                secondary = getUvDescription(day.uvIndexMax),
                backgroundColor = UvTileBackground,
                iconTint = UvTileIcon,
                modifier = Modifier.weight(1f)
            )

            ConditionTile(
                icon = Icons.Default.Cloud,
                title = stringResource(R.string.cloud),
                primary = "${day.cloudCoverAvg}%",
                secondary = getCloudDescription(day.cloudCoverAvg),
                backgroundColor = CloudTileBackground,
                iconTint = CloudTileIcon,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ConditionTile(
    icon: ImageVector,
    title: String,
    primary: String,
    secondary: String,
    backgroundColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Dimensions.SpaceL),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.SpaceM),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(Dimensions.BadgeS)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(Dimensions.IconS),
                    tint = iconTint
                )
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceS))

            Text(
                text = primary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = secondary,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun getWindDescription(windSpeed: Double): String {
    return when {
        windSpeed < 10 -> stringResource(R.string.wind_calm)
        windSpeed < 20 -> stringResource(R.string.wind_light)
        windSpeed < 30 -> stringResource(R.string.wind_moderate)
        windSpeed < 50 -> stringResource(R.string.wind_strong)
        else -> stringResource(R.string.wind_very_strong)
    }
}

@Composable
private fun getCloudDescription(cloudCover: Int): String {
    return when {
        cloudCover < 20 -> stringResource(R.string.cloud_clear)
        cloudCover < 50 -> stringResource(R.string.cloud_partly)
        cloudCover < 80 -> stringResource(R.string.cloud_mostly)
        else -> stringResource(R.string.cloud_overcast)
    }
}

@Composable
private fun getUvDescription(uvIndex: Double): String {
    return when {
        uvIndex < 3 -> stringResource(R.string.uv_low)
        uvIndex < 6 -> stringResource(R.string.uv_moderate)
        uvIndex < 8 -> stringResource(R.string.uv_high)
        uvIndex < 11 -> stringResource(R.string.uv_very_high)
        else -> stringResource(R.string.uv_extreme)
    }
}

private val previewDay = DailyWeather(
    date = LocalDate(2024, 7, 15),
    temperatureMax = 28.0,
    temperatureMin = 18.0,
    precipitationProbability = 20,
    precipitationSum = 0.0,
    windSpeedMax = 15.0,
    uvIndexMax = 7.0,
    cloudCoverAvg = 30,
    snowfallSum = 0.0,
    weatherCode = 1,
    suitabilityScores = mapOf(
        ActivityType.SKIING to ActivitySuitability(ActivityType.SKIING, 15),
        ActivityType.SURFING to ActivitySuitability(ActivityType.SURFING, 72),
        ActivityType.OUTDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.OUTDOOR_SIGHTSEEING, 88),
        ActivityType.INDOOR_SIGHTSEEING to ActivitySuitability(ActivityType.INDOOR_SIGHTSEEING, 35)
    )
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DayDetailScreenPreview() {
    ActivityWeatherForecastTheme {
        DayDetailScreen(
            day = previewDay,
            cityName = "London, United Kingdom",
            initialActivity = ActivityType.OUTDOOR_SIGHTSEEING,
            isFavorite = true,
            onBackClick = {},
            onToggleFavorite = {}
        )
    }
}