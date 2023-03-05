package com.example.walletless.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel
import com.example.walletless.presentation.loyaltyCard.components.LoyaltyCardList
import com.example.walletless.presentation.loyaltyCard.components.LoyaltyCardsTestNav
import com.example.walletless.presentation.scannedLoyaltyCard.components.ScannedLoyaltyCardsTestNav
import com.example.walletless.presentation.settings.components.SettingsTestNav

@Composable
fun Navigation(navController: NavHostController, loyaltyCardViewModel: LoyaltyCardViewModel) {
    NavHost(
        navController = navController,
        startDestination = Screen.ScannedLoyaltyCardsScreen.route
    ) {
        composable(
            route = Screen.ScannedLoyaltyCardsScreen.route, // + "/{test}/{test2}"
            arguments = listOf(
                navArgument("test") {
                    type = NavType.StringType
                    defaultValue = "Test"
                }
            )
        ) {entry ->
            //if you wan to pass that argument "test" to have it ScannedLoyaltyCardsScreen
            var argumentTest = entry.arguments?.getString("name")
            ScannedLoyaltyCardsTestNav(navController)
        }
        composable(
            route = Screen.LoyaltyCardsScreen.route) {
            LoyaltyCardList(viewModel = loyaltyCardViewModel)
        }
        composable(route = Screen.SettingsScreen.route) {
            SettingsTestNav()
        }
    }
}