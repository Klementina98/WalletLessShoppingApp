package com.walletless.walletlessApp.navigation

sealed class Screen(
    val route: String
){
    object ScannedLoyaltyCardsScreen : Screen(route = "home")
    object LoyaltyCardsScreen : Screen(route = "merchants")
    object SettingsScreen : Screen(route = "settings")
    object CameraScanRemoteLoyaltyCard : Screen(route = "camera")
    object CameraScanUnknownLoyaltyCard : Screen(route = "unknownCard")
}
