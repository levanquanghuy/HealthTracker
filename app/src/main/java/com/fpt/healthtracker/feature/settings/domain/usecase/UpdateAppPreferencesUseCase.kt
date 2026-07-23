package com.fpt.healthtracker.feature.settings.domain.usecase

import com.fpt.healthtracker.feature.settings.domain.model.AppPreferences
import com.fpt.healthtracker.feature.settings.domain.repository.PreferencesRepository
import javax.inject.Inject

class UpdateAppPreferencesUseCase @Inject constructor(
    private val repository: PreferencesRepository
) {
    suspend operator fun invoke(preferences: AppPreferences) {
        repository.updatePreferences(preferences)
    }
}
