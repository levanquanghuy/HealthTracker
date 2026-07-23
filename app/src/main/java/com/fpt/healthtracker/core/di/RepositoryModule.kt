package com.fpt.healthtracker.core.di

import com.fpt.healthtracker.feature.activity.data.repository.ActivityRepositoryImpl
import com.fpt.healthtracker.feature.activity.domain.repository.ActivityRepository
import com.fpt.healthtracker.feature.meal.data.repository.FoodRepositoryImpl
import com.fpt.healthtracker.feature.meal.data.repository.MealRepositoryImpl
import com.fpt.healthtracker.feature.meal.domain.repository.FoodRepository
import com.fpt.healthtracker.feature.meal.domain.repository.MealRepository
import com.fpt.healthtracker.feature.profile.data.repository.UserProfileRepositoryImpl
import com.fpt.healthtracker.feature.profile.domain.repository.UserProfileRepository
import com.fpt.healthtracker.feature.settings.data.repository.PreferencesRepositoryImpl
import com.fpt.healthtracker.feature.settings.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindUserProfileRepository(
        implementation: UserProfileRepositoryImpl
    ): UserProfileRepository

    @Binds
    abstract fun bindFoodRepository(
        implementation: FoodRepositoryImpl
    ): FoodRepository

    @Binds
    abstract fun bindMealRepository(
        implementation: MealRepositoryImpl
    ): MealRepository

    @Binds
    abstract fun bindActivityRepository(
        implementation: ActivityRepositoryImpl
    ): ActivityRepository

    @Binds
    abstract fun bindPreferencesRepository(
        implementation: PreferencesRepositoryImpl
    ): PreferencesRepository
}
