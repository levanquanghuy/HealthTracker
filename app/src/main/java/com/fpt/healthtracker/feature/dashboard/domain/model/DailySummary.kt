package com.fpt.healthtracker.feature.dashboard.domain.model

import java.time.LocalDate

data class DailySummary(
    val date: LocalDate,
    val targetCalories: Double,
    val consumedCalories: Double,
    val burnedCalories: Double
) {
    // Calo ròng giúp thể hiện đúng phần năng lượng sau khi tập luyện.
    val netCalories: Double
        get() = consumedCalories - burnedCalories

    val remainingCalories: Double
        get() = targetCalories - netCalories

    val progress: Float
        get() = if (targetCalories <= 0) {
            0f
        } else {
            (netCalories / targetCalories)
                .toFloat()
                .coerceAtLeast(0f)
        }

    val isOverTarget: Boolean
        get() = remainingCalories < 0
}
