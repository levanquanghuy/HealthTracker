package com.fpt.healthtracker.feature.settings.presentation.profile

import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal

sealed interface PersonalUiEvent {
    data class FullNameChanged(val value: String) : PersonalUiEvent
    data class BirthDateChanged(val value: String) : PersonalUiEvent
    data class GenderChanged(val value: Gender) : PersonalUiEvent
    data class WeightChanged(val value: String) : PersonalUiEvent
    data class HeightChanged(val value: String) : PersonalUiEvent
    data class ActivityLevelChanged(
        val value: ActivityLevel
    ) : PersonalUiEvent
    data class WeightGoalChanged(
        val value: WeightGoal
    ) : PersonalUiEvent
    data object SaveClicked : PersonalUiEvent
}
