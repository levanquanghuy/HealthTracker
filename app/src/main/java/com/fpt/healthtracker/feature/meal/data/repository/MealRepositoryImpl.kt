package com.fpt.healthtracker.feature.meal.data.repository

import com.fpt.healthtracker.feature.meal.data.local.dao.MealDao
import com.fpt.healthtracker.feature.meal.data.mapper.toDomain
import com.fpt.healthtracker.feature.meal.data.mapper.toEntity
import com.fpt.healthtracker.feature.meal.domain.model.MealEntry
import com.fpt.healthtracker.feature.meal.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class MealRepositoryImpl @Inject constructor(
    private val mealDao: MealDao
) : MealRepository {
    override fun observeEntriesByDate(date: LocalDate): Flow<List<MealEntry>> {
        return mealDao.observeEntriesByDate(date.toEpochDay())
            .map { items -> items.map { it.toDomain() } }
    }

    override suspend fun addEntry(entry: MealEntry) {
        mealDao.insertEntry(entry.toEntity())
    }

    override suspend fun deleteEntry(entryId: Int) {
        mealDao.deleteEntry(entryId)
    }
}
