package com.fpt.healthtracker.feature.meal.domain.model

import java.time.LocalDate

enum class MealType {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK
}

data class MealEntry(
    val id: Int = 0,
    val food: Food,
    val date: LocalDate,
    val mealType: MealType,
    val quantity: Double,
    val totalCalories: Double
)
