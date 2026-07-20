package com.fpt.healthtracker.feature.meal.domain.usecase

import com.fpt.healthtracker.feature.meal.domain.model.Food
import com.fpt.healthtracker.feature.meal.domain.repository.FoodRepository
import javax.inject.Inject

class AddCustomFoodUseCase @Inject constructor(
    private val repository: FoodRepository
) {
    suspend operator fun invoke(
        name: String,
        servingSize: Double,
        servingUnit: String,
        caloriesPerServing: Double
    ): Long {
        require(name.isNotBlank())
        require(servingSize > 0)
        require(servingUnit.isNotBlank())
        require(caloriesPerServing >= 0)

        return repository.addCustomFood(
            Food(
                name = name.trim(),
                servingSize = servingSize,
                servingUnit = servingUnit.trim(),
                caloriesPerServing = caloriesPerServing,
                isBuiltIn = false
            )
        )
    }
}