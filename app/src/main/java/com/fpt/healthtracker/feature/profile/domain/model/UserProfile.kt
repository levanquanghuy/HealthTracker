package com.fpt.healthtracker.feature.profile.domain.model

import java.time.LocalDate

enum class Gender {
    MALE, FEMALE
}

data class UserProfile(
    val id: Int = 1,
    val fullName: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val heightCm: Double,
    val weightKg: Double,
    val activityLevel: ActivityLevel,
    val weightGoal: WeightGoal
)
