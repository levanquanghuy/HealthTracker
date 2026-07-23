package com.fpt.healthtracker.feature.settings.presentation.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.onboarding.presentation.descriptionRes
import com.fpt.healthtracker.feature.onboarding.presentation.titleRes
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal
import java.util.Locale

@Composable
fun PersonalScreenRoute(
    viewModel: PersonalViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PersonalScreen(
        state = state,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun PersonalScreen(
    state: PersonalUiState,
    onEvent: (PersonalUiEvent) -> Unit
) {
    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CurrentProfileCard(state)
        }

        item {
            SectionCard(
                title = stringResource(
                    R.string.settings_personal_information
                )
            ) {
                PersonalInformationFields(state, onEvent)
            }
        }

        item {
            SectionCard(
                title = stringResource(
                    R.string.settings_activity_and_goal
                )
            ) {
                ActivityAndGoalFields(state, onEvent)
            }
        }

        item {
            state.errorMessageRes?.let {
                StatusMessage(
                    text = stringResource(it),
                    color = MaterialTheme.colorScheme.error,
                    background = MaterialTheme.colorScheme.errorContainer
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (state.wasSaved) {
                StatusMessage(
                    text = stringResource(
                        R.string.personal_saved_successfully
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    background =
                        MaterialTheme.colorScheme.primaryContainer
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    onEvent(PersonalUiEvent.SaveClicked)
                },
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(
                        if (state.isSaving) {
                            R.string.saving_profile
                        } else {
                            R.string.settings_save_changes
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun CurrentProfileCard(state: PersonalUiState) {
    val profile = state.currentProfile ?: return
    val bmi = state.currentBmi

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        R.string.current_profile
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(
                        R.string.settings_body_summary,
                        profile.heightCm.toDisplayText(),
                        profile.weightKg.toDisplayText()
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.bmi_label))
                Text(
                    text = bmi?.let {
                        String.format(Locale.getDefault(), "%.1f", it)
                    } ?: "—",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (bmi != null) {
                    Text(
                        text = stringResource(bmiCategoryRes(bmi)),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonalInformationFields(
    state: PersonalUiState,
    onEvent: (PersonalUiEvent) -> Unit
) {
    OutlinedTextField(
        value = state.fullName,
        onValueChange = {
            onEvent(PersonalUiEvent.FullNameChanged(it))
        },
        label = { Text(stringResource(R.string.full_name)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = state.birthDate,
        onValueChange = {
            onEvent(PersonalUiEvent.BirthDateChanged(it))
        },
        label = { Text(stringResource(R.string.birth_date)) },
        placeholder = {
            Text(stringResource(R.string.birth_date_hint))
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(14.dp))

    Text(
        text = stringResource(R.string.gender),
        fontWeight = FontWeight.Medium
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FilterChip(
            selected = state.gender == Gender.MALE,
            onClick = {
                onEvent(PersonalUiEvent.GenderChanged(Gender.MALE))
            },
            label = { Text(stringResource(R.string.gender_male)) },
            leadingIcon = {
                Icon(Icons.Default.Male, contentDescription = null)
            },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            selected = state.gender == Gender.FEMALE,
            onClick = {
                onEvent(PersonalUiEvent.GenderChanged(Gender.FEMALE))
            },
            label = { Text(stringResource(R.string.gender_female)) },
            leadingIcon = {
                Icon(Icons.Default.Female, contentDescription = null)
            },
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = state.weight,
            onValueChange = {
                onEvent(PersonalUiEvent.WeightChanged(it))
            },
            label = { Text(stringResource(R.string.weight)) },
            suffix = { Text(stringResource(R.string.unit_kilogram)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = state.height,
            onValueChange = {
                onEvent(PersonalUiEvent.HeightChanged(it))
            },
            label = { Text(stringResource(R.string.height)) },
            suffix = {
                Text(stringResource(R.string.unit_centimeter))
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ActivityAndGoalFields(
    state: PersonalUiState,
    onEvent: (PersonalUiEvent) -> Unit
) {
    Text(
        text = stringResource(R.string.activity_level),
        fontWeight = FontWeight.Medium
    )
    Spacer(modifier = Modifier.height(8.dp))

    ActivityLevel.entries.forEachIndexed { index, level ->
        SelectionRow(
            title = stringResource(
                R.string.settings_activity_level_number,
                index + 1,
                stringResource(level.titleRes())
            ),
            subtitle = stringResource(level.descriptionRes()),
            selected = state.activityLevel == level,
            onClick = {
                onEvent(PersonalUiEvent.ActivityLevelChanged(level))
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.weight_goal),
        fontWeight = FontWeight.Medium
    )
    Spacer(modifier = Modifier.height(8.dp))

    WeightGoal.entries.forEach { goal ->
        SelectionRow(
            title = stringResource(goal.titleRes()),
            selected = state.weightGoal == goal,
            onClick = {
                onEvent(PersonalUiEvent.WeightGoalChanged(goal))
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun SelectionRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = null)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = title)
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusMessage(
    text: String,
    color: Color,
    background: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = background,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            color = color,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@StringRes
private fun bmiCategoryRes(bmi: Double): Int {
    return when {
        bmi < 18.5 -> R.string.bmi_underweight
        bmi < 25.0 -> R.string.bmi_normal
        bmi < 30.0 -> R.string.bmi_overweight
        else -> R.string.bmi_obese
    }
}

private fun Double.toDisplayText(): String {
    return if (this % 1.0 == 0.0) {
        toInt().toString()
    } else {
        toString()
    }
}
