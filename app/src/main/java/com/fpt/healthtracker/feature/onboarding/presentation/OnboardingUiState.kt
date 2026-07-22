package com.fpt.healthtracker.feature.onboarding.presentation

import androidx.annotation.StringRes
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal

data class OnboardingUiState(
    val currentStep: OnboardingStep = OnboardingStep.PERSONAL_INFO,
    val fullName: String = "",
    val birthDate: String = "",
    val gender: Gender? = null,
    val height: String = "",
    val weight: String = "",
    val activityLevel: ActivityLevel? = null,
    val weightGoal: WeightGoal? = null,
    val isSaving: Boolean = false,
    @param:StringRes val errorMessageRes: Int? = null
)
