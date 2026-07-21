package com.fpt.healthtracker.feature.activity.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.fpt.healthtracker.feature.activity.data.local.entity.ActivityEntryEntity
import com.fpt.healthtracker.feature.activity.data.local.entity.ActivityTypeEntity
import com.fpt.healthtracker.feature.activity.data.local.model.ActivityEntryWithType
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {

    @Query(
        """
        SELECT * FROM activity_types
        ORDER BY name ASC
        """
    )
    fun observeActivityTypes(): Flow<List<ActivityTypeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertActivityTypes(
        activityTypes: List<ActivityTypeEntity>
    )

    @Query("SELECT COUNT(*) FROM activity_types")
    suspend fun countActivityTypes(): Int

    @Transaction
    @Query(
        """
        SELECT * FROM activity_entries
        WHERE dateEpochDay = :dateEpochDay
        ORDER BY createdAtEpochMillis ASC
        """
    )
    fun observeEntriesByDate(
        dateEpochDay: Long
    ): Flow<List<ActivityEntryWithType>>

    @Insert
    suspend fun insertEntry(
        entry: ActivityEntryEntity
    ): Long

    @Query(
        """
        DELETE FROM activity_entries
        WHERE id = :entryId
        """
    )
    suspend fun deleteEntry(entryId: Int): Int
}