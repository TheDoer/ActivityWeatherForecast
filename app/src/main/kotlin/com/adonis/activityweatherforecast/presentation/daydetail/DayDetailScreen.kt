package com.adonis.activityweatherforecast.presentation.daydetail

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.domain.model.ActivitySuitability
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.domain.model.DailyWeather
import com.adonis.activityweatherforecast.domain.model.SuitabilityRating
import com.adonis.activityweatherforecast.presentation.ui.theme.ActivityWeatherForecastTheme
import com.adonis.activityweatherforecast.presentation.ui.theme.Dimensions
import com.adonis.activityweatherforecast.presentation.util.formatDayName
import com.adonis.activityweatherforecast.presentation.util.formatPrecipitationChance
import com.adonis.activityweatherforecast.presentation.util.formatShortDate
import com.adonis.activityweatherforecast.presentation.util.formatTemperatureRange
import com.adonis.activityweatherforecast.presentation.util.formatWindSpeed
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    day: DailyWeather,
    cityName: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            contentPadding = PaddingValues(Dimensions.Default),
            verticalArrangement = Arrangement.spacedBy(Dimensions.Large)
        ) {
            // Weather Overview Card
            item {
                WeatherOverviewCard(day = day)
            }

            // Activity Scores Section
            item {
                Text(
                    text = stringResource(R.string.activity_scores),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                ActivityScoresGrid(day = day)
            }

            // Weather Details Section
            item {
                Text(
                    text = stringResource(R.string.weather_details),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                WeatherDetailsCard(day = day)
            }
        }
    }
}

@Composable
private fun WeatherOverviewCard(
    day: DailyWeather,
    modifier: Modifier = Modifier,
) {
    val overviewDescription = stringResource(
        R.string.cd_weather_overview,
        day.temperatureMax.toInt(),
        day.temperatureMin.toInt()
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = Dimensions.CardElevationMedium,
                shape = RoundedCornerShape(Dimensions.CardCornerRadiusLarge),
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .semantics { contentDescription = overviewDescription },
        shape = RoundedCornerShape(Dimensions.CardCornerRadiusLarge),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.XLarge),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Temperature display
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WbSunny,
                    contentDescription = null,
                    modifier = Modifier.size(Dimensions.IconXLarge),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(Dimensions.Default))
                Column {
                    Text(
                        text = "${day.temperatureMax.toInt()}°",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.low_temp, day.temperatureMin.toInt()),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimensions.Large))

            // Quick stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickStatItem(
                    icon = Icons.Default.WaterDrop,
                    value = day.precipitationProbability.formatPrecipitationChance(),
                    label = stringResource(R.string.rain)
                )
                QuickStatItem(
                    icon = Icons.Default.Air,
                    value = day.windSpeedMax.formatWindSpeed(),
                    label = stringResource(R.string.wind)
                )
                QuickStatItem(
                    icon = Icons.Default.Cloud,
                    value = "${day.cloudCoverAvg}%",
                    label = stringResource(R.string.cloud)
                )
            }
        }
    }
}

@Composable
private fun QuickStatItem(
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
            contentDescription = label,
            modifier = Modifier.size(Dimensions.IconMedium),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(Dimensions.XSmall))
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
private fun ActivityScoresGrid(
    day: DailyWeather,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimensions.Medium)
    ) {
        ActivityType.entries.forEach { activityType ->
            val suitability = day.getSuitability(activityType)
            ActivityScoreCard(
                activityType = activityType,
                suitability = suitability
            )
        }
    }
}

@Composable
private fun ActivityScoreCard(
    activityType: ActivityType,
    suitability: ActivitySuitability,
    modifier: Modifier = Modifier,
) {
    val scoreColor = when (suitability.rating) {
        SuitabilityRating.EXCELLENT -> Color(0xFF4CAF50)
        SuitabilityRating.GOOD -> Color(0xFF8BC34A)
        SuitabilityRating.FAIR -> Color(0xFFFFC107)
        SuitabilityRating.POOR -> Color(0xFFFF5722)
    }

    val activityName = stringResource(activityType.labelResId)
    val ratingLabel = stringResource(suitability.rating.labelResId)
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
                elevation = Dimensions.CardElevation,
                shape = RoundedCornerShape(Dimensions.CardCornerRadius),
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .semantics { contentDescription = cardDescription },
        shape = RoundedCornerShape(Dimensions.CardCornerRadius),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.CardPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activityName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(Dimensions.XSmall))
                Text(
                    text = stringResource(R.string.conditions_format, ratingLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = scoreColor
                )
            }

            // Score badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Dimensions.BadgeSizeLarge)
                    .clip(CircleShape)
                    .background(scoreColor)
            ) {
                Text(
                    text = suitability.score.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun WeatherDetailsCard(
    day: DailyWeather,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = Dimensions.CardElevation,
                shape = RoundedCornerShape(Dimensions.CardCornerRadius),
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(Dimensions.CardCornerRadius),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.CardPaddingLarge)
        ) {
            WeatherDetailRow(
                label = stringResource(R.string.temperature),
                value = day.temperatureMax.formatTemperatureRange(day.temperatureMin)
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimensions.Medium),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            WeatherDetailRow(
                label = stringResource(R.string.wind),
                value = day.windSpeedMax.formatWindSpeed()
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimensions.Medium),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            WeatherDetailRow(
                label = stringResource(R.string.rain),
                value = day.precipitationProbability.formatPrecipitationChance()
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimensions.Medium),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            WeatherDetailRow(
                label = stringResource(R.string.cloud),
                value = "${day.cloudCoverAvg}%"
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimensions.Medium),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            WeatherDetailRow(
                label = stringResource(R.string.uv_index),
                value = day.uvIndexMax.toInt().toString()
            )
            if (day.snowfallSum > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = Dimensions.Medium),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                WeatherDetailRow(
                    label = stringResource(R.string.snowfall),
                    value = "${day.snowfallSum.toInt()} cm"
                )
            }
        }
    }
}

@Composable
private fun WeatherDetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Preview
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
            onBackClick = {}
        )
    }
}
