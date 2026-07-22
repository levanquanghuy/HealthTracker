package com.fpt.healthtracker.feature.activity.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.core.designsystem.component.DateSelector
import com.fpt.healthtracker.feature.activity.presentation.component.ActivityEntrySection
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun ActivityEntryScreenRoute(
    onAddActivity: (LocalDate) -> Unit,
    viewModel: ActivityEntryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ActivityEntryScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onAddActivity = onAddActivity
    )
}

@Composable
fun ActivityEntryScreen(
    state: ActivityEntryUiState,
    onEvent: (ActivityEntryUiEvent) -> Unit,
    onAddActivity: (LocalDate) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            DateSelector(
                selectedDate = state.selectedDate,
                onPrevious = {
                    onEvent(
                        ActivityEntryUiEvent.PreviousDateClicked
                    )
                },
                onNext = {
                    onEvent(
                        ActivityEntryUiEvent.NextDateClicked
                    )
                }
            )
        }

        item {
            Button(
                onClick = {
                    onAddActivity(state.selectedDate)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Thêm hoạt động")
            }
        }

        when {
            state.isLoading -> {
                item {
                    CircularProgressIndicator()
                }
            }

            state.errorMessage != null -> {
                item {
                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            state.entries.isEmpty() -> {
                item {
                    Text(
                        text = "Chưa có hoạt động trong ngày",
                        modifier = Modifier.padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                items(
                    items = state.entries,
                    key = { it.id }
                ) { entry ->
                    ActivityEntrySection(
                        entry = entry,
                        onDelete = {
                            onEvent(
                                ActivityEntryUiEvent.DeleteEntryClicked(
                                    entry.id
                                )
                            )
                        }
                    )
                }
            }
        }

        item {
            Text(
                text = buildString {
                    append("Tổng: ")
                    append(state.totalDurationMinutes)
                    append(" phút • ")
                    append(state.totalCaloriesBurned.roundToInt())
                    append(" kcal")
                },
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}