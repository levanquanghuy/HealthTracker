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

            OnboardingUiEvent.SaveClicked -> save()
        }
    }

    private fun update(
        block: OnboardingUiState.() -> OnboardingUiState
    ) {
        _uiState.update(block)
    }

    private fun save() {
        val state = _uiState.value

        val dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT)

        val birthDate = runCatching {
            LocalDate.parse(state.birthDate, dateFormatter)
        }.getOrNull()

        val height = state.height.toDoubleOrNull()
        val weight = state.weight.toDoubleOrNull()

        if (
            state.fullName.isBlank() ||
            birthDate == null ||
            state.gender == null ||
            height == null ||
            weight == null
        ) {
            update {
                copy(errorMessageRes = R.string.error_invalid_profile)
            }
            return
        }

        val profile = UserProfile(
            fullName = state.fullName.trim(),
            birthDate = birthDate,
            gender = state.gender,
            heightCm = height,
            weightKg = weight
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
