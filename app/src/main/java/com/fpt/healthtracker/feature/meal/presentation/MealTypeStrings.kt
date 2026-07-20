package com.fpt.healthtracker.feature.meal.presentation

import androidx.annotation.StringRes
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.meal.domain.model.MealType

@StringRes
fun MealType.labelRes(): Int = when (this) {
    MealType.BREAKFAST -> R.string.meal_breakfast
    MealType.LUNCH -> R.string.meal_lunch
    MealType.DINNER -> R.string.meal_dinner
    MealType.SNACK -> R.string.meal_snack
}
