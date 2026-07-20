package com.fpt.healthtracker.feature.meal.domain.model

data class Food (
    val id: Int = 0,
    val name: String,
    val servingSize: Double,
    val servingUnit: String,
    val caloriesPerServing: Double,
    val isBuiltIn: Boolean
)