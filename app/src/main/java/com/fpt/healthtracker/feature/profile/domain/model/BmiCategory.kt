package com.fpt.healthtracker.feature.profile.domain.model

enum class BmiCategory {
    UNDERWEIGHT,
    NORMAL,
    OVERWEIGHT,
    OBESE;

    companion object {
        private const val NORMAL_MINIMUM = 18.5
        private const val OVERWEIGHT_MINIMUM = 25.0
        private const val OBESE_MINIMUM = 30.0

        fun from(bmi: Double): BmiCategory = when {
            bmi < NORMAL_MINIMUM -> UNDERWEIGHT
            bmi < OVERWEIGHT_MINIMUM -> NORMAL
            bmi < OBESE_MINIMUM -> OVERWEIGHT
            else -> OBESE
        }
    }
}
