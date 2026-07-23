package com.fpt.healthtracker.feature.activity.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.DateSelector
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerConfirmationDialog
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDimens
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerEmptyState
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerErrorContent
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerLoadingContent
import com.fpt.healthtracker.core.designsystem.component.screenContentPadding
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
    var entryIdPendingDeletion by remember {
        mutableStateOf<Int?>(null)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = screenContentPadding(
                includesFloatingActionButton = true
            ),
            verticalArrangement = Arrangement.spacedBy(
                HealthTrackerDimens.spacingMedium
            )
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
                    },
                    onDateSelected = {
                        onEvent(
                            ActivityEntryUiEvent.DateSelected(it)
                        )
                    }
                )
            }

            item {
                Text(
                    text = stringResource(
                        R.string.activity_daily_total,
                        state.totalDurationMinutes,
                        state.totalCaloriesBurned.roundToInt()
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Start
                )
            }

            if (state.isLoading) {
                item {
                    HealthTrackerLoadingContent(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = HealthTrackerDimens
                                    .stateContentVerticalPadding
                            )
                    )
                }
            } else if (state.errorMessageRes != null) {
                item {
                    HealthTrackerErrorContent(
                        message = stringResource(state.errorMessageRes),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = HealthTrackerDimens
                                    .stateContentVerticalPadding
                            )
                    )
                }
            } else {
                items(
                    items = state.entries,
                    key = { it.id }
                ) { entry ->
                    ActivityEntrySection(
                        entry = entry,
                        onDelete = {
                            entryIdPendingDeletion = entry.id
                        }
                    )
                }
            }
        }

        if (
            !state.isLoading &&
            state.errorMessageRes == null &&
            state.entries.isEmpty()
        ) {
            HealthTrackerEmptyState(
                message = stringResource(R.string.activity_empty_day),
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        FloatingActionButton(
            onClick = {
                onAddActivity(state.selectedDate)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(HealthTrackerDimens.fabPadding)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(
                    R.string.add_activity
                )
            )
        }
    }

    if (entryIdPendingDeletion != null) {
        HealthTrackerConfirmationDialog(
            title = stringResource(R.string.confirm_delete_title),
            message = stringResource(
                R.string.confirm_delete_activity_message
            ),
            confirmLabel = stringResource(R.string.delete),
            dismissLabel = stringResource(R.string.cancel),
            onConfirm = {
                val entryId = entryIdPendingDeletion
                if (entryId != null) {
                    onEvent(
                        ActivityEntryUiEvent.DeleteEntryClicked(entryId)
                    )
                }
                entryIdPendingDeletion = null
            },
            onDismiss = {
                entryIdPendingDeletion = null
            }
        )
    }
}
