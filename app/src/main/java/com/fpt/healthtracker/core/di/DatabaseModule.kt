package com.fpt.healthtracker.core.di

import android.content.Context
import androidx.room.Room
import com.fpt.healthtracker.core.database.HealthTrackerDatabase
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
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): HealthTrackerDatabase = Room.databaseBuilder(
        context,
        HealthTrackerDatabase::class.java,
        "health_tracker.db"
    ).build()

    @Provides
    fun provideUserProfileDao(
        database: HealthTrackerDatabase
    ): UserProfileDao = database.userProfileDao()
}
