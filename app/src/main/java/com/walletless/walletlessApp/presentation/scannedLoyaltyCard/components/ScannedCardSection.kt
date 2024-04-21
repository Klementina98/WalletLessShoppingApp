package com.walletless.walletlessApp.presentation.scannedLoyaltyCard.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.walletless.walletlessApp.R
import com.walletless.walletlessApp.presentation.DefaultAppBar
import com.walletless.walletlessApp.presentation.loyaltyCard.components.AppBackground
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.LocationManager
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.ScannedCardState
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.ScannedCardViewModel

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun ScannedCardSection(viewModel: ScannedCardViewModel,
                       locationManager: LocationManager,
                       navController: NavController,) {
    val scannedCardState by viewModel.scannedCardState.collectAsState()
    val userLocation by locationManager.userLocation.collectAsState()


    // Retrieve user location when the composable is first composed
    LaunchedEffect(Unit) {
        locationManager.fetchUserLocation()
    }

    Box {
        AppBackground()

        Scaffold(
            topBar = { DefaultAppBar(title = stringResource(id = R.string.dashboard)) },
            backgroundColor = Color.Transparent,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (scannedCardState) {
                    is ScannedCardState.Loading -> {
                        // Show CircularProgressBar
                        CircularProgressIndicator()
                    }
                    is ScannedCardState.Empty -> {
                        // Show EmptyState
                        EmptyState(navController)
                    }
                    is ScannedCardState.Success -> {
                        val allScannedCards = (scannedCardState as ScannedCardState.Success).scannedCards
                        val sortedScannedCards = if (userLocation != null) {
                            viewModel.sortCardsByDistance(allScannedCards, userLocation)
                        } else {
                            allScannedCards
                        }
                        ScannedCardsList(sortedScannedCards) {
                            viewModel.deleteScannedCard(it)
                        }
                    }

                }
            }
        }
    }
}