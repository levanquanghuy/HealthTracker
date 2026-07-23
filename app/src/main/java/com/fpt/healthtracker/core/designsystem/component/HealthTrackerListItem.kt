package com.fpt.healthtracker.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

@Composable
fun HealthTrackerDeletableListItem(
    title: String,
    subtitle: String,
    trailingText: String,
    deleteContentDescription: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle = MaterialTheme.typography.bodyLarge
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = HealthTrackerDimens.spacingLarge,
                top = HealthTrackerDimens.spacingMedium,
                bottom = HealthTrackerDimens.spacingMedium,
                end = HealthTrackerDimens.spacingExtraSmall
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                HealthTrackerDimens.spacingExtraSmall
            )
        ) {
            Text(
                text = title,
                style = titleStyle
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = trailingText,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = deleteContentDescription,
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun HealthTrackerSelectableListItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingText: String? = null,
    selectedContentDescription: String? = null,
    titleFontWeight: FontWeight? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        shape = RoundedCornerShape(
            HealthTrackerDimens.spacingMedium
        ),
        tonalElevation = HealthTrackerDimens.listItemElevation
    ) {
        Row(
            modifier = Modifier.padding(
                HealthTrackerDimens.spacingMedium
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(
                    HealthTrackerDimens.spacingExtraSmall
                )
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = titleFontWeight
                )
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            trailingText?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (selected && selectedContentDescription != null) {
                Spacer(
                    modifier = Modifier.width(
                        HealthTrackerDimens.spacingSmall
                    )
                )
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = selectedContentDescription,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
