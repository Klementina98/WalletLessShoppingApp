package com.example.walletless.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.walletless.presentation.camera.CameraScan
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel
import com.example.walletless.presentation.loyaltyCard.components.LoyaltyCardList
import com.example.walletless.presentation.scannedLoyaltyCard.ScannedCardViewModel
import com.example.walletless.presentation.scannedLoyaltyCard.components.ScannedLoyaltyCardsScreenTest
import com.example.walletless.presentation.settings.components.SettingsTestNav

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun Navigation(navController: NavHostController, scannedLoyaltyCardViewModel: ScannedCardViewModel, loyaltyCardViewModel: LoyaltyCardViewModel) {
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
        ) { entry ->
            //if you wan to pass that argument "test" to have it ScannedLoyaltyCardsScreen
            var argumentTest = entry.arguments?.getString("name")
            ScannedLoyaltyCardsScreenTest()
        }
        composable(
            route = Screen.LoyaltyCardsScreen.route
        ) {
            LoyaltyCardList(navController = navController, viewModel = loyaltyCardViewModel)
        }
        composable(route = Screen.SettingsScreen.route) {
            SettingsTestNav()
        }

        composable(route = Screen.CameraScan.route + "/{loyaltyCardId}",
            arguments = listOf(
                navArgument("loyaltyCardId") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )) { entry ->
            val cardId =  entry.arguments?.getString("loyaltyCardId") ?: ""
            val navigateToDashboard = {
                navController.navigate(Screen.ScannedLoyaltyCardsScreen.route)
            }
            val saveCard: (code: String, format: String) -> Unit =  { code, format ->
                scannedLoyaltyCardViewModel.saveScannedCard(cardId, code, format)
            }
            CameraScan(navigateToDashboard, saveCard)
        }
    }
}