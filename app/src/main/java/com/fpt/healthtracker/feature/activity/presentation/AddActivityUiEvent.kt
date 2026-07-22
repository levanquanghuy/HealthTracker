package com.fpt.healthtracker.feature.activity.presentation

import com.fpt.healthtracker.feature.activity.domain.model.ActivityType

sealed interface AddActivityUiEvent {
    data class ActivitySelected(
        val activityType: ActivityType
    ) : AddActivityUiEvent

    data class DurationChanged(
        val value: String
    ) : AddActivityUiEvent

    data object AddClicked : AddActivityUiEvent
}

sealed interface AddActivityEffect {
    data object ActivityAdded : AddActivityEffect
}