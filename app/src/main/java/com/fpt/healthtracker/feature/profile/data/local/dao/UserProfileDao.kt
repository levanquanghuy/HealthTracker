package com.fpt.healthtracker.feature.profile.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.fpt.healthtracker.feature.profile.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Upsert
    suspend fun save(profile: UserProfileEntity)

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM user_profile WHERE id = 1)")
    fun observeProfileExists(): Flow<Boolean>
}
