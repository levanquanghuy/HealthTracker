package com.fpt.healthtracker.feature.onboarding.presentation

import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal

sealed interface OnboardingUiEvent {
    data class FullNameChanged(val value: String) : OnboardingUiEvent
    data class BirthDateChanged(val value: String) : OnboardingUiEvent
    data class GenderChanged(val value: Gender) : OnboardingUiEvent
    data class HeightChanged(val value: String) : OnboardingUiEvent
    data class WeightChanged(val value: String) : OnboardingUiEvent

    data class ActivityLevelChanged(
        val value: ActivityLevel
    ) : OnboardingUiEvent

    data class WeightGoalChanged(
        val value: WeightGoal
    ) : OnboardingUiEvent

    data object ContinueClicked: OnboardingUiEvent
    data object BackClicked: OnboardingUiEvent
    data object SaveClicked : OnboardingUiEvent
}

sealed interface OnboardingEffect {
    data object ProfileSaved : OnboardingEffect
}
