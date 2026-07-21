package com.fpt.healthtracker.feature.activity.domain.model

import java.time.LocalDate

data class ActivityEntry (
    val id: Int = 0,
    val activityType: ActivityType,
    val date: LocalDate,
    val durationMinutes: Int,
    val weightKg: Double,
    val caloriesBurned: Double
)