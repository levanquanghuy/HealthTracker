package com.fpt.healthtracker.feature.onboarding.presentation

import com.fpt.healthtracker.feature.profile.domain.model.Gender

data class OnboardingUiState(
    val fullName: String = "",
    val birthDate: String = "",
    val gender: Gender? = null,
    val height: String = "",
    val weight: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)
