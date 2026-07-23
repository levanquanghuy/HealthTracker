package com.fpt.healthtracker.feature.activity.presentation

import androidx.annotation.StringRes
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
import java.time.LocalDate

data class AddActivityUiState(
    val selectedDate: LocalDate? = null,
    val activityTypes: List<ActivityType> = emptyList(),
    val selectedActivityType: ActivityType? = null,
    val durationMinutes: String = "",
    val weightKg: Double? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    @param:StringRes val errorMessageRes: Int? = null
) {
    val estimatedCalories: Double?
        get() {
            val activity = selectedActivityType ?: return null
            val duration = durationMinutes.toIntOrNull() ?: return null
            val weight = weightKg ?: return null

            if (duration <= 0 || weight <= 0) return null

            return activity.met * weight * (duration / 60.0)
        }
}
