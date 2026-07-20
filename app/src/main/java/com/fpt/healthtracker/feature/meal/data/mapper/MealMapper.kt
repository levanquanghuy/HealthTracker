package com.fpt.healthtracker.feature.meal.data.mapper

import com.fpt.healthtracker.feature.meal.data.local.entity.MealEntryEntity
import com.fpt.healthtracker.feature.meal.data.local.model.MealEntryWithFood
import com.fpt.healthtracker.feature.meal.domain.model.MealEntry
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import java.time.LocalDate

fun MealEntryWithFood.toDomain(): MealEntry {
    return MealEntry(
        id = entry.id,
        food = food.toDomain(),
        date = LocalDate.ofEpochDay(entry.dateEpochDay),
        mealType = MealType.valueOf(entry.mealType),
        quantity = entry.quantity,
        totalCalories = entry.totalCalories,
    )
}

fun MealEntry.toEntity(): MealEntryEntity{
    return MealEntryEntity(
        id = id,
        foodId = food.id,
        dateEpochDay = date.toEpochDay(),
        mealType = mealType.name,
        quantity = quantity,
        totalCalories = totalCalories,
        createdAtEpochMillis = System.currentTimeMillis()
    )
}