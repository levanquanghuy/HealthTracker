package com.fpt.healthtracker.feature.settings.presentation

import androidx.annotation.StringRes
import com.fpt.healthtracker.feature.settings.domain.model.AppLanguage
import com.fpt.healthtracker.feature.settings.domain.model.AppPreferences
import com.fpt.healthtracker.feature.settings.domain.model.ColorPalette
import com.fpt.healthtracker.feature.settings.domain.model.ThemeMode

data class SettingsUiState(
    val savedPreferences: AppPreferences = AppPreferences(),
    val language: AppLanguage = AppLanguage.VIETNAMESE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: ColorPalette = ColorPalette.GREEN,
    val remindersEnabled: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val wasSaved: Boolean = false,
    @param:StringRes val errorMessageRes: Int? = null
) {
    fun toPreferences(): AppPreferences {
        return AppPreferences(
            language = language,
            themeMode = themeMode,
            colorPalette = colorPalette,
            remindersEnabled = remindersEnabled
        )
    }
}
