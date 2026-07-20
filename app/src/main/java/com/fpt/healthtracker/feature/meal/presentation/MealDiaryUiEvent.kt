package com.fpt.healthtracker.feature.meal.presentation

import java.time.LocalDate

sealed interface MealDiaryUiEvent {
    data object PreviousDateClicked : MealDiaryUiEvent
    data object NextDateClicked : MealDiaryUiEvent
    data class DateSelected(val date: LocalDate) : MealDiaryUiEvent
    data class DeleteEntryClicked(val entryId: Int) : MealDiaryUiEvent
}