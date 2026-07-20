package com.fpt.healthtracker.feature.meal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_entries")
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val foodId: Int,
    val dateEpochDay: Long,
    val mealType: String,
    val quantity: Double,
    val totalCalories: Double,
    val createdAtEpochMillis: Long
)