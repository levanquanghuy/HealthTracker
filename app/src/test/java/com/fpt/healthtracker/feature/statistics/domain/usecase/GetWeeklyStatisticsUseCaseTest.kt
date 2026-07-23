package com.fpt.healthtracker.feature.statistics.domain.usecase

import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
import com.fpt.healthtracker.feature.activity.domain.repository.ActivityRepository
import com.fpt.healthtracker.feature.activity.domain.usecase.GetActivitiesByDateUseCase
import com.fpt.healthtracker.feature.meal.domain.model.Food
import com.fpt.healthtracker.feature.meal.domain.model.MealEntry
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import com.fpt.healthtracker.feature.meal.domain.repository.MealRepository
import com.fpt.healthtracker.feature.meal.domain.usecase.GetMealsByDateUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class GetWeeklyStatisticsUseCaseTest {

    @Test
    fun returnsSevenDaysAndCalculatesDailyAverages() = runBlocking {
        val today = LocalDate.of(2026, 7, 22)
        val meals = mapOf(
            today.minusDays(6) to listOf(meal(today.minusDays(6), 700.0)),
            today to listOf(meal(today, 1_400.0))
        )
        val activities = mapOf(
            today.minusDays(6) to listOf(activity(today.minusDays(6), 350.0)),
            today to listOf(activity(today, 700.0))
        )
        val useCase = GetWeeklyStatisticsUseCase(
            getMealsByDate = GetMealsByDateUseCase(FakeMealRepository(meals)),
            getActivitiesByDate = GetActivitiesByDateUseCase(
                FakeActivityRepository(activities)
            )
        )

        val result = useCase(today).first()

        assertEquals(7, result.dailyStatistics.size)
        assertEquals(today.minusDays(6), result.dailyStatistics.first().date)
        assertEquals(today, result.dailyStatistics.last().date)
        assertEquals(300.0, result.averageConsumedCalories, 0.0)
        assertEquals(150.0, result.averageBurnedCalories, 0.0)
    }

    private fun meal(date: LocalDate, calories: Double): MealEntry {
        return MealEntry(
            food = Food(
                name = "Món ăn",
                servingSize = 1.0,
                servingUnit = "phần",
                caloriesPerServing = calories,
                isBuiltIn = false
            ),
            date = date,
            mealType = MealType.BREAKFAST,
            quantity = 1.0,
            totalCalories = calories
        )
    }

    private fun activity(date: LocalDate, calories: Double): ActivityEntry {
        return ActivityEntry(
            activityType = ActivityType(name = "Chạy bộ", met = 8.0),
            date = date,
            durationMinutes = 30,
            weightKg = 60.0,
            caloriesBurned = calories
        )
    }
}

private class FakeMealRepository(
    private val meals: Map<LocalDate, List<MealEntry>>
) : MealRepository {
    override fun observeEntriesByDate(date: LocalDate): Flow<List<MealEntry>> {
        return flowOf(meals[date].orEmpty())
    }

    override suspend fun addEntry(entry: MealEntry) = Unit

    override suspend fun deleteEntry(entryId: Int) = Unit
}

private class FakeActivityRepository(
    private val activities: Map<LocalDate, List<ActivityEntry>>
) : ActivityRepository {
    override fun observeActivityTypes(): Flow<List<ActivityType>> {
        return flowOf(emptyList())
    }

    override fun observeEntriesByDate(date: LocalDate): Flow<List<ActivityEntry>> {
        return flowOf(activities[date].orEmpty())
    }

    override suspend fun addEntry(entry: ActivityEntry) = Unit

    override suspend fun deleteEntry(entryId: Int) = Unit
}
