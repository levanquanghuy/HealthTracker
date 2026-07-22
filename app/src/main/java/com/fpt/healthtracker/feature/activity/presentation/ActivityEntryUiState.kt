package com.fpt.healthtracker.feature.activity.presentation

import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import java.time.LocalDate

data class ActivityEntryUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val entries: List<ActivityEntry> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val totalCaloriesBurned: Double
        get() = entries.sumOf { it.caloriesBurned }

    val totalDurationMinutes: Int
        get() = entries.sumOf { it.durationMinutes }
}

