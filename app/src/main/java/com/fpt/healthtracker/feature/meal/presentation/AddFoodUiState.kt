package com.fpt.healthtracker.feature.meal.presentation

import androidx.annotation.StringRes
import com.fpt.healthtracker.feature.meal.domain.model.Food
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import java.time.LocalDate

data class AddFoodUiState(
    val mealType: MealType? = null,
    val selectedDate: LocalDate? = null,
    val query: String = "",
    val foods: List<Food> = emptyList(),
    val selectedFood: Food? = null,
    val quantity: String = "",
    val showCustomFoodDialog: Boolean = false,
    val customFoodName: String = "",
    val customServingSize: String = "",
    val customServingUnit: String = "",
    val customCalories: String = "",
    val isSaving: Boolean = false,
    @param:StringRes val errorMessageRes: Int? = null
) {
    val estimatedCalories: Double?
        get() {
            val food = selectedFood ?: return null
            val quantityValue = quantity.toDoubleOrNull() ?: return null

            if (food.servingSize <= 0) return null

            return quantityValue /
                    food.servingSize *
                    food.caloriesPerServing
        }
}
