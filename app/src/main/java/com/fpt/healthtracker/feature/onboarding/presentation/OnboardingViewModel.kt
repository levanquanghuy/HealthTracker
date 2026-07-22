package com.fpt.healthtracker.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.usecase.SaveUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val saveUserProfile: SaveUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<OnboardingEffect>()
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: OnboardingUiEvent) {
        when (event) {
            is OnboardingUiEvent.FullNameChanged ->
                update { copy(fullName = event.value) }

            is OnboardingUiEvent.BirthDateChanged ->
                update { copy(birthDate = event.value) }

            is OnboardingUiEvent.GenderChanged ->
                update { copy(gender = event.value) }

            is OnboardingUiEvent.HeightChanged ->
                update { copy(height = event.value) }

            is OnboardingUiEvent.WeightChanged ->
                update { copy(weight = event.value) }

            is OnboardingUiEvent.ActivityLevelChanged ->
                update { copy(activityLevel = event.value) }

            is OnboardingUiEvent.WeightGoalChanged ->
                update { copy(weightGoal = event.value) }

            OnboardingUiEvent.ContinueClicked -> {
                continueToActivityAndGoal()
            }

            OnboardingUiEvent.BackClicked -> {
                update {
                    copy(
                        currentStep = OnboardingStep.PERSONAL_INFO,
                        errorMessageRes = null
                    )
                }
            }

            OnboardingUiEvent.SaveClicked -> save()
        }
    }

    private fun update(
        block: OnboardingUiState.() -> OnboardingUiState
    ) {
        _uiState.update(block)
    }

    private fun continueToActivityAndGoal() {
        val state = _uiState.value

        val birthDate = parseBirthDate(state.birthDate)
        val height = state.height.toDoubleOrNull()
        val weight = state.weight.toDoubleOrNull()

        val isInvalid =
            state.fullName.isBlank() ||
                    birthDate == null ||
                    birthDate.isAfter(LocalDate.now()) ||
                    state.gender == null ||
                    height == null ||
                    height <= 0 ||
                    weight == null ||
                    weight <= 0

        if (isInvalid) {
            update {
                copy(
                    errorMessageRes =
                        R.string.error_invalid_profile
                )
            }
            return
        }

        update {
            copy(
                currentStep =
                    OnboardingStep.ACTIVITY_AND_GOAL,
                errorMessageRes = null
            )
        }
    }

    private fun parseBirthDate(
        value: String
    ): LocalDate? {
        val formatter =
            DateTimeFormatter
                .ofPattern("dd/MM/uuuu")
                .withResolverStyle(
                    ResolverStyle.STRICT
                )

        return runCatching {
            LocalDate.parse(value, formatter)
        }.getOrNull()
    }

    private fun save() {
        val state = _uiState.value

        val activityLevel = state.activityLevel
        val weightGoal = state.weightGoal
        val gender = state.gender

        if (
            activityLevel == null ||
            weightGoal == null ||
            gender == null
        ) {
            update {
                copy(
                    errorMessageRes =
                        R.string.error_select_activity_and_goal
                )
            }
            return
        }

        val birthDate =
            parseBirthDate(state.birthDate) ?: return

        val height =
            state.height.toDoubleOrNull() ?: return

        val weight =
            state.weight.toDoubleOrNull() ?: return

        val profile = UserProfile(
            fullName = state.fullName.trim(),
            birthDate = birthDate,
            gender = gender,
            heightCm = height,
            weightKg = weight,
            activityLevel = activityLevel,
            weightGoal = weightGoal
        )

        viewModelScope.launch {
            update { copy(isSaving = true, errorMessageRes = null) }

            runCatching {
                saveUserProfile.invoke(profile)
            }.onSuccess {
                update { copy(isSaving = false) }
                _effects.send(OnboardingEffect.ProfileSaved)
            }.onFailure {
                update {
                    copy(
                        isSaving = false,
                        errorMessageRes = R.string.error_save_profile
                    )
                }
            }
        }
    }
}
