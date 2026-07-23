package com.fpt.healthtracker.feature.settings.presentation.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerButton
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerDimens
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerLoadingContent
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerSectionCard
import com.fpt.healthtracker.core.designsystem.component.HealthTrackerStatusMessage
import com.fpt.healthtracker.core.designsystem.component.screenContentPadding
import com.fpt.healthtracker.core.util.formatDecimal
import com.fpt.healthtracker.core.util.formatQuantity
import com.fpt.healthtracker.feature.profile.domain.model.BmiCategory
import com.fpt.healthtracker.feature.profile.presentation.component.ProfileActivityAndGoalFields
import com.fpt.healthtracker.feature.profile.presentation.component.ProfilePersonalInformationFields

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
        HealthTrackerLoadingContent()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(
            HealthTrackerDimens.spacingLarge
        )
    ) {
        item {
            CurrentProfileCard(state)
        }

        item {
            HealthTrackerSectionCard(
                title = stringResource(
                    R.string.settings_personal_information
                )
            ) {
                ProfilePersonalInformationFields(
                    fullName = state.fullName,
                    birthDate = state.birthDate,
                    gender = state.gender,
                    height = state.height,
                    weight = state.weight,
                    onFullNameChanged = {
                        onEvent(PersonalUiEvent.FullNameChanged(it))
                    },
                    onBirthDateChanged = {
                        onEvent(PersonalUiEvent.BirthDateChanged(it))
                    },
                    onGenderChanged = {
                        onEvent(PersonalUiEvent.GenderChanged(it))
                    },
                    onHeightChanged = {
                        onEvent(PersonalUiEvent.HeightChanged(it))
                    },
                    onWeightChanged = {
                        onEvent(PersonalUiEvent.WeightChanged(it))
                    }
                )
            }
        }

        item {
            HealthTrackerSectionCard(
                title = stringResource(
                    R.string.settings_activity_and_goal
                )
            ) {
                ProfileActivityAndGoalFields(
                    activityLevel = state.activityLevel,
                    weightGoal = state.weightGoal,
                    onActivityLevelChanged = {
                        onEvent(
                            PersonalUiEvent.ActivityLevelChanged(it)
                        )
                    },
                    onWeightGoalChanged = {
                        onEvent(PersonalUiEvent.WeightGoalChanged(it))
                    },
                    showActivityLevelNumber = true
                )
            }
        }

        item {
            state.errorMessageRes?.let {
                HealthTrackerStatusMessage(
                    text = stringResource(it),
                    color = MaterialTheme.colorScheme.error,
                    background = MaterialTheme.colorScheme.errorContainer
                )
                Spacer(
                    modifier = Modifier.height(
                        HealthTrackerDimens.spacingMedium
                    )
                )
            }

            if (state.wasSaved) {
                HealthTrackerStatusMessage(
                    text = stringResource(
                        R.string.personal_saved_successfully
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    background =
                        MaterialTheme.colorScheme.primaryContainer
                )
                Spacer(
                    modifier = Modifier.height(
                        HealthTrackerDimens.spacingMedium
                    )
                )
            }

            HealthTrackerButton(
                text = stringResource(
                    if (state.isSaving) {
                        R.string.saving_profile
                    } else {
                        R.string.settings_save_changes
                    }
                ),
                onClick = {
                    onEvent(PersonalUiEvent.SaveClicked)
                },
                enabled = !state.isSaving,
                loading = state.isSaving,
                icon = Icons.Default.Save,
                modifier = Modifier.fillMaxWidth()
            )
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
                        formatQuantity(profile.heightCm),
                        formatQuantity(profile.weightKg)
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.bmi_label))
                Text(
                    text = bmi?.let {
                        formatDecimal(
                            value = it,
                            minimumFractionDigits = 1
                        )
                    } ?: stringResource(R.string.not_available),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (bmi != null) {
                    Text(
                        text = stringResource(
                            BmiCategory.from(bmi).labelRes()
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@StringRes
private fun BmiCategory.labelRes(): Int {
    return when (this) {
        BmiCategory.UNDERWEIGHT -> R.string.bmi_underweight
        BmiCategory.NORMAL -> R.string.bmi_normal
        BmiCategory.OVERWEIGHT -> R.string.bmi_overweight
        BmiCategory.OBESE -> R.string.bmi_obese
    }
}
