package com.fpt.healthtracker.feature.meal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.fpt.healthtracker.feature.meal.data.local.entity.MealEntryEntity
import com.fpt.healthtracker.feature.meal.data.local.model.MealEntryWithFood
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao{
    @Transaction
    @Query("""
        SELECT * FROM meal_entries
        WHERE dateEpochDay = :dateEpochDay
        ORDER BY
            CASE mealType
                WHEN 'BREAKFAST' THEN 1
                WHEN 'LUNCH' THEN 2
                WHEN 'DINNER' THEN 3
                WHEN 'SNACK' THEN 4
                ELSE 5
            END,
            createdAtEpochMillis ASC
    """)
    fun observeEntriesByDate(dateEpochDay: Long): Flow<List<MealEntryWithFood>>

    @Insert
    suspend fun insertEntry(entry: MealEntryEntity): Long

    @Query("DELETE FROM meal_entries WHERE id = :entryId")
    suspend fun deleteEntry(entryId: Int): Int
}
