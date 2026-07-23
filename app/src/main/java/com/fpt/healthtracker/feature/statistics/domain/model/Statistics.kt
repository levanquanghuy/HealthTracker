package com.fpt.healthtracker.feature.statistics.domain.model

import java.time.LocalDate

data class DailyCalorieStatistic(
    val date: LocalDate,
    val consumedCalories: Double,
    val burnedCalories: Double
)

data class WeeklyStatistics(
    val dailyStatistics: List<DailyCalorieStatistic>,
    val averageConsumedCalories: Double,
    val averageBurnedCalories: Double
)
