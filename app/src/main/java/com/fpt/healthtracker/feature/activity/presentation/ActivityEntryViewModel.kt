package com.fpt.healthtracker.feature.activity.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.activity.domain.usecase.DeleteActivityEntryUseCase
import com.fpt.healthtracker.feature.activity.domain.usecase.GetActivitiesByDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ActivityEntryViewModel @Inject constructor(
    private val getActivitiesByDate: GetActivitiesByDateUseCase,
    private val deleteActivityEntry: DeleteActivityEntryUseCase
) : ViewModel() {

    private val selectedDate =
        MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<ActivityEntryUiState> =
        selectedDate
            .flatMapLatest { date ->
                getActivitiesByDate(date)
                    .map { entries ->
                        ActivityEntryUiState(
                            selectedDate = date,
                            entries = entries,
                            isLoading = false
                        )
                    }
                    .catch {
                        emit(
                            ActivityEntryUiState(
                                selectedDate = date,
                                isLoading = false,
                                errorMessageRes =
                                    R.string.error_load_activity_diary
                            )
                        )
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityEntryUiState()
            )

    fun onEvent(event: ActivityEntryUiEvent) {
        when (event) {
            ActivityEntryUiEvent.PreviousDateClicked -> {
                selectedDate.update {
                    it.minusDays(1)
                }
            }

            ActivityEntryUiEvent.NextDateClicked -> {
                selectedDate.update {
                    it.plusDays(1)
                }
            }

            is ActivityEntryUiEvent.DateSelected -> {
                selectedDate.value = event.date
            }

            is ActivityEntryUiEvent.DeleteEntryClicked -> {
                deleteEntry(event.entryId)
            }
        }
    }

    private fun deleteEntry(entryId: Int) {
        viewModelScope.launch {
            deleteActivityEntry(entryId)
        }
    }
}
