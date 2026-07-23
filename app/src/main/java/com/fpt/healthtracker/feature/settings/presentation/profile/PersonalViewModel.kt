package com.fpt.healthtracker.feature.settings.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.usecase.CalculateBmiUseCase
import com.fpt.healthtracker.feature.profile.domain.usecase.GetUserProfileUseCase
import com.fpt.healthtracker.feature.profile.domain.usecase.ProfileValidationError
import com.fpt.healthtracker.feature.profile.domain.usecase.SaveUserProfileUseCase
import com.fpt.healthtracker.feature.profile.domain.usecase.ValidateUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import javax.inject.Inject

@HiltViewModel
class PersonalViewModel @Inject constructor(
    private val getUserProfile: GetUserProfileUseCase,
    private val saveUserProfile: SaveUserProfileUseCase,
    private val validateUserProfile: ValidateUserProfileUseCase,
    private val calculateBmi: CalculateBmiUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonalUiState())
    val uiState = _uiState.asStateFlow()

    private var formWasLoaded = false

    init {
        observeProfile()
    }

    fun onEvent(event: PersonalUiEvent) {
        when (event) {
            is PersonalUiEvent.FullNameChanged ->
                edit { copy(fullName = event.value) }
            is PersonalUiEvent.BirthDateChanged ->
                edit { copy(birthDate = event.value) }
            is PersonalUiEvent.GenderChanged ->
                edit { copy(gender = event.value) }
            is PersonalUiEvent.WeightChanged ->
                edit { copy(weight = event.value) }
            is PersonalUiEvent.HeightChanged ->
                edit { copy(height = event.value) }
            is PersonalUiEvent.ActivityLevelChanged ->
                edit { copy(activityLevel = event.value) }
            is PersonalUiEvent.WeightGoalChanged ->
                edit { copy(weightGoal = event.value) }
            PersonalUiEvent.SaveClicked -> save()
        }
    }

    private fun observeProfile() {
        viewModelScope.launch {
            getUserProfile().collect { profile ->
                _uiState.update { state ->
                    if (formWasLoaded) {
                        state.copy(
                            currentProfile = profile,
                            currentBmi = calculateBmi(profile)
                        )
                    } else {
                        formWasLoaded = true
                        state.copy(
                            currentProfile = profile,
                            currentBmi = calculateBmi(profile),
                            fullName = profile.fullName,
                            birthDate = profile.birthDate.format(
                                DATE_FORMATTER
                            ),
                            gender = profile.gender,
                            weight = profile.weightKg.toEditableText(),
                            height = profile.heightCm.toEditableText(),
                            activityLevel = profile.activityLevel,
                            weightGoal = profile.weightGoal,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    private fun edit(
        block: PersonalUiState.() -> PersonalUiState
    ) {
        _uiState.update {
            it.block().copy(
                errorMessageRes = null,
                wasSaved = false
            )
        }
    }

    private fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val birthDate = parseDate(state.birthDate)
        val weight = parseDecimal(state.weight)
        val height = parseDecimal(state.height)

        if (birthDate == null) {
            showError(R.string.settings_error_birth_date)
            return
        }

        if (
            state.gender == null ||
            state.activityLevel == null ||
            state.weightGoal == null ||
            weight == null ||
            height == null
        ) {
            showError(R.string.error_invalid_profile)
            return
        }

        val profile = UserProfile(
            id = state.currentProfile?.id ?: 1,
            fullName = state.fullName.trim(),
            birthDate = birthDate,
            gender = state.gender,
            heightCm = height,
            weightKg = weight,
            activityLevel = state.activityLevel,
            weightGoal = state.weightGoal
        )

        val validationError = validateUserProfile(profile)
        if (validationError != null) {
            showError(validationError.toMessageRes())
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessageRes = null,
                    wasSaved = false
                )
            }

            try {
                saveUserProfile.invoke(profile)
                _uiState.update {
                    it.copy(
                        currentProfile = profile,
                        currentBmi = calculateBmi(profile),
                        isSaving = false,
                        wasSaved = true
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessageRes = R.string.error_save_profile
                    )
                }
            }
        }
    }

    private fun parseDate(value: String): LocalDate? {
        return runCatching {
            LocalDate.parse(value, DATE_FORMATTER)
        }.getOrNull()
    }

    private fun parseDecimal(value: String): Double? {
        return value.trim()
            .replace(',', '.')
            .toDoubleOrNull()
    }

    private fun showError(messageRes: Int) {
        _uiState.update {
            it.copy(
                errorMessageRes = messageRes,
                wasSaved = false
            )
        }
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

    private fun Double.toEditableText(): String {
        return if (this % 1.0 == 0.0) {
            toInt().toString()
        } else {
            toString()
        }
    }

    companion object {
        private val DATE_FORMATTER = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT)
    }
}
