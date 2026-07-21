package com.fpt.healthtracker.feature.activity.domain.repository

import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ActivityRepository {

    fun observeActivityTypes(): Flow<List<ActivityType>>

    fun observeEntriesByDate(
        date: LocalDate
    ): Flow<List<ActivityEntry>>

    suspend fun addEntry(entry: ActivityEntry)

    suspend fun deleteEntry(entryId: Int)
}