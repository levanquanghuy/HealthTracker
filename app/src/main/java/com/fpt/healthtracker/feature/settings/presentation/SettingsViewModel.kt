package com.fpt.healthtracker.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.reminder.ReminderScheduler
import com.fpt.healthtracker.feature.settings.domain.usecase.GetAppPreferencesUseCase
import com.fpt.healthtracker.feature.settings.domain.usecase.UpdateAppPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getAppPreferences: GetAppPreferencesUseCase,
    private val updateAppPreferences: UpdateAppPreferencesUseCase,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<SettingsAppliedEffect>()
    val effects = _effects.receiveAsFlow()

    private var preferencesWereLoaded = false

    init {
        observePreferences()
    }

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.LanguageChanged -> {
                edit { copy(language = event.value) }
            }
            is SettingsUiEvent.ThemeModeChanged -> {
                edit { copy(themeMode = event.value) }
            }
            is SettingsUiEvent.ColorPaletteChanged -> {
                edit { copy(colorPalette = event.value) }
            }
            is SettingsUiEvent.RemindersChanged -> {
                edit { copy(remindersEnabled = event.enabled) }
            }
            SettingsUiEvent.SaveClicked -> save()
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            getAppPreferences().collect { preferences ->
                if (!preferencesWereLoaded) {
                    preferencesWereLoaded = true
                    _uiState.update {
                        it.copy(
                            savedPreferences = preferences,
                            language = preferences.language,
                            themeMode = preferences.themeMode,
                            colorPalette = preferences.colorPalette,
                            remindersEnabled =
                                preferences.remindersEnabled,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    private fun edit(
        block: SettingsUiState.() -> SettingsUiState
    ) {
        _uiState.update {
            it.block().copy(
                wasSaved = false,
                errorMessageRes = null
            )
        }
    }

    private fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val newPreferences = state.toPreferences()
        val languageChanged =
            newPreferences.language != state.savedPreferences.language

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    wasSaved = false,
                    errorMessageRes = null
                )
            }

            try {
                updateAppPreferences(newPreferences)

                if (newPreferences.remindersEnabled) {
                    reminderScheduler.scheduleAll()
                } else {
                    reminderScheduler.cancelAll()
                }

                _uiState.update {
                    it.copy(
                        savedPreferences = newPreferences,
                        isSaving = false,
                        wasSaved = true
                    )
                }

                _effects.send(
                    SettingsAppliedEffect(
                        languageChanged = languageChanged,
                        requestNotificationPermission =
                            newPreferences.remindersEnabled
                    )
                )
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessageRes =
                            R.string.settings_save_error
                    )
                }
            }
        }
    }
}
