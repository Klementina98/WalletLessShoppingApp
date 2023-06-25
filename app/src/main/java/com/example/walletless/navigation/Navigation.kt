package com.example.walletless.navigation

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.walletless.presentation.camera.BarcodeType
import com.example.walletless.presentation.camera.CameraScan
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel
import com.example.walletless.presentation.loyaltyCard.components.LoyaltyCardList
import com.example.walletless.presentation.loyaltyCard.components.LoyaltyCardWrapper
import com.example.walletless.presentation.scannedLoyaltyCard.LocationManager
import com.example.walletless.presentation.scannedLoyaltyCard.ScannedCardViewModel
import com.example.walletless.presentation.scannedLoyaltyCard.components.ScannedCardSection
import com.example.walletless.presentation.scannedLoyaltyCard.components.ScannedCardsList
import com.example.walletless.presentation.settings.Language
import com.example.walletless.presentation.settings.components.SettingsContainer

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun Navigation(navController: NavHostController,
               scannedLoyaltyCardViewModel: ScannedCardViewModel,
               loyaltyCardViewModel: LoyaltyCardViewModel,
               context: Context,
                locationManager: LocationManager,
               onLanguageChanged: (Language) -> Unit) {
    NavHost(
        navController = navController,
        startDestination = Screen.ScannedLoyaltyCardsScreen.route
    ) {
        composable(
            route = Screen.ScannedLoyaltyCardsScreen.route,
        ) {
            ScannedCardSection(viewModel = scannedLoyaltyCardViewModel, locationManager = locationManager)
        }
        composable(
            route = Screen.LoyaltyCardsScreen.route
        ) {
            LoyaltyCardWrapper(navController = navController, viewModel = loyaltyCardViewModel)
        }
        composable(route = Screen.SettingsScreen.route) {
            SettingsContainer(context, onLanguageChanged)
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
            val saveCard: (code: String, format: BarcodeType) -> Unit =  { code, format ->
                scannedLoyaltyCardViewModel.saveScannedCard(cardId, code, format)
            }
            CameraScan(navigateToDashboard, saveCard)
        }
    }
}