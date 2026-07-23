package com.fpt.healthtracker.domain.calculator

import com.fpt.healthtracker.feature.profile.domain.calculator.BmiCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BmiCalculatorTest {

    private val calculator = BmiCalculator()

    @Test
    fun calculate_returnsExpectedBmi() {
        val bmi = calculator.calculate(
            weightKg = 70.0,
            heightCm = 175.0
        )

        assertEquals(22.86, bmi, 0.01)
    }

    @Test
    fun calculate_rejectsNonPositiveMeasurements() {
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(weightKg = 0.0, heightCm = 175.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(weightKg = 70.0, heightCm = 0.0)
        }
    }
}
