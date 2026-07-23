package com.fpt.healthtracker.feature.profile.domain.usecase

import com.fpt.healthtracker.feature.profile.domain.calculator.BmiCalculator
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import javax.inject.Inject

class CalculateBmiUseCase @Inject constructor(
    private val calculator: BmiCalculator
) {
    operator fun invoke(profile: UserProfile): Double =
        calculator.calculate(profile)

    operator fun invoke(weightKg: Double, heightCm: Double): Double =
        calculator.calculate(weightKg, heightCm)
}
