package com.adonis.activityweatherforecast.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.presentation.ui.theme.ActivityWeatherForecastTheme

@Composable
fun LoadingView(
    modifier: Modifier = Modifier,
) {
    val loadingDescription = stringResource(R.string.cd_loading)
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = loadingDescription }
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingViewPreview() {
    ActivityWeatherForecastTheme {
        LoadingView()
    }
}
