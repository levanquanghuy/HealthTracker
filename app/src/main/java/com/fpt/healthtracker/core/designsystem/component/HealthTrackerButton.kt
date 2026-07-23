package com.fpt.healthtracker.core.designsystem.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun HealthTrackerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.heightIn(
            min = HealthTrackerDimens.minimumTouchTarget
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(HealthTrackerDimens.iconSmall),
                strokeWidth = HealthTrackerDimens.progressStroke,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        }

        if (loading || icon != null) {
            Spacer(modifier = Modifier.width(HealthTrackerDimens.spacingSmall))
        }
        Text(text = text)
    }
}
