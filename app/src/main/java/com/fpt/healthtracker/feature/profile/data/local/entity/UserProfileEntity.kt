package com.fpt.healthtracker.feature.profile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val fullName: String,
    val birthDateEpochDay: Long,
    val gender: String,
    val heightCm: Double,
    val weightKg: Double,
    val activityLevel: String,
    val weightGoal: String
)
