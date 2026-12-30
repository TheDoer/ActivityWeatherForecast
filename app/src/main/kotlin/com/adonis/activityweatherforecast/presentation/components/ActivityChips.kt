package com.adonis.activityweatherforecast.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.domain.model.ActivityType
import com.adonis.activityweatherforecast.presentation.ui.theme.Dimensions

/**
 * Shared activity selector component used by both ForecastScreen and DayDetailScreen.
 * Shows activity chips with stacked labels for sightseeing activities.
 * 
 * Uses black/white styling: black fill when selected, white with border when unselected.
 */
@Composable
fun ActivitySelector(
    selectedActivity: ActivityType,
    onActivitySelected: (ActivityType) -> Unit,
    modifier: Modifier = Modifier,
    showFadeEdge: Boolean = true,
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
            if (!showFadeEdge) return@derivedStateOf false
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
            contentPadding = PaddingValues(horizontal = Dimensions.SpaceL),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(ActivityType.entries.toList()) { activity ->
                ActivityChip(
                    activity = activity,
                    isSelected = activity == selectedActivity,
                    onClick = { onActivitySelected(activity) }
                )
            }
        }

        if (showEndFade) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(Dimensions.FadeEdgeWidth)
                    .height(Dimensions.ChipHeightTall)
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

/**
 * Individual activity chip with stacked labels for sightseeing activities.
 * 
 * Design decisions:
 * - Single-line for Skiing and Surfing (short names)
 * - Two-line stacked for Outdoor/Indoor Sightseeing (improves scannability)
 * - Black fill when selected, white with border when unselected (Airbnb-style)
 */
@Composable
fun ActivityChip(
    activity: ActivityType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activityName = stringResource(activity.labelResId)
    val selectionState = if (isSelected) {
        stringResource(R.string.state_selected)
    } else {
        stringResource(R.string.state_not_selected)
    }
    
    // Split long labels into two lines for better scannability
    val displayText = when (activity) {
        ActivityType.OUTDOOR_SIGHTSEEING -> stringResource(R.string.activity_outdoor_stacked)
        ActivityType.INDOOR_SIGHTSEEING -> stringResource(R.string.activity_indoor_stacked)
        else -> activityName
    }
    
    val isTallChip = activity == ActivityType.OUTDOOR_SIGHTSEEING || 
                     activity == ActivityType.INDOOR_SIGHTSEEING

    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(
                text = displayText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                lineHeight = MaterialTheme.typography.labelMedium.lineHeight
            )
        },
        modifier = modifier
            .height(if (isTallChip) Dimensions.ChipHeightTall else Dimensions.ChipHeight)
            .semantics {
                contentDescription = "$activityName activity. $selectionState"
                stateDescription = selectionState
            },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.onSurface,
            selectedLabelColor = MaterialTheme.colorScheme.surface,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = isSelected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.onSurface
        )
    )
}
