package com.fpt.healthtracker.feature.profile.domain.calculator

import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import java.time.LocalDate
import java.time.Period
import javax.inject.Inject

/**
 * Tính TDEE theo công thức Mifflin-St Jeor.
 *
 * TDEE = BMR x hệ số vận động.
 */
class TdeeCalculator @Inject constructor() {

    fun calculate(
        profile: UserProfile,
        onDate: LocalDate = LocalDate.now()
    ): Double {
        val age = Period.between(profile.birthDate, onDate)
            .years
            .coerceAtLeast(0)

        val genderAdjustment = when (profile.gender) {
            Gender.MALE -> 5.0
            Gender.FEMALE -> -161.0
        }

        val bmr =
            10 * profile.weightKg +
                6.25 * profile.heightCm -
                5 * age +
                genderAdjustment

        return (bmr * profile.activityLevel.tdeeMultiplier)
            .coerceAtLeast(0.0)
    }
}
