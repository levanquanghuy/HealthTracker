package com.fpt.healthtracker.feature.profile.domain.usecase

import com.fpt.healthtracker.feature.profile.domain.calculator.TdeeCalculator
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import java.time.LocalDate
import javax.inject.Inject

class CalculateTdeeUseCase @Inject constructor(
    private val calculator: TdeeCalculator
) {
    operator fun invoke(
        profile: UserProfile,
        onDate: LocalDate = LocalDate.now()
    ): Double = calculator.calculate(profile, onDate)
}
