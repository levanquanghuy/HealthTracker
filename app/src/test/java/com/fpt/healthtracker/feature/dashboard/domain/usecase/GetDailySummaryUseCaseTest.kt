package com.fpt.healthtracker.feature.dashboard.domain.usecase

import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
import com.fpt.healthtracker.feature.activity.domain.repository.ActivityRepository
import com.fpt.healthtracker.feature.activity.domain.usecase.GetActivitiesByDateUseCase
import com.fpt.healthtracker.feature.meal.domain.model.MealEntry
import com.fpt.healthtracker.feature.meal.domain.repository.MealRepository
import com.fpt.healthtracker.feature.meal.domain.usecase.GetMealsByDateUseCase
import com.fpt.healthtracker.feature.profile.domain.calculator.TdeeCalculator
import com.fpt.healthtracker.feature.profile.domain.model.ActivityLevel
import com.fpt.healthtracker.feature.profile.domain.model.Gender
import com.fpt.healthtracker.feature.profile.domain.model.UserProfile
import com.fpt.healthtracker.feature.profile.domain.model.WeightGoal
import com.fpt.healthtracker.feature.profile.domain.repository.UserProfileRepository
import com.fpt.healthtracker.feature.profile.domain.usecase.CalculateTdeeUseCase
import com.fpt.healthtracker.feature.profile.domain.usecase.GetUserProfileUseCase
import com.fpt.healthtracker.feature.dashboard.domain.model.DailySummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GetDailySummaryUseCaseTest {

    @Test
    fun invoke_recalculatesTdeeWhenProfileChanges() = runBlocking {
        val date = LocalDate.of(2026, 7, 23)
        val profileRepository = ReactiveProfileRepository(profile())
        val useCase = GetDailySummaryUseCase(
            getMealsByDate = GetMealsByDateUseCase(EmptyMealRepository()),
            getActivitiesByDate = GetActivitiesByDateUseCase(
                EmptyActivityRepository()
            ),
            getUserProfile = GetUserProfileUseCase(profileRepository),
            calculateTdee = CalculateTdeeUseCase(TdeeCalculator())
        )

        val summaries = mutableListOf<DailySummary>()
        val collectionJob = launch {
            useCase(date).take(2).toList(summaries)
        }
        withTimeout(1_000) {
            while (summaries.isEmpty()) yield()
        }

        profileRepository.saveProfile(
            profile().copy(
                weightKg = 80.0,
                activityLevel = ActivityLevel.VERY_ACTIVE
            )
        )

        withTimeout(1_000) {
            collectionJob.join()
        }
        assertTrue(
            summaries.last().targetCalories >
                summaries.first().targetCalories
        )
    }

    private fun profile() = UserProfile(
        fullName = "Nguyen Van An",
        birthDate = LocalDate.of(1995, 5, 20),
        gender = Gender.MALE,
        heightCm = 172.0,
        weightKg = 68.0,
        activityLevel = ActivityLevel.MODERATELY_ACTIVE,
        weightGoal = WeightGoal.MAINTAIN_WEIGHT
    )
}

private class ReactiveProfileRepository(
    initialProfile: UserProfile
) : UserProfileRepository {
    private val profile = MutableStateFlow(initialProfile)

    override fun observeProfile(): Flow<UserProfile> = profile

    override fun observeProfileExists(): Flow<Boolean> = flowOf(true)

    override suspend fun saveProfile(profile: UserProfile) {
        this.profile.value = profile
    }
}

private class EmptyMealRepository : MealRepository {
    override fun observeEntriesByDate(
        date: LocalDate
    ): Flow<List<MealEntry>> = flowOf(emptyList())

    override suspend fun addEntry(entry: MealEntry) = Unit

    override suspend fun deleteEntry(entryId: Int) = Unit
}

private class EmptyActivityRepository : ActivityRepository {
    override fun observeActivityTypes(): Flow<List<ActivityType>> =
        flowOf(emptyList())

    override fun observeEntriesByDate(
        date: LocalDate
    ): Flow<List<ActivityEntry>> = flowOf(emptyList())

    override suspend fun addEntry(entry: ActivityEntry) = Unit

    override suspend fun deleteEntry(entryId: Int) = Unit
}
