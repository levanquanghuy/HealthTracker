package com.fpt.healthtracker.feature.meal.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpt.healthtracker.feature.meal.domain.usecase.DeleteMealEntryUseCase
import com.fpt.healthtracker.feature.meal.domain.usecase.GetMealsByDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MealDiaryViewModel @Inject constructor(
    private val getMealsByDate: GetMealsByDateUseCase,
    private val deleteMealEntry: DeleteMealEntryUseCase
) : ViewModel() {

    private val selectedDate =
        MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<MealDiaryUiState> =
        selectedDate
            .flatMapLatest { date ->
                getMealsByDate(date).map { entries ->
                    MealDiaryUiState(
                        selectedDate = date,
                        entries = entries,
                        isLoading = false
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MealDiaryUiState()
            )

    fun onEvent(event: MealDiaryUiEvent) {
        when (event) {
            MealDiaryUiEvent.PreviousDateClicked -> {
                selectedDate.update {
                    it.minusDays(1)
                }
            }

            MealDiaryUiEvent.NextDateClicked -> {
                selectedDate.update {
                    it.plusDays(1)
                }
            }

            is MealDiaryUiEvent.DateSelected -> {
                selectedDate.value = event.date
            }

            is MealDiaryUiEvent.DeleteEntryClicked -> {
                deleteEntry(event.entryId)
            }
        }
    }

    private fun deleteEntry(entryId: Int) {
        viewModelScope.launch {
            deleteMealEntry(entryId)
        }
    }
}
