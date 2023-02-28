package com.example.walletless.navigation

sealed class Screen(
    val route: String
){
    object ScannedLoyaltyCardsScreen : Screen(route = "dashboard_screen")
    object LoyaltyCardsScreen : Screen(route = "merchants_screen")
    object SettingsScreen : Screen (route = "settings_screen")

    fun withArgs(vararg args: String) : String{
        return buildString {
            append(route)
            args.forEach { arg ->
                append("/$arg")
            }
        }
    }
}
