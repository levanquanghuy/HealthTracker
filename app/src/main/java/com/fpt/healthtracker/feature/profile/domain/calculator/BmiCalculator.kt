package com.fpt.healthtracker.feature.profile.domain.calculator

import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import javax.inject.Inject

class BmiCalculator @Inject constructor() {

    fun calculate(weightKg: Double, heightCm: Double): Double {
        require(weightKg > 0) { "Weight must be greater than zero" }
        require(heightCm > 0) { "Height must be greater than zero" }

        val heightInMeters = heightCm / 100.0
        return weightKg / (heightInMeters * heightInMeters)
    }

    fun calculate(profile: UserProfile): Double =
        calculate(
            weightKg = profile.weightKg,
            heightCm = profile.heightCm
        )
}
