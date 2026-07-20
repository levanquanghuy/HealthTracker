package com.fpt.healthtracker.feature.meal.data.repository

import com.fpt.healthtracker.core.util.normalizeFoodName
import com.fpt.healthtracker.feature.meal.data.local.dao.FoodDao
import com.fpt.healthtracker.feature.meal.data.mapper.toDomain
import com.fpt.healthtracker.feature.meal.data.mapper.toEntity
import com.fpt.healthtracker.feature.meal.domain.model.Food
import com.fpt.healthtracker.feature.meal.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FoodRepositoryImpl @Inject constructor(
    private val foodDao: FoodDao
) : FoodRepository {
    override fun searchFoods(query: String): Flow<List<Food>> {
        val normalizedQuery = normalizeFoodName(query)

        return foodDao.searchFoods(normalizedQuery).map { entities -> entities.map {it.toDomain()} }
    }

    override suspend fun addCustomFood(food: Food): Long {
        return foodDao.insertFood(food.toEntity())
    }
}