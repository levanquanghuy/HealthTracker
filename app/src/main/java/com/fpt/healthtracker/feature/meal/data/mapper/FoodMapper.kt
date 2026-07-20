package com.fpt.healthtracker.feature.meal.data.mapper

import com.fpt.healthtracker.core.util.normalizeFoodName
import com.fpt.healthtracker.feature.meal.data.local.entity.FoodEntity
import com.fpt.healthtracker.feature.meal.domain.model.Food

fun Food.toEntity() = FoodEntity(
    id = id,
    name = name,
    normalizedName = normalizeFoodName(name),
    servingSize = servingSize,
    servingUnit = servingUnit,
    caloriesPerServing = caloriesPerServing,
    isBuiltIn = isBuiltIn
)

fun FoodEntity.toDomain() = Food(
    id = id,
    name = name,
    servingSize = servingSize,
    servingUnit = servingUnit,
    caloriesPerServing = caloriesPerServing,
    isBuiltIn = isBuiltIn
)
