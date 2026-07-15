package com.fpt.healthtracker.core.navigation

sealed class Destination(val route: String){
    object Onboarding: Destination("onboarding")
    object Dashboard: Destination("dashboard")
}