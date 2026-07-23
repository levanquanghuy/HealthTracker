package com.fpt.healthtracker.feature.activity.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerButton
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerLoadingContent
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerSelectableListItem
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerTextField
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerTopBar
import kotlin.math.roundToInt

@Composable
fun AddActivityScreenRoute(
    onBack: () -> Unit,
    onActivityAdded: () -> Unit,
    viewModel: AddActivityViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AddActivityEffect.ActivityAdded -> {
                    onActivityAdded()
                }
            }
        }
    }

    AddActivityScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack
    )
}

@Composable
fun AddActivityScreen(
    state: AddActivityUiState,
    onEvent: (AddActivityUiEvent) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            HealthTrackerTopBar(
                title = stringResource(R.string.add_activity),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = stringResource(R.string.select_activity_type),
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium
            )

            if (state.isLoading) {
                HealthTrackerLoadingContent(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp
                    ),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = state.activityTypes,
                        key = { it.id }
                    ) { activityType ->
                        HealthTrackerSelectableListItem(
                            title = activityType.localizedName(),
                            trailingText = stringResource(
                                R.string.activity_met,
                                activityType.met
                            ),
                            selected =
                                state.selectedActivityType?.id ==
                                        activityType.id,
                            onClick = {
                                onEvent(
                                    AddActivityUiEvent.ActivitySelected(
                                        activityType
                                    )
                                )
                            }
                        )
                    }
                }
            }

            AddActivityPanel(
                state = state,
                onDurationChanged = {
                    onEvent(
                        AddActivityUiEvent.DurationChanged(it)
                    )
                },
                onAddClicked = {
                    onEvent(AddActivityUiEvent.AddClicked)
                }
            )
        }
    }
}

@Composable
private fun AddActivityPanel(
    state: AddActivityUiState,
    onDurationChanged: (String) -> Unit,
    onAddClicked: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val selectedActivity = state.selectedActivityType

            if (selectedActivity == null) {
                Text(
                    text = stringResource(
                        R.string.select_activity_prompt
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = selectedActivity.localizedName(),
                    style = MaterialTheme.typography.titleMedium
                )

                HealthTrackerTextField(
                    value = state.durationMinutes,
                    onValueChange = onDurationChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.duration),
                    suffix = stringResource(R.string.minutes),
                    keyboardType = KeyboardType.Number
                )

                state.estimatedCalories?.let { calories ->
                    Text(
                        text = stringResource(
                            R.string.estimated_calories,
                            calories.roundToInt()
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            state.errorMessageRes?.let { errorRes ->
                Text(
                    text = stringResource(errorRes),
                    color = MaterialTheme.colorScheme.error
                )
            }

            HealthTrackerButton(
                text = stringResource(R.string.add_to_diary),
                onClick = onAddClicked,
                modifier = Modifier.fillMaxWidth(),
                enabled =
                    selectedActivity != null &&
                        !state.isSaving,
                loading = state.isSaving
            )
        }
    }
}
