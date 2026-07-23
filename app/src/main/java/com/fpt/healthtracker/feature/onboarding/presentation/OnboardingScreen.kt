package com.fpt.healthtracker.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal
import com.fpt.healthtracker.feature.profile.presentation.component.ProfileActivityAndGoalFields
import com.fpt.healthtracker.feature.profile.presentation.component.ProfilePersonalInformationFields

@Composable
fun OnboardingScreenRoute(
    viewModel: OnboardingViewModel = hiltViewModel(),
    onProfileSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OnboardingEffect.ProfileSaved -> onProfileSaved()
            }
        }
    }

    OnboardingScreen(
        state = state,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingUiEvent) -> Unit
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(state.currentStep) {
        scrollState.scrollTo(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(28.dp)
                ),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                OnboardingHeader(currentStep = state.currentStep)

                Spacer(modifier = Modifier.height(20.dp))

                when (state.currentStep) {
                    OnboardingStep.PERSONAL_INFO -> {
                        PersonalInformationStep(
                            state = state,
                            onEvent = onEvent
                        )
                    }

                    OnboardingStep.ACTIVITY_AND_GOAL -> {
                        ActivityAndGoalStep(
                            state = state,
                            onEvent = onEvent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingHeader(
    currentStep: OnboardingStep
) {
    val stepNumber = when (currentStep) {
        OnboardingStep.PERSONAL_INFO -> 1
        OnboardingStep.ACTIVITY_AND_GOAL -> 2
    }

    Text(
        text = stringResource(R.string.onboarding_title),
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = stringResource(
            R.string.onboarding_step_indicator,
            stepNumber
        ),
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = stringResource(
            when (currentStep) {
                OnboardingStep.PERSONAL_INFO ->
                    R.string.onboarding_description

                OnboardingStep.ACTIVITY_AND_GOAL ->
                    R.string.onboarding_activity_goal_description
            }
        )
    )
}

@Composable
private fun PersonalInformationStep(
    state: OnboardingUiState,
    onEvent: (OnboardingUiEvent) -> Unit
) {
    ProfilePersonalInformationFields(
        fullName = state.fullName,
        birthDate = state.birthDate,
        gender = state.gender,
        height = state.height,
        weight = state.weight,
        onFullNameChanged = {
            onEvent(OnboardingUiEvent.FullNameChanged(it))
        },
        onBirthDateChanged = {
            onEvent(OnboardingUiEvent.BirthDateChanged(it))
        },
        onGenderChanged = {
            onEvent(OnboardingUiEvent.GenderChanged(it))
        },
        onHeightChanged = {
            onEvent(OnboardingUiEvent.HeightChanged(it))
        },
        onWeightChanged = {
            onEvent(OnboardingUiEvent.WeightChanged(it))
        }
    )

    OnboardingError(messageRes = state.errorMessageRes)

    Spacer(modifier = Modifier.height(20.dp))

    ElevatedButton(
        onClick = {
            onEvent(OnboardingUiEvent.ContinueClicked)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.continue_label))
        Spacer(modifier = Modifier.width(7.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun ActivityAndGoalStep(
    state: OnboardingUiState,
    onEvent: (OnboardingUiEvent) -> Unit
) {
    ProfileActivityAndGoalFields(
        activityLevel = state.activityLevel,
        weightGoal = state.weightGoal,
        onActivityLevelChanged = {
            onEvent(OnboardingUiEvent.ActivityLevelChanged(it))
        },
        onWeightGoalChanged = {
            onEvent(OnboardingUiEvent.WeightGoalChanged(it))
        }
    )

    OnboardingError(messageRes = state.errorMessageRes)

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = {
                onEvent(OnboardingUiEvent.BackClicked)
            },
            enabled = !state.isSaving,
            modifier = Modifier.weight(1f)
        ) {
            Text(stringResource(R.string.back))
        }

        ElevatedButton(
            onClick = {
                onEvent(OnboardingUiEvent.SaveClicked)
            },
            enabled = !state.isSaving,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                stringResource(
                    if (state.isSaving) {
                        R.string.saving_profile
                    } else {
                        R.string.finish_onboarding
                    }
                )
            )
        }
    }
}

@Composable
private fun OnboardingError(
    messageRes: Int?
) {
    messageRes?.let {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(it),
            color = MaterialTheme.colorScheme.error,
            fontSize = 14.sp
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PersonalInformationStepPreview() {
    OnboardingScreen(
        state = OnboardingUiState(),
        onEvent = {}
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ActivityAndGoalStepPreview() {
    OnboardingScreen(
        state = OnboardingUiState(
            currentStep = OnboardingStep.ACTIVITY_AND_GOAL,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            weightGoal = WeightGoal.MAINTAIN_WEIGHT
        ),
        onEvent = {}
    )
}
