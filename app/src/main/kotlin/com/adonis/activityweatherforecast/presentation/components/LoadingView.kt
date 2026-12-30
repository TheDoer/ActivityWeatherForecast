package com.adonis.activityweatherforecast.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.presentation.ui.theme.ActivityWeatherForecastTheme
import com.adonis.activityweatherforecast.presentation.ui.theme.Dimensions

/**
 * Loading view with Airbnb-inspired clean design.
 * Uses the app's primary dark color for the spinner with optional message.
 */
@Composable
fun LoadingView(
    modifier: Modifier = Modifier,
    message: String? = null,
) {
    val loadingDescription = stringResource(R.string.cd_loading)
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = loadingDescription }
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.onSurface,
            strokeWidth = 3.dp,
            modifier = Modifier.size(Dimensions.IconXL)
        )
        
        if (message != null) {
            Spacer(modifier = Modifier.height(Dimensions.SpaceL))
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingViewPreview() {
    ActivityWeatherForecastTheme {
        LoadingView()
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingViewWithMessagePreview() {
    ActivityWeatherForecastTheme {
        LoadingView(
            message = "Loading forecast..."
        )
    }
}
