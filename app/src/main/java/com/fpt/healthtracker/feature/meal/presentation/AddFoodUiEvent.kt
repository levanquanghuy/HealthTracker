package com.fpt.healthtracker.feature.meal.presentation

import com.fpt.healthtracker.feature.meal.domain.model.Food

sealed interface AddFoodUiEvent {
    data class QueryChanged(val value: String) : AddFoodUiEvent
    data class FoodSelected(val food: Food) : AddFoodUiEvent
    data class QuantityChanged(val value: String) : AddFoodUiEvent
    data object CustomFoodClicked : AddFoodUiEvent
    data object CustomFoodDismissed : AddFoodUiEvent
    data class CustomFoodNameChanged(val value: String) : AddFoodUiEvent
    data class CustomServingSizeChanged(val value: String) : AddFoodUiEvent
    data class CustomServingUnitChanged(val value: String) : AddFoodUiEvent
    data class CustomCaloriesChanged(val value: String) : AddFoodUiEvent
    data object SaveCustomFoodClicked : AddFoodUiEvent
    data object AddClicked : AddFoodUiEvent
}

sealed interface AddFoodEffect {
    data object FoodAdded : AddFoodEffect
}
