package com.fpt.healthtracker.feature.settings.presentation

import com.fpt.healthtracker.feature.settings.domain.model.AppLanguage
import com.fpt.healthtracker.feature.settings.domain.model.ColorPalette
import com.fpt.healthtracker.feature.settings.domain.model.ThemeMode

sealed interface SettingsUiEvent {
    data class LanguageChanged(
        val value: AppLanguage
    ) : SettingsUiEvent
    data class ThemeModeChanged(
        val value: ThemeMode
    ) : SettingsUiEvent
    data class ColorPaletteChanged(
        val value: ColorPalette
    ) : SettingsUiEvent
    data class RemindersChanged(
        val enabled: Boolean
    ) : SettingsUiEvent
    data object SaveClicked : SettingsUiEvent
}

data class SettingsAppliedEffect(
    val languageChanged: Boolean,
    val requestNotificationPermission: Boolean
)
