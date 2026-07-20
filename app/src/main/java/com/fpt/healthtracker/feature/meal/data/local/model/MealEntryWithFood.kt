package com.fpt.healthtracker.feature.meal.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.fpt.healthtracker.feature.meal.data.local.entity.FoodEntity
import com.fpt.healthtracker.feature.meal.data.local.entity.MealEntryEntity

data class MealEntryWithFood(
    @Embedded
    val entry: MealEntryEntity,

    @Relation(
        parentColumn = "foodId",
        entityColumn = "id"
    )
    val food: FoodEntity
)