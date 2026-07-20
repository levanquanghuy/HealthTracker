package com.fpt.healthtracker.core.navigation

import com.fpt.healthtracker.feature.meal.domain.model.MealType
import java.time.LocalDate

sealed class Destination(val route: String) {
    data object Onboarding : Destination("onboarding")
    data object Main : Destination("main")
    data object Dashboard : Destination("dashboard")
    data object Meal : Destination("meal")

    data object AddFood : Destination(
        "add_food/{mealType}/{dateEpochDay}"
    ) {
        const val MEAL_TYPE_ARGUMENT = "mealType"
        const val DATE_ARGUMENT = "dateEpochDay"

        fun createRoute(
            mealType: MealType,
            date: LocalDate
        ): String = "add_food/${mealType.name}/${date.toEpochDay()}"
    }
}
