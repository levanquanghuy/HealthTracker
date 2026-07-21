package com.fpt.healthtracker.feature.profile.domain.calculator

import javax.inject.Inject

class ActivityCalorieCalculator @Inject constructor() {
    fun calculate(met: Double, weightKg: Double, durationMinutes: Int): Double {
        val durationHours = durationMinutes / 60.0
        return met * weightKg * durationHours
    }
}