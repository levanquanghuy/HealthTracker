package com.fpt.healthtracker.feature.activity.domain.calculator

import javax.inject.Inject

class ActivityCalorieCalculator @Inject constructor() {

    fun calculate(
        met: Double,
        weightKg: Double,
        durationMinutes: Int
    ): Double {
        require(met > 0)
        require(weightKg > 0)
        require(durationMinutes > 0)

        val durationHours = durationMinutes / 60.0

        return met * weightKg * durationHours
    }
}