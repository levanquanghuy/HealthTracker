package com.fpt.healthtracker.feature.onboarding.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal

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
                containerColor = Color.White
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
        color = Color(0xFF006B5F),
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
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = state.fullName,
        onValueChange = {
            onEvent(OnboardingUiEvent.FullNameChanged(it))
        },
        label = {
            Text(stringResource(R.string.full_name))
        },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF006B5F)
        )
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = state.birthDate,
        onValueChange = {
            onEvent(OnboardingUiEvent.BirthDateChanged(it))
        },
        label = {
            Text(stringResource(R.string.birth_date))
        },
        placeholder = {
            Text(stringResource(R.string.birth_date_hint))
        },
        singleLine = true
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
        text = stringResource(R.string.gender),
        fontWeight = FontWeight.Medium
    )

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        GenderOption(
            modifier = Modifier.weight(1f),
            text = stringResource(R.string.gender_male),
            icon = Icons.Default.Male,
            selected = state.gender == Gender.MALE,
            onClick = {
                onEvent(OnboardingUiEvent.GenderChanged(Gender.MALE))
            }
        )

        Spacer(modifier = Modifier.width(10.dp))

        GenderOption(
            modifier = Modifier.weight(1f),
            text = stringResource(R.string.gender_female),
            icon = Icons.Default.Female,
            selected = state.gender == Gender.FEMALE,
            onClick = {
                onEvent(OnboardingUiEvent.GenderChanged(Gender.FEMALE))
            }
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            modifier = Modifier.weight(1f),
            value = state.height,
            onValueChange = {
                onEvent(OnboardingUiEvent.HeightChanged(it))
            },
            label = {
                Text(
                    text = stringResource(R.string.height),
                    fontSize = 15.sp
                )
            },
            trailingIcon = {
                Text(
                    text = stringResource(R.string.unit_centimeter),
                    fontWeight = FontWeight.Bold
                )
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.width(10.dp))

        OutlinedTextField(
            modifier = Modifier.weight(1f),
            value = state.weight,
            onValueChange = {
                onEvent(OnboardingUiEvent.WeightChanged(it))
            },
            label = {
                Text(
                    text = stringResource(R.string.weight),
                    fontSize = 15.sp
                )
            },
            trailingIcon = {
                Text(
                    text = stringResource(R.string.unit_kilogram),
                    fontWeight = FontWeight.Bold
                )
            },
            singleLine = true
        )
    }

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
    Text(
        text = stringResource(R.string.activity_level),
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(10.dp))

    ActivityLevel.entries.forEach { level ->
        SelectionOption(
            title = stringResource(level.titleRes()),
            description = stringResource(level.descriptionRes()),
            selected = state.activityLevel == level,
            onClick = {
                onEvent(OnboardingUiEvent.ActivityLevelChanged(level))
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = stringResource(R.string.weight_goal),
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(10.dp))

    WeightGoal.entries.forEach { goal ->
        SelectionOption(
            title = stringResource(goal.titleRes()),
            selected = state.weightGoal == goal,
            onClick = {
                onEvent(OnboardingUiEvent.WeightGoalChanged(goal))
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
    }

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
            color = Color.Red,
            fontSize = 14.sp
        )
    }
}

@Composable
fun GenderOption(
    modifier: Modifier,
    text: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) {
        Color(0xFF006B5F)
    } else {
        Color.Black
    }

    val contentColor = if (selected) {
        Color(0xFF006B5F)
    } else {
        Color.Black
    }

    Row(
        modifier = modifier
            .height(50.dp)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, color = contentColor)
    }
}

@Composable
private fun SelectionOption(
    title: String,
    description: String? = null,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) {
        Color(0xFF006B5F)
    } else {
        Color.LightGray
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = title,
                fontWeight = FontWeight.Medium
            )

            description?.let {
                Text(
                    text = it,
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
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
