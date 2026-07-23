package com.fpt.healthtracker

import android.app.Application
import com.fpt.healthtracker.core.database.seed.DatabaseSeeder
import com.fpt.healthtracker.feature.reminder.ReminderScheduler
import com.fpt.healthtracker.feature.settings.data.local.datastore.UserPreferencesDataStore
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class HealthTrackerApplication : Application() {

    @Inject
    lateinit var databaseSeeder: DatabaseSeeder

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var userPreferencesDataStore: UserPreferencesDataStore

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        applicationScope.launch{
            databaseSeeder.seed()
        }

        applicationScope.launch {
            if (userPreferencesDataStore.readPreferences().remindersEnabled) {
                reminderScheduler.scheduleAll()
            }
        }
    }
}
