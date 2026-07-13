package com.fpt.healthtracker.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fpt.healthtracker.feature.profile.data.local.dao.UserProfileDao
import com.fpt.healthtracker.feature.profile.data.local.entity.UserProfileEntity

@Database(
    entities = [UserProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HealthTrackerDatabase: RoomDatabase(){
    abstract fun userProfileDao(): UserProfileDao
}
