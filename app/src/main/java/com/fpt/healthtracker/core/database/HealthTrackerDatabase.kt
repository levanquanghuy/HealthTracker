package com.fpt.healthtracker.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fpt.healthtracker.feature.meal.data.local.dao.FoodDao
import com.fpt.healthtracker.feature.meal.data.local.dao.MealDao
import com.fpt.healthtracker.feature.meal.data.local.entity.FoodEntity
import com.fpt.healthtracker.feature.meal.data.local.entity.MealEntryEntity
import com.fpt.healthtracker.feature.profile.data.local.dao.UserProfileDao
import com.fpt.healthtracker.feature.profile.data.local.entity.UserProfileEntity

@Database(
    entities = [UserProfileEntity::class, FoodEntity::class, MealEntryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class HealthTrackerDatabase: RoomDatabase(){
    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodDao(): FoodDao
    abstract fun mealDao(): MealDao
}
