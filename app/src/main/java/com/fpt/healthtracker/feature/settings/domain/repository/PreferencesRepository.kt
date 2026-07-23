package com.fpt.healthtracker.feature.settings.domain.repository

import com.fpt.healthtracker.feature.settings.domain.model.AppPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    fun observePreferences(): Flow<AppPreferences>
    suspend fun updatePreferences(preferences: AppPreferences)
}
