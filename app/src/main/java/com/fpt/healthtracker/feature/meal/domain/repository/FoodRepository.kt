package com.fpt.healthtracker.feature.meal.domain.repository

import com.fpt.healthtracker.feature.meal.domain.model.Food
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun searchFoods(query: String): Flow<List<Food>>
    suspend fun addCustomFood(food: Food): Long
}