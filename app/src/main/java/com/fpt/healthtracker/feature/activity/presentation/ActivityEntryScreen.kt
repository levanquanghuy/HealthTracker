package com.fpt.healthtracker.feature.activity.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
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
    var entryIdPendingDeletion by remember {
        mutableStateOf<Int?>(null)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.errorMessageRes != null) {
                item {
                    Text(
                        text = stringResource(state.errorMessageRes),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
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
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.DirectionsRun,
                    contentDescription = null,
                    modifier = Modifier.size(52.dp),
                    tint = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.size(12.dp))
                Text(
                    text = stringResource(
                        R.string.activity_empty_day
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FloatingActionButton(
            onClick = {
                onAddActivity(state.selectedDate)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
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
        AlertDialog(
            onDismissRequest = {
                entryIdPendingDeletion = null
            },
            title = {
                Text(stringResource(R.string.confirm_delete_title))
            },
            text = {
                Text(
                    stringResource(
                        R.string.confirm_delete_activity_message
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val entryId = entryIdPendingDeletion
                        if (entryId != null) {
                            onEvent(
                                ActivityEntryUiEvent.DeleteEntryClicked(
                                    entryId
                                )
                            )
                        }
                        entryIdPendingDeletion = null
                    }
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        entryIdPendingDeletion = null
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
