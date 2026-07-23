package com.fpt.healthtracker.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.activity.presentation.ActivityEntryScreenRoute
import com.fpt.healthtracker.feature.activity.presentation.AddActivityScreenRoute
import com.fpt.healthtracker.feature.dashboard.presentation.DashboardScreenRoute
import com.fpt.healthtracker.feature.meal.domain.model.MealType
import com.fpt.healthtracker.feature.meal.presentation.AddFoodScreenRoute
import com.fpt.healthtracker.feature.meal.presentation.MealDiaryScreenRoute
import com.fpt.healthtracker.feature.statistics.presentation.StatisticsScreenRoute
import com.fpt.healthtracker.feature.settings.presentation.SettingsScreenRoute
import com.fpt.healthtracker.feature.settings.presentation.profile.PersonalScreenRoute
import java.time.LocalTime

private data class MainNavigationItem(
    val destination: Destination,
    val labelRes: Int,
    val icon: ImageVector
)

private val mainNavigationItems = listOf(
    MainNavigationItem(
        Destination.Dashboard,
        R.string.nav_home,
        Icons.Default.Home
    ),
    MainNavigationItem(
        Destination.Meal,
        R.string.nav_meals,
        Icons.Default.Restaurant
    ),
    MainNavigationItem(
        Destination.Activity,
        R.string.nav_activity,
        Icons.AutoMirrored.Filled.DirectionsRun
    ),
    MainNavigationItem(
        Destination.Statistics,
        R.string.nav_statistics,
        Icons.Default.BarChart
    ),
    MainNavigationItem(
        Destination.Personal,
        R.string.nav_personal,
        Icons.Default.Person
    )
)

private val routesWithoutBottomBar = setOf(
    Destination.AddFood.route,
    Destination.AddActivity.route,
    Destination.Settings.route
)

private const val BREAKFAST_START_HOUR = 5
private const val BREAKFAST_END_HOUR = 10
private const val LUNCH_START_HOUR = 11
private const val LUNCH_END_HOUR = 14
private const val DINNER_START_HOUR = 17
private const val DINNER_END_HOUR = 21

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            val titleRes = featureTitleRes(currentRoute)
            if (titleRes != null) {
                TopAppBar(
                    title = {
                        Text(stringResource(titleRes))
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                bottomNavController.navigate(
                                    Destination.Settings.route
                                ) {
                                    launchSingleTop = true
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(
                                    R.string.open_settings
                                )
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (currentRoute !in routesWithoutBottomBar) {
                NavigationBar {
                    mainNavigationItems.forEach { item ->
                        NavigationBarItem(
                            selected =
                                currentRoute == item.destination.route,
                            onClick = {
                                bottomNavController.navigate(
                                    item.destination.route
                                ) {
                                    popUpTo(bottomNavController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes)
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
                DashboardScreenRoute(
                    onAddMeal = { date ->
                        bottomNavController.navigate(
                            Destination.AddFood.createRoute(
                                mealType = suggestedMealType(),
                                date = date
                            )
                        )
                    },
                    onAddActivity = { date ->
                        bottomNavController.navigate(
                            Destination.AddActivity.createRoute(date)
                        )
                    }
                )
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

            composable(Destination.Activity.route) {
                ActivityEntryScreenRoute(
                    onAddActivity = { date ->
                        bottomNavController.navigate(
                            Destination.AddActivity.createRoute(date)
                        )
                    }
                )
            }

            composable(
                route = Destination.AddActivity.route,
                arguments = listOf(
                    navArgument(Destination.AddActivity.DATE_ARGUMENT) {
                        type = NavType.LongType
                    }
                )
            ) {
                AddActivityScreenRoute(
                    onBack = {
                        bottomNavController.popBackStack()
                    },
                    onActivityAdded = {
                        bottomNavController.popBackStack()
                    }
                )
            }

            composable(Destination.Statistics.route) {
                StatisticsScreenRoute()
            }

            composable(Destination.Personal.route) {
                PersonalScreenRoute()
            }

            composable(Destination.Settings.route) {
                SettingsScreenRoute(
                    onBack = {
                        bottomNavController.popBackStack()
                    }
                )
            }
        }
    }
}

private fun featureTitleRes(route: String?): Int? {
    return when (route) {
        Destination.Dashboard.route -> R.string.dashboard_title
        Destination.Meal.route -> R.string.meal_diary_title
        Destination.Activity.route -> R.string.activity_diary_title
        Destination.Statistics.route -> R.string.statistics_title
        Destination.Personal.route -> R.string.personal_title
        else -> null
    }
}

/** Gợi ý loại bữa ăn phù hợp khi người dùng bấm shortcut. */
private fun suggestedMealType(
    hour: Int = LocalTime.now().hour
): MealType = when (hour) {
    in BREAKFAST_START_HOUR..BREAKFAST_END_HOUR ->
        MealType.BREAKFAST
    in LUNCH_START_HOUR..LUNCH_END_HOUR ->
        MealType.LUNCH
    in DINNER_START_HOUR..DINNER_END_HOUR ->
        MealType.DINNER
    else -> MealType.SNACK
}
