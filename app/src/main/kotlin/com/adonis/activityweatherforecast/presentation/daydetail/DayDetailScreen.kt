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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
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
import com.adonis.activityweatherforecast.presentation.util.formatDayName
import com.adonis.activityweatherforecast.presentation.util.formatPrecipitationChance
import com.adonis.activityweatherforecast.presentation.util.formatShortDate
import com.adonis.activityweatherforecast.presentation.util.formatWindSpeed
import kotlinx.datetime.LocalDate

private object DetailColors {
    val Excellent = Color(0xFF2E7D32)
    val Good = Color(0xFF558B2F)
    val Fair = Color(0xFFE65100)
    val Poor = Color(0xFFD32F2F)
    val RingBackground = Color(0xFFE0E0E0)

    fun forRating(rating: SuitabilityRating): Color = when (rating) {
        SuitabilityRating.EXCELLENT -> Excellent
        SuitabilityRating.GOOD -> Good
        SuitabilityRating.FAIR -> Fair
        SuitabilityRating.POOR -> Poor
    }

    fun forScore(score: Int): Color = when {
        score >= 80 -> Excellent
        score >= 60 -> Good
        score >= 40 -> Fair
        else -> Poor
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    day: DailyWeather,
    cityName: String,
    initialActivity: ActivityType,
    onBackClick: () -> Unit,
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                ActivityTabRow(
                    selectedActivity = selectedActivity,
                    onActivitySelected = { selectedActivity = it },
                    day = day
                )
            }

            item {
                HeroScoreCard(
                    day = day,
                    suitability = suitability,
                    activityType = selectedActivity
                )
            }

            item {
                WhyThisScoreCard(
                    day = day,
                    activityType = selectedActivity,
                    suitability = suitability
                )
            }

            item {
                Text(
                    text = stringResource(R.string.activity_scores),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                ActivityComparisonRow(day = day, selectedActivity = selectedActivity)
            }

            item {
                Text(
                    text = stringResource(R.string.weather_details),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                WeatherMetricsGrid(day = day)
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
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ActivityType.entries.toList()) { activity ->
            val score = day.getSuitability(activity).score
            FilterChip(
                selected = activity == selectedActivity,
                onClick = { onActivitySelected(activity) },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(stringResource(activity.labelResId))
                        Text(
                            text = score.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (activity == selectedActivity) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                DetailColors.forScore(score)
                            }
                        )
                    }
                },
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
    val scoreColor = DetailColors.forRating(suitability.rating)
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
                elevation = 4.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = scoreColor.copy(alpha = 0.1f),
                spotColor = scoreColor.copy(alpha = 0.2f)
            )
            .semantics { contentDescription = cardDescription },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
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
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedScoreRing(
                score = suitability.score,
                color = scoreColor,
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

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
            val strokeWidth = 16.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            val center = Offset(size.width / 2, size.height / 2)

            drawCircle(
                color = DetailColors.RingBackground,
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
    val (icon, tint) = when {
        weatherCode in 0..1 -> Icons.Default.WbSunny to Color(0xFFFFA000)
        weatherCode in 2..3 -> Icons.Default.WbCloudy to Color(0xFF78909C)
        weatherCode in 45..48 -> Icons.Default.Cloud to Color(0xFF90A4AE)
        weatherCode in 51..67 || weatherCode in 80..82 -> Icons.Default.WaterDrop to Color(0xFF42A5F5)
        weatherCode in 71..77 || weatherCode in 85..86 -> Icons.Default.AcUnit to Color(0xFF81D4FA)
        else -> Icons.Default.WbSunny to Color(0xFFFFA000)
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = tint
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
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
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
private fun WhyThisScoreCard(
    day: DailyWeather,
    activityType: ActivityType,
    suitability: ActivitySuitability,
    modifier: Modifier = Modifier,
) {
    val factors = getScoreFactors(day, activityType)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.why_this_score),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            factors.forEach { factor ->
                FactorRow(factor = factor)
                Spacer(modifier = Modifier.height(8.dp))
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
                value = "${day.temperatureMax.toInt()}°C",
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
                value = "${day.temperatureMax.toInt()}°C",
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
                value = "${day.temperatureAvg.toInt()}°C",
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
private fun FactorRow(
    factor: ScoreFactor,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = factor.icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = factor.label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = factor.value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (factor.isPositive) DetailColors.Good else DetailColors.Poor)
        )
    }
}

@Composable
private fun ActivityComparisonRow(
    day: DailyWeather,
    selectedActivity: ActivityType,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(ActivityType.entries.toList()) { activity ->
            val suitability = day.getSuitability(activity)
            val isSelected = activity == selectedActivity

            ActivityMiniCard(
                activityType = activity,
                suitability = suitability,
                isSelected = isSelected
            )
        }
    }
}

@Composable
private fun ActivityMiniCard(
    activityType: ActivityType,
    suitability: ActivitySuitability,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val scoreColor = DetailColors.forRating(suitability.rating)
    val activityName = stringResource(activityType.labelResId)
    val ratingLabel = stringResource(suitability.rating.labelResId)

    Surface(
        modifier = modifier
            .width(100.dp)
            .shadow(
                elevation = if (isSelected) 4.dp else 1.dp,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = getActivityIcon(activityType),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = activityName,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(scoreColor)
            ) {
                Text(
                    text = suitability.score.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = ratingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = scoreColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun getActivityIcon(activityType: ActivityType): ImageVector {
    return when (activityType) {
        ActivityType.SKIING -> Icons.Default.AcUnit
        ActivityType.SURFING -> Icons.Default.Surfing
        ActivityType.OUTDOOR_SIGHTSEEING -> Icons.Default.WbSunny
        ActivityType.INDOOR_SIGHTSEEING -> Icons.Default.Cloud
    }
}

@Composable
private fun WeatherMetricsGrid(
    day: DailyWeather,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem(
                    icon = Icons.Default.Thermostat,
                    label = stringResource(R.string.high),
                    value = "${day.temperatureMax.toInt()}°C",
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    icon = Icons.Default.Thermostat,
                    label = stringResource(R.string.low),
                    value = "${day.temperatureMin.toInt()}°C",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem(
                    icon = Icons.Default.WaterDrop,
                    label = stringResource(R.string.rain),
                    value = day.precipitationProbability.formatPrecipitationChance(),
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    icon = Icons.Default.Air,
                    label = stringResource(R.string.wind),
                    value = day.windSpeedMax.formatWindSpeed(),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem(
                    icon = Icons.Default.Cloud,
                    label = stringResource(R.string.cloud),
                    value = "${day.cloudCoverAvg}%",
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    icon = Icons.Default.WbSunny,
                    label = stringResource(R.string.uv_index),
                    value = day.uvIndexMax.toInt().toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            if (day.snowfallSum > 0) {
                MetricItem(
                    icon = Icons.Default.AcUnit,
                    label = stringResource(R.string.snowfall),
                    value = "${day.snowfallSum.toInt()}cm"
                )
            }
        }
    }
}

@Composable
private fun MetricItem(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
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
            onBackClick = {}
        )
    }
}
