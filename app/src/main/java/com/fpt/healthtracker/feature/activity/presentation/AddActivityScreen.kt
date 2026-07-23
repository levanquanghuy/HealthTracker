package com.fpt.healthtracker.feature.activity.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityScreen(
    state: AddActivityUiState,
    onEvent: (AddActivityUiEvent) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.add_activity))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(
                                R.string.back
                            )
                        )
                    }
                }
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
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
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
                        ActivityTypeItem(
                            activityType = activityType,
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
private fun ActivityTypeItem(
    activityType: ActivityType,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = color,
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = activityType.localizedName(),
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = stringResource(
                    R.string.activity_met,
                    activityType.met
                ),
                style = MaterialTheme.typography.labelLarge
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

                OutlinedTextField(
                    value = state.durationMinutes,
                    onValueChange = onDurationChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.duration))
                    },
                    suffix = {
                        Text(stringResource(R.string.minutes))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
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

            Button(
                onClick = onAddClicked,
                modifier = Modifier.fillMaxWidth(),
                enabled =
                    selectedActivity != null &&
                            !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Text(text = stringResource(R.string.add_to_diary))
            }
        }
    }
}

