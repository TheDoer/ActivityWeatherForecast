package com.adonis.activityweatherforecast.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.adonis.activityweatherforecast.R
import com.adonis.activityweatherforecast.domain.model.AppError
import com.adonis.activityweatherforecast.presentation.ui.theme.ActivityWeatherForecastTheme
import com.adonis.activityweatherforecast.presentation.ui.theme.Dimensions

/**
 * Error view with Airbnb-inspired clean design.
 * Uses neutral colors with subtle icon background, matching the app's minimal theme.
 */
@Composable
fun ErrorView(
    error: AppError,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    val (icon, title) = getErrorDisplay(error)
    
    ErrorViewContent(
        icon = icon,
        title = title,
        message = error.message,
        showRetry = onRetry != null && error.isRetryable,
        onRetry = onRetry,
        modifier = modifier
    )
}

@Composable
private fun ErrorViewContent(
    icon: ImageVector,
    title: String,
    message: String,
    showRetry: Boolean,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val accessibilityLabel = "$title. $message"
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.Space3XL)
            .semantics { contentDescription = accessibilityLabel }
    ) {
        // Icon with subtle circular background
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(Dimensions.IconContainerLarge)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimensions.IconXL),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(Dimensions.SpaceXXL))
        
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(Dimensions.SpaceS))
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimensions.SpaceL)
        )
        
        if (showRetry && onRetry != null) {
            Spacer(modifier = Modifier.height(Dimensions.Space3XL))
            
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(Dimensions.SpaceS),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimensions.ButtonHeight)
            ) {
                Text(
                    text = stringResource(R.string.button_retry),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun getErrorDisplay(error: AppError): Pair<ImageVector, String> {
    return when (error) {
        is AppError.Network -> Icons.Outlined.WifiOff to stringResource(R.string.error_network)
        is AppError.Server -> Icons.Outlined.CloudOff to stringResource(R.string.error_server)
        is AppError.Client -> Icons.Outlined.Warning to stringResource(R.string.error_client)
        is AppError.Unknown -> Icons.Outlined.ErrorOutline to stringResource(R.string.error_generic)
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewNetworkPreview() {
    ActivityWeatherForecastTheme {
        ErrorView(
            error = AppError.Network(),
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewServerPreview() {
    ActivityWeatherForecastTheme {
        ErrorView(
            error = AppError.Server(code = 503),
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewClientPreview() {
    ActivityWeatherForecastTheme {
        ErrorView(
            error = AppError.Client(message = "City not found", code = 404),
            onRetry = null
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewUnknownPreview() {
    ActivityWeatherForecastTheme {
        ErrorView(
            error = AppError.Unknown(message = "An unexpected error occurred"),
            onRetry = {}
        )
    }
}
