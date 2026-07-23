package com.fpt.healthtracker.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.feature.settings.domain.model.AppPreferences
import com.fpt.healthtracker.feature.settings.domain.usecase.GetAppPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppPreferencesViewModel @Inject constructor(
    getAppPreferences: GetAppPreferencesUseCase
) : ViewModel() {
    val preferences = getAppPreferences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppPreferences()
        )
}
