package com.fpt.healthtracker.feature.activity.domain.usecase

import com.fpt.healthtracker.feature.activity.domain.repository.ActivityRepository
import javax.inject.Inject

class DeleteActivityEntryUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    suspend operator fun invoke(entryId: Int) {
        repository.deleteEntry(entryId)
    }
}