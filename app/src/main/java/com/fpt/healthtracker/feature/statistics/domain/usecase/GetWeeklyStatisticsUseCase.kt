package com.fpt.healthtracker.feature.statistics.domain.usecase

import com.fpt.healthtracker.feature.activity.domain.usecase.GetActivitiesByDateUseCase
import com.fpt.healthtracker.feature.meal.domain.usecase.GetMealsByDateUseCase
import com.fpt.healthtracker.feature.statistics.domain.model.DailyCalorieStatistic
import com.fpt.healthtracker.feature.statistics.domain.model.WeeklyStatistics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject

class GetWeeklyStatisticsUseCase @Inject constructor(
    private val getMealsByDate: GetMealsByDateUseCase,
    private val getActivitiesByDate: GetActivitiesByDateUseCase
) {
    operator fun invoke(today: LocalDate): Flow<WeeklyStatistics> {
        val dates = (6L downTo 0L).map { daysAgo ->
            today.minusDays(daysAgo)
        }

        val dailyFlows = dates.map { date ->
            combine(
                getMealsByDate(date),
                getActivitiesByDate(date)
            ) { meals, activities ->
                DailyCalorieStatistic(
                    date = date,
                    consumedCalories = meals.sumOf { it.totalCalories },
                    burnedCalories = activities.sumOf { it.caloriesBurned }
                )
            }
        }

        return combine(dailyFlows) { statistics ->
            val dailyStatistics = statistics.toList()

            WeeklyStatistics(
                dailyStatistics = dailyStatistics,
                averageConsumedCalories = dailyStatistics
                    .map { it.consumedCalories }
                    .average(),
                averageBurnedCalories = dailyStatistics
                    .map { it.burnedCalories }
                    .average()
            )
        }
    }
}
