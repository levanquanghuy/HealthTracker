package com.fpt.healthtracker.feature.profile.data.mapper

import com.fpt.healthtracker.feature.profile.data.local.entity.UserProfileEntity
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import java.time.LocalDate

fun UserProfile.toEntity() = UserProfileEntity(
    id = id,
    fullName = fullName,
    birthDateEpochDay = birthDate.toEpochDay(),
    gender = gender.name,
    heightCm = heightCm,
    weightKg = weightKg,
    activityLevel = activityLevel.name,
    weightGoal = weightGoal.name
)

fun UserProfileEntity.toDomain() = UserProfile(
    id = id,
    fullName = fullName,
    birthDate = LocalDate.ofEpochDay(birthDateEpochDay),
    gender = Gender.valueOf(gender),
    heightCm = heightCm,
    weightKg = weightKg,
    activityLevel = ActivityLevel.valueOf(activityLevel),
    weightGoal = WeightGoal.valueOf(weightGoal)
)
