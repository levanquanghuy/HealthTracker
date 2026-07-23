package com.fpt.healthtracker.feature.activity.presentation.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDeletableListItem
import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import com.fpt.healthtracker.feature.activity.presentation.localizedName
import kotlin.math.roundToInt

@Composable
fun ActivityEntrySection(
    entry: ActivityEntry,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        HealthTrackerDeletableListItem(
            title = entry.activityType.localizedName(),
            subtitle = stringResource(
                R.string.activity_duration_met,
                entry.durationMinutes,
                entry.activityType.met.toString()
            ),
            trailingText = stringResource(
                R.string.calories,
                entry.caloriesBurned.roundToInt()
            ),
            deleteContentDescription = stringResource(
                R.string.delete_activity,
                entry.activityType.localizedName()
            ),
            onDelete = onDelete,
            titleStyle = MaterialTheme.typography.titleMedium
        )
    }
}
