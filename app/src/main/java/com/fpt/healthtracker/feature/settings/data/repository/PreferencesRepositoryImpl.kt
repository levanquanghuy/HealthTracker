package com.fpt.healthtracker.feature.settings.data.repository

import com.fpt.healthtracker.feature.settings.data.local.datastore.UserPreferencesDataStore
import com.fpt.healthtracker.feature.settings.domain.model.AppPreferences
import com.fpt.healthtracker.feature.settings.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore
) : PreferencesRepository {
    override fun observePreferences(): Flow<AppPreferences> =
        dataStore.observePreferences()

    override suspend fun updatePreferences(preferences: AppPreferences) {
        dataStore.updatePreferences(preferences)
    }
}
