package com.walletless.walletlessApp.navigation

import androidx.camera.core.ExperimentalGetImage
import android.content.Context
import android.os.Build
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.walletless.walletlessApp.presentation.camera.BarcodeType
import com.walletless.walletlessApp.presentation.camera.CameraScan
import com.walletless.walletlessApp.presentation.loyaltyCard.LoyaltyCardViewModel
import com.walletless.walletlessApp.presentation.loyaltyCard.components.LoyaltyCardWrapper
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.LocationManager
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.ScannedCardViewModel
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.components.ScannedCardSection
import com.walletless.walletlessApp.presentation.settings.Language
import com.walletless.walletlessApp.presentation.settings.components.SettingsContainer

@OptIn(ExperimentalGetImage::class) // CameraScan uses the experimental CameraX image API (AndroidX OptIn: the lint check does not accept kotlin.OptIn)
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
            ScannedCardSection(
                viewModel = scannedLoyaltyCardViewModel,
                locationManager = locationManager,
                navController = navController)
        }
        composable(
            route = Screen.LoyaltyCardsScreen.route
        ) {
            LoyaltyCardWrapper(navController = navController, viewModel = loyaltyCardViewModel)
        }
        composable(route = Screen.SettingsScreen.route) {
            SettingsContainer(context, onLanguageChanged)
        }

        composable(
            route = Screen.CameraScanRemoteLoyaltyCard.route + "/{loyaltyCardId}",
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

        composable(
            route = Screen.CameraScanUnknownLoyaltyCard.route + "/{loyaltyCardName}",
            arguments = listOf(
                navArgument("loyaltyCardName") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )) { entry ->
            val cardName =  entry.arguments?.getString("loyaltyCardName") ?: ""
            val navigateToDashboard = {
                navController.navigate(Screen.ScannedLoyaltyCardsScreen.route)
            }
            val saveCard: (code: String, format: BarcodeType) -> Unit =  { code, format ->
                scannedLoyaltyCardViewModel.saveUnknownScannedCard(cardName, code, format)
            }
            CameraScan(navigateToDashboard, saveCard)
        }

    }
}