package com.fpt.healthtracker.feature.meal.domain.repository

import com.fpt.healthtracker.feature.meal.domain.model.MealEntry

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface MealRepository{
    fun observeEntriesByDate(date: LocalDate): Flow<List<MealEntry>>
    suspend fun addEntry(entry: MealEntry)
    suspend fun deleteEntry(entryId: Int)
}