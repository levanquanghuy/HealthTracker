package com.fpt.healthtracker.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.fpt.healthtracker.feature.onboarding.presentation.OnboardingScreenRoute

@Composable
fun HealthTrackerNavHost(navController: NavHostController){
    NavHost(
        navController = navController,
        startDestination = Destination.Onboarding.route
    ) {
        composable(Destination.Onboarding.route){
            OnboardingScreenRoute(
                onProfileSaved = {
                    navController.navigate(Destination.Main.route) {
                        popUpTo(Destination.Onboarding.route) {inclusive = true}
                    }
                }
            )
        }
        composable(Destination.Main.route) {
            MainScreen()
        }
    }
}
