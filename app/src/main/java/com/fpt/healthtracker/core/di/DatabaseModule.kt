package com.fpt.healthtracker.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.fpt.healthtracker.core.database.HealthTrackerDatabase
import com.fpt.healthtracker.feature.activity.data.local.dao.ActivityDao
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
//    private val migration1To2 = object : Migration(1, 2) {
//        override fun migrate(db: SupportSQLiteDatabase) {
//            db.execSQL(
//                """
//                CREATE TABLE IF NOT EXISTS `foods` (
//                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
//                    `name` TEXT NOT NULL,
//                    `normalizedName` TEXT NOT NULL,
//                    `servingSize` REAL NOT NULL,
//                    `servingUnit` TEXT NOT NULL,
//                    `caloriesPerServing` REAL NOT NULL,
//                    `isBuiltIn` INTEGER NOT NULL
//                )
//                """.trimIndent()
//            )
//
//            db.execSQL(
//                """
//                CREATE TABLE IF NOT EXISTS `meal_entries` (
//                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
//                    `foodId` INTEGER NOT NULL,
//                    `dateEpochDay` INTEGER NOT NULL,
//                    `mealType` TEXT NOT NULL,
//                    `quantity` REAL NOT NULL,
//                    `totalCalories` REAL NOT NULL,
//                    `createdAtEpochMillis` INTEGER NOT NULL
//                )
//                """.trimIndent()
//            )
//        }
//    }
//
//    private val migration2To3 = object : Migration(2, 3) {
//        override fun migrate(db: SupportSQLiteDatabase) {
//            db.execSQL(
//                """
//            CREATE TABLE IF NOT EXISTS `activity_types` (
//                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
//                `name` TEXT NOT NULL,
//                `met` REAL NOT NULL
//            )
//            """.trimIndent()
//            )
//
//            db.execSQL(
//                """
//            CREATE UNIQUE INDEX IF NOT EXISTS
//            `index_activity_types_name`
//            ON `activity_types` (`name`)
//            """.trimIndent()
//            )
//
//            db.execSQL(
//                """
//            CREATE TABLE IF NOT EXISTS `activity_entries` (
//                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
//                `activityTypeId` INTEGER NOT NULL,
//                `dateEpochDay` INTEGER NOT NULL,
//                `durationMinutes` INTEGER NOT NULL,
//                `weightKg` REAL NOT NULL,
//                `caloriesBurned` REAL NOT NULL,
//                `createdAtEpochMillis` INTEGER NOT NULL,
//                FOREIGN KEY(`activityTypeId`)
//                    REFERENCES `activity_types`(`id`)
//                    ON UPDATE NO ACTION
//                    ON DELETE RESTRICT
//            )
//            """.trimIndent()
//            )
//
//            db.execSQL(
//                """
//            CREATE INDEX IF NOT EXISTS
//            `index_activity_entries_activityTypeId`
//            ON `activity_entries` (`activityTypeId`)
//            """.trimIndent()
//            )
//
//            db.execSQL(
//                """
//            CREATE INDEX IF NOT EXISTS
//            `index_activity_entries_dateEpochDay`
//            ON `activity_entries` (`dateEpochDay`)
//            """.trimIndent()
//            )
//        }
//    }
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): HealthTrackerDatabase = Room.databaseBuilder(
        context,
        HealthTrackerDatabase::class.java,
        "health_tracker.db"
    )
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

    @Provides
    fun provideActivityDao(
        database: HealthTrackerDatabase
    ): ActivityDao = database.activityDao()
}
