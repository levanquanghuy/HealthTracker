package com.fpt.healthtracker.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.fpt.healthtracker.feature.onboarding.presentation.OnboardingScreenRoute

@Composable
fun HealthTrackerNavHost(
    navController: NavHostController,
    viewModel: HealthTrackerNavViewModel = hiltViewModel()
) {
    val hasProfile by viewModel.hasProfile.collectAsStateWithLifecycle()

    val startDestination = when (hasProfile) {
        true -> Destination.Main.route
        false -> Destination.Onboarding.route
        null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Destination.Onboarding.route) {
            OnboardingScreenRoute(
                onProfileSaved = {
                    navController.navigate(Destination.Main.route) {
                        popUpTo(Destination.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Destination.Main.route) {
            MainScreen()
        }
    }
}
