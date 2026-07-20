package com.fpt.healthtracker.feature.meal.domain.usecase

import com.fpt.healthtracker.feature.meal.domain.model.Food
import com.fpt.healthtracker.feature.meal.domain.model.MealEntry
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import com.fpt.healthtracker.feature.meal.domain.repository.FoodRepository
import com.fpt.healthtracker.feature.meal.domain.repository.MealRepository
import java.time.LocalDate
import javax.inject.Inject

class AddMealEntryUseCase @Inject constructor(
    private val repository: MealRepository
){
    suspend operator fun invoke(
        food: Food,
        date: LocalDate,
        mealType: MealType,
        quantity: Double
    ){
        require(quantity > 0) {
            "Số lượng phải lớn hơn 0"
        }

        require(food.servingSize > 0) {
            "Khẩu phần ăn không hợp lệ"
        }

        val totalCalories = quantity / food.servingSize * food.caloriesPerServing

        val entry = MealEntry(
            food = food,
            date = date,
            mealType = mealType,
            quantity = quantity,
            totalCalories = totalCalories
        )

        repository.addEntry(entry)
    }
}