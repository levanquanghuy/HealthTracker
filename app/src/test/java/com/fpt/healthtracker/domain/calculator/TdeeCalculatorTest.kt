package com.fpt.healthtracker.domain.calculator

import com.fpt.healthtracker.feature.profile.domain.calculator.TdeeCalculator
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class TdeeCalculatorTest {

    private val calculator = TdeeCalculator()

    @Test
    fun calculate_usesMifflinStJeorAndActivityMultiplier() {
        val profile = UserProfile(
            fullName = "Nguyen Van A",
            birthDate = LocalDate.of(1996, 7, 22),
            gender = Gender.MALE,
            heightCm = 175.0,
            weightKg = 70.0,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            weightGoal = WeightGoal.MAINTAIN_WEIGHT
        )

        val result = calculator.calculate(
            profile = profile,
            onDate = LocalDate.of(2026, 7, 22)
        )

        assertEquals(2555.5625, result, 0.0001)
    }
}
