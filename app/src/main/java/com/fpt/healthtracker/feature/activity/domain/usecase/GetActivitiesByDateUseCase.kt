package com.fpt.healthtracker.feature.activity.domain.usecase

import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import com.fpt.healthtracker.feature.activity.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetActivitiesByDateUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    operator fun invoke(
        date: LocalDate
    ): Flow<List<ActivityEntry>> {
        return repository.observeEntriesByDate(date)
    }
}