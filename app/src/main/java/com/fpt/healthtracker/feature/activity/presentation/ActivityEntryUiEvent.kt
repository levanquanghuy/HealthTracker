package com.fpt.healthtracker.feature.activity.presentation

import java.time.LocalDate

sealed interface ActivityEntryUiEvent {
    data object PreviousDateClicked : ActivityEntryUiEvent
    data object NextDateClicked : ActivityEntryUiEvent
    data class DateSelected(
        val date: LocalDate
    ) : ActivityEntryUiEvent

    data class DeleteEntryClicked(
        val entryId: Int
    ) : ActivityEntryUiEvent
}