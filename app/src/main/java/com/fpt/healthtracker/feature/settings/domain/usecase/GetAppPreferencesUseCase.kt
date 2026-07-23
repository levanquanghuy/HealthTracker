package com.fpt.healthtracker.feature.settings.domain.usecase

import com.fpt.healthtracker.feature.settings.domain.model.AppPreferences
import com.fpt.healthtracker.feature.settings.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAppPreferencesUseCase @Inject constructor(
    private val repository: PreferencesRepository
) {
    operator fun invoke(): Flow<AppPreferences> =
        repository.observePreferences()
}
