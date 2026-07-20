package com.fpt.healthtracker.feature.meal.presentation

import com.fpt.healthtracker.feature.meal.domain.model.MealEntry
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import java.time.LocalDate

data class MealDiaryUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val entries: List<MealEntry> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    fun entriesFor(type: MealType): List<MealEntry> {
        return entries.filter { it.mealType == type }
    }

    fun caloriesFor(type: MealType): Double {
        return entriesFor(type).sumOf { it.totalCalories }
    }

    val totalCalories: Double
        get() = entries.sumOf { it.totalCalories }
}