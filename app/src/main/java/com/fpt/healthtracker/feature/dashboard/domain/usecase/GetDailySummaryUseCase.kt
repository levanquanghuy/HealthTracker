package com.fpt.healthtracker.feature.dashboard.domain.usecase

import com.fpt.healthtracker.feature.activity.domain.usecase.GetActivitiesByDateUseCase
import com.fpt.healthtracker.feature.dashboard.domain.model.DailySummary
import com.fpt.healthtracker.feature.meal.domain.usecase.GetMealsByDateUseCase
import com.fpt.healthtracker.feature.profile.domain.usecase.CalculateTdeeUseCase
import com.fpt.healthtracker.feature.profile.domain.usecase.GetUserProfileUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject

class GetDailySummaryUseCase @Inject constructor(
    private val getMealsByDate: GetMealsByDateUseCase,
    private val getActivitiesByDate: GetActivitiesByDateUseCase,
    private val getUserProfile: GetUserProfileUseCase,
    private val calculateTdee: CalculateTdeeUseCase
) {
    operator fun invoke(date: LocalDate): Flow<DailySummary> {
        return combine(
            getMealsByDate(date),
            getActivitiesByDate(date),
            getUserProfile()
        ) { meals, activities, profile ->
            DailySummary(
                date = date,
                targetCalories = calculateTdee(profile, date),
                consumedCalories = meals.sumOf { it.totalCalories },
                burnedCalories = activities.sumOf { it.caloriesBurned }
            )
        }
    }
}
