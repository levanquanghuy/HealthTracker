package com.fpt.healthtracker.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fpt.healthtracker.feature.dashboard.presentation.DashboardScreenRoute
import com.fpt.healthtracker.feature.meal.presentation.AddFoodScreenRoute
import com.fpt.healthtracker.feature.meal.presentation.MealDiaryScreenRoute
import com.fpt.healthtracker.R

@Composable
fun MainScreen() {
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        Destination.Dashboard to R.string.nav_home,
        Destination.Meal to R.string.nav_meals
    )

    Scaffold(
        bottomBar = {
            if (currentRoute != Destination.AddFood.route) {
                NavigationBar {
                    bottomNavItems.forEach { (destination, labelRes) ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                bottomNavController.navigate(destination.route) {
                                    popUpTo(bottomNavController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = when (destination) {
                                        Destination.Dashboard -> Icons.Default.Home
                                        Destination.Meal -> Icons.Default.Restaurant
                                        else -> Icons.Default.Home
                                    },
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(labelRes)
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Destination.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Destination.Dashboard.route) {
                DashboardScreenRoute()
            }

            composable(Destination.Meal.route) {
                MealDiaryScreenRoute(
                    onAddFood = { mealType, date ->
                        bottomNavController.navigate(
                            Destination.AddFood.createRoute(
                                mealType = mealType,
                                date = date
                            )
                        )
                    }
                )
            }

            composable(
                route = Destination.AddFood.route,
                arguments = listOf(
                    navArgument(Destination.AddFood.MEAL_TYPE_ARGUMENT) {
                        type = NavType.StringType
                    },
                    navArgument(Destination.AddFood.DATE_ARGUMENT) {
                        type = NavType.LongType
                    }
                )
            ) {
                AddFoodScreenRoute(
                    onBack = {
                        bottomNavController.popBackStack()
                    },
                    onFoodAdded = {
                        bottomNavController.popBackStack()
                    }
                )
            }
        }
    }
}
