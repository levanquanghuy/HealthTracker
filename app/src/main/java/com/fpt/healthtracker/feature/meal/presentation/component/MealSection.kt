package com.fpt.healthtracker.feature.meal.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fpt.healthtracker.core.util.formatQuantity
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.meal.domain.model.MealEntry
import kotlin.math.roundToInt

@Composable
fun MealSection(
    title: String,
    entries: List<MealEntry>,
    totalCalories: Double,
    onAddFood: () -> Unit,
    onDeleteEntry: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            MealSectionHeader(
                title = title,
                totalCalories = totalCalories
            )

            HorizontalDivider()

            if (entries.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_food_entries),
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 20.dp
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                entries.forEachIndexed { index, entry ->
                    MealEntryItem(
                        entry = entry,
                        onDelete = {
                            onDeleteEntry(entry.id)
                        }
                    )

                    if (index < entries.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(
                                horizontal = 16.dp
                            )
                        )
                    }
                }
            }

            HorizontalDivider()

            TextButton(
                onClick = onAddFood,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(text = stringResource(R.string.add_food))
            }
        }
    }
}

@Composable
private fun MealSectionHeader(
    title: String,
    totalCalories: Double
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 14.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = stringResource(R.string.calories, totalCalories.roundToInt()),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun MealEntryItem(
    entry: MealEntry,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
                end = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = entry.food.name,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = stringResource(
                    R.string.serving_quantity,
                    formatQuantity(entry.quantity),
                    entry.food.servingUnit
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = stringResource(R.string.calories, entry.totalCalories.roundToInt()),
            style = MaterialTheme.typography.labelLarge
        )

        IconButton(
            onClick = onDelete
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.delete_food, entry.food.name),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(
    name = "Meal Section - Empty",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
private fun MealSectionEmptyPreview() {
    MaterialTheme {
        MealSection(
            title = stringResource(R.string.meal_breakfast),
            entries = emptyList(),
            totalCalories = 0.0,
            onAddFood = {},
            onDeleteEntry = {}
        )
    }
}
