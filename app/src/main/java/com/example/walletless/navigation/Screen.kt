package com.example.walletless.navigation

sealed class Screen(
    val route: String
){
    object ScannedLoyaltyCardsScreen : Screen(route = "home")
    object LoyaltyCardsScreen : Screen(route = "merchants")
    object SettingsScreen : Screen (route = "settings")
    object CameraScan : Screen (route = "camera")

    fun withArgs(vararg args: String) : String{
        return buildString {
            append(route)
            args.forEach { arg ->
                append("/$arg")
            }
        }
    }
}
