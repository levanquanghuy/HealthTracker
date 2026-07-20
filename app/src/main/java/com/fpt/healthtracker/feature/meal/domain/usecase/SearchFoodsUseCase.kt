package com.fpt.healthtracker.feature.meal.domain.usecase

import com.fpt.healthtracker.feature.meal.domain.model.Food
import com.fpt.healthtracker.feature.meal.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchFoodsUseCase @Inject constructor(
    private val repository: FoodRepository
) {
    operator fun invoke(query: String): Flow<List<Food>> {
        return repository.searchFoods(query.trim())
    }
}