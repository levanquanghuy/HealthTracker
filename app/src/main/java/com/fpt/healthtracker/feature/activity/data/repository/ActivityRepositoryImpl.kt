package com.fpt.healthtracker.feature.activity.data.repository

import com.fpt.healthtracker.feature.activity.data.local.dao.ActivityDao
import com.fpt.healthtracker.feature.activity.data.mapper.toDomain
import com.fpt.healthtracker.feature.activity.data.mapper.toEntity
import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
import com.fpt.healthtracker.feature.activity.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class ActivityRepositoryImpl @Inject constructor(
    private val activityDao: ActivityDao
) : ActivityRepository {

    override fun observeActivityTypes(): Flow<List<ActivityType>> {
        return activityDao
            .observeActivityTypes()
            .map { entities ->
                entities.map { it.toDomain() }
            }
    }

    override fun observeEntriesByDate(
        date: LocalDate
    ): Flow<List<ActivityEntry>> {
        return activityDao
            .observeEntriesByDate(date.toEpochDay())
            .map { items ->
                items.map { it.toDomain() }
            }
    }

    override suspend fun addEntry(entry: ActivityEntry) {
        activityDao.insertEntry(entry.toEntity())
    }

    override suspend fun deleteEntry(entryId: Int) {
        activityDao.deleteEntry(entryId)
    }
}