package com.fpt.healthtracker.feature.meal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val normalizedName: String,
    val servingSize: Double,
    val servingUnit: String,
    val caloriesPerServing: Double,
    val isBuiltIn: Boolean
)