package com.fpt.healthtracker.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal
import com.fpt.healthtracker.feature.profile.domain.usecase.ProfileValidationError
import com.fpt.healthtracker.feature.profile.domain.usecase.SaveUserProfileUseCase
import com.fpt.healthtracker.feature.profile.domain.usecase.ValidateUserProfileUseCase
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
    private val saveUserProfile: SaveUserProfileUseCase,
    private val validateUserProfile: ValidateUserProfileUseCase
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
        validatedProfile(
            activityLevel = ActivityLevel.SEDENTARY,
            weightGoal = WeightGoal.MAINTAIN_WEIGHT
        ) ?: return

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

        val profile = validatedProfile(
            activityLevel = activityLevel,
            weightGoal = weightGoal
        ) ?: return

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

    private fun validatedProfile(
        activityLevel: ActivityLevel,
        weightGoal: WeightGoal
    ): UserProfile? {
        val state = _uiState.value
        val birthDate = parseBirthDate(state.birthDate)
        if (birthDate == null) {
            showError(R.string.settings_error_birth_date)
            return null
        }

        val height = state.height.parseDecimal()
        if (height == null) {
            showError(R.string.settings_error_height)
            return null
        }

        val weight = state.weight.parseDecimal()
        if (weight == null) {
            showError(R.string.settings_error_weight)
            return null
        }

        val gender = state.gender
        if (gender == null) {
            showError(R.string.error_invalid_profile)
            return null
        }

        val profile = UserProfile(
            fullName = state.fullName.trim(),
            birthDate = birthDate,
            gender = gender,
            heightCm = height,
            weightKg = weight,
            activityLevel = activityLevel,
            weightGoal = weightGoal
        )

        val validationError = validateUserProfile(profile)
        if (validationError != null) {
            showError(validationError.toMessageRes())
            return null
        }

        return profile
    }

    private fun showError(messageRes: Int) {
        update { copy(errorMessageRes = messageRes) }
    }

    private fun String.parseDecimal(): Double? {
        return trim()
            .replace(',', '.')
            .toDoubleOrNull()
    }

    private fun ProfileValidationError.toMessageRes(): Int {
        return when (this) {
            ProfileValidationError.INVALID_NAME ->
                R.string.settings_error_name
            ProfileValidationError.INVALID_BIRTH_DATE ->
                R.string.settings_error_birth_date
            ProfileValidationError.INVALID_HEIGHT ->
                R.string.settings_error_height
            ProfileValidationError.INVALID_WEIGHT ->
                R.string.settings_error_weight
        }
    }
}
