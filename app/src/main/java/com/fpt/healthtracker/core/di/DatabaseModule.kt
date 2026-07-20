package com.fpt.healthtracker.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.fpt.healthtracker.core.database.HealthTrackerDatabase
import com.fpt.healthtracker.feature.meal.data.local.dao.FoodDao
import com.fpt.healthtracker.feature.meal.data.local.dao.MealDao
import com.fpt.healthtracker.feature.profile.data.local.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private val migration1To2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `foods` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `name` TEXT NOT NULL,
                    `normalizedName` TEXT NOT NULL,
                    `servingSize` REAL NOT NULL,
                    `servingUnit` TEXT NOT NULL,
                    `caloriesPerServing` REAL NOT NULL,
                    `isBuiltIn` INTEGER NOT NULL
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `meal_entries` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `foodId` INTEGER NOT NULL,
                    `dateEpochDay` INTEGER NOT NULL,
                    `mealType` TEXT NOT NULL,
                    `quantity` REAL NOT NULL,
                    `totalCalories` REAL NOT NULL,
                    `createdAtEpochMillis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): HealthTrackerDatabase = Room.databaseBuilder(
        context,
        HealthTrackerDatabase::class.java,
        "health_tracker.db"
    )
        .addMigrations(migration1To2)
        .build()

    @Provides
    fun provideUserProfileDao(
        database: HealthTrackerDatabase
    ): UserProfileDao = database.userProfileDao()

    @Provides
    fun provideFoodDao(
        database: HealthTrackerDatabase
    ): FoodDao = database.foodDao()

    @Provides
    fun provideMealDao(
        database: HealthTrackerDatabase
    ): MealDao = database.mealDao()
}
