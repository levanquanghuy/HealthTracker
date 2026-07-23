package com.fpt.healthtracker.feature.activity.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.navigation.Destination
import com.fpt.healthtracker.feature.activity.domain.usecase.AddActivityEntryUseCase
import com.fpt.healthtracker.feature.activity.domain.usecase.GetActivityTypesUseCase
import com.fpt.healthtracker.feature.profile.domain.usecase.GetUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AddActivityViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getActivityTypes: GetActivityTypesUseCase,
    private val getUserProfile: GetUserProfileUseCase,
    private val addActivityEntry: AddActivityEntryUseCase
) : ViewModel() {

    private val selectedDate = savedStateHandle
        .get<Long>(Destination.AddActivity.DATE_ARGUMENT)
        ?.let(LocalDate::ofEpochDay)
        ?: error("Thiếu ngày thêm hoạt động")

    private val _uiState = MutableStateFlow(
        AddActivityUiState(
            selectedDate = selectedDate
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<AddActivityEffect>()
    val effects = _effects.receiveAsFlow()

    init {
        observeInitialData()
    }

    fun onEvent(event: AddActivityUiEvent) {
        when (event) {
            is AddActivityUiEvent.ActivitySelected -> {
                _uiState.update {
                    it.copy(
                        selectedActivityType = event.activityType,
                        errorMessageRes = null
                    )
                }
            }

            is AddActivityUiEvent.DurationChanged -> {
                val filtered = event.value.filter(Char::isDigit)

                _uiState.update {
                    it.copy(
                        durationMinutes = filtered,
                        errorMessageRes = null
                    )
                }
            }

            AddActivityUiEvent.AddClicked -> saveActivity()
        }
    }

    private fun observeInitialData() {
        viewModelScope.launch {
            combine(
                getActivityTypes(),
                getUserProfile()
            ) { activityTypes, profile ->
                activityTypes to profile.weightKg
            }.collect { (activityTypes, weightKg) ->
                _uiState.update {
                    it.copy(
                        activityTypes = activityTypes,
                        weightKg = weightKg,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun saveActivity() {
        val state = _uiState.value
        val activityType = state.selectedActivityType
        val duration = state.durationMinutes.toIntOrNull()

        if (activityType == null) {
            _uiState.update {
                it.copy(
                    errorMessageRes = R.string.error_select_activity
                )
            }
            return
        }

        if (duration == null || duration <= 0) {
            _uiState.update {
                it.copy(
                    errorMessageRes = R.string.error_invalid_duration
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessageRes = null
                )
            }

            runCatching {
                addActivityEntry(
                    activityType = activityType,
                    date = selectedDate,
                    durationMinutes = duration
                )
            }.onSuccess {
                _uiState.update {
                    it.copy(isSaving = false)
                }
                _effects.send(AddActivityEffect.ActivityAdded)
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessageRes =
                            R.string.error_add_activity
                    )
                }
            }
        }
    }
}
