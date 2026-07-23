package com.fpt.healthtracker

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.fpt.healthtracker.core.navigation.HealthTrackerNavHost
import com.fpt.healthtracker.feature.settings.data.local.datastore.UserPreferencesDataStore
import com.fpt.healthtracker.feature.settings.presentation.AppPreferencesViewModel
import com.fpt.healthtracker.ui.theme.HealthTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import java.util.Locale

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val language = runBlocking {
            UserPreferencesDataStore
                .readPreferences(newBase)
                .language
        }
        val locale = Locale.forLanguageTag(language.languageTag)
        Locale.setDefault(locale)

        val configuration = Configuration(newBase.resources.configuration)
        configuration.setLocale(locale)
        super.attachBaseContext(
            newBase.createConfigurationContext(configuration)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val preferencesViewModel: AppPreferencesViewModel =
                hiltViewModel()
            val preferences by preferencesViewModel.preferences
                .collectAsStateWithLifecycle()

            HealthTrackerTheme(
                themeMode = preferences.themeMode,
                colorPalette = preferences.colorPalette
            ) {
                val navController = rememberNavController()
                HealthTrackerNavHost(navController = navController)
            }
        }
    }
}
