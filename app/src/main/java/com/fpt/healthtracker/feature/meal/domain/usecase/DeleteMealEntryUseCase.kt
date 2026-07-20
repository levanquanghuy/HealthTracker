package com.fpt.healthtracker.feature.meal.domain.usecase

import com.fpt.healthtracker.feature.meal.domain.repository.MealRepository
import javax.inject.Inject

class DeleteMealEntryUseCase @Inject constructor(
    private val repository: MealRepository
) {
    suspend operator fun invoke(entryId: Int) {
        repository.deleteEntry(entryId)
    }
}