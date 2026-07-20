package com.fpt.healthtracker.feature.meal.domain.usecase

import com.fpt.healthtracker.feature.meal.domain.model.MealEntry
import com.fpt.healthtracker.feature.meal.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetMealsByDateUseCase @Inject constructor(
    private val repository: MealRepository
) {
    operator fun invoke(date: LocalDate): Flow<List<MealEntry>> {
        return repository.observeEntriesByDate(date)
    }
}