package com.fpt.healthtracker.feature.activity.domain.usecase

import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
import com.fpt.healthtracker.feature.activity.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetActivityTypesUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    operator fun invoke(): Flow<List<ActivityType>> {
        return repository.observeActivityTypes()
    }
}