package com.fpt.healthtracker.feature.settings.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fpt.healthtracker.feature.settings.domain.model.AppLanguage
import com.fpt.healthtracker.feature.settings.domain.model.AppPreferences
import com.fpt.healthtracker.feature.settings.domain.model.ColorPalette
import com.fpt.healthtracker.feature.settings.domain.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private const val DATA_STORE_NAME = "health_tracker_preferences"

private val Context.userPreferencesDataStore: DataStore<Preferences> by
    preferencesDataStore(
        name = DATA_STORE_NAME
    )

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val dataStore = context.userPreferencesDataStore

    fun observePreferences(): Flow<AppPreferences> =
        observePreferences(dataStore)

    suspend fun readPreferences(): AppPreferences =
        observePreferences().first()

    suspend fun updatePreferences(appPreferences: AppPreferences) {
        dataStore.edit { preferences ->
            preferences[KEY_LANGUAGE] =
                appPreferences.language.languageTag
            preferences[KEY_THEME_MODE] =
                appPreferences.themeMode.name
            preferences[KEY_COLOR_PALETTE] =
                appPreferences.colorPalette.name
            preferences[KEY_REMINDERS_ENABLED] =
                appPreferences.remindersEnabled
        }
    }

    companion object {
        private val KEY_LANGUAGE =
            stringPreferencesKey("language")
        private val KEY_THEME_MODE =
            stringPreferencesKey("theme_mode")
        private val KEY_COLOR_PALETTE =
            stringPreferencesKey("color_palette")
        private val KEY_REMINDERS_ENABLED =
            booleanPreferencesKey("reminders_enabled")

        suspend fun readPreferences(context: Context): AppPreferences =
            observePreferences(context.userPreferencesDataStore).first()

        private fun observePreferences(
            dataStore: DataStore<Preferences>
        ): Flow<AppPreferences> =
            dataStore.data
                .catch { exception ->
                    if (exception is IOException) {
                        emit(emptyPreferences())
                    } else {
                        throw exception
                    }
                }
                .map(::toAppPreferences)

        private fun toAppPreferences(
            preferences: Preferences
        ): AppPreferences = AppPreferences(
            language = AppLanguage.fromLanguageTag(
                preferences[KEY_LANGUAGE]
            ),
            themeMode = readThemeMode(
                preferences[KEY_THEME_MODE]
            ),
            colorPalette = readColorPalette(
                preferences[KEY_COLOR_PALETTE]
            ),
            remindersEnabled =
                preferences[KEY_REMINDERS_ENABLED] ?: false
        )

        private fun readThemeMode(value: String?): ThemeMode {
            return ThemeMode.entries.firstOrNull {
                it.name == value
            } ?: ThemeMode.SYSTEM
        }

        private fun readColorPalette(value: String?): ColorPalette {
            return ColorPalette.entries.firstOrNull {
                it.name == value
            } ?: ColorPalette.GREEN
        }
    }
}
