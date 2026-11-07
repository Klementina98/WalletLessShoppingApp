package com.walletless.walletlessApp

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.rememberNavController
import com.walletless.walletlessApp.navigation.BottomNavItem
import com.walletless.walletlessApp.navigation.BottomNavigationBar
import com.walletless.walletlessApp.navigation.Navigation
import com.walletless.walletlessApp.presentation.loyaltyCard.LoyaltyCardViewModel
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.LocationManager
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.ScannedCardViewModel
import com.walletless.walletlessApp.presentation.settings.LanguageManager
import com.walletless.walletlessApp.presentation.stories.StoriesViewModel
import com.walletless.walletlessApp.ui.theme.WalletLessTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val loyaltyCardViewModel: LoyaltyCardViewModel by viewModels()
    private val scannedLoyaltyCardViewModel: ScannedCardViewModel by viewModels()
    private val storiesViewModel: StoriesViewModel by viewModels()

    // Same singleton instance the ScannedCardViewModel observes (provided by Hilt).
    @Inject
    lateinit var locationManager: LocationManager

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            locationManager.fetchUserLocation()
        }
    }


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    @SuppressLint("UnusedMaterialScaffoldPaddingParameter", "UnrememberedMutableState")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LanguageManager.initialize(this)

        if (locationManager.isLocationPermissionGranted()) {
            locationManager.fetchUserLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        setContent {
            WalletLessTheme {
                val navController = rememberNavController()
                val currentLanguage = mutableStateOf(LanguageManager.getCurrentLanguage())

                Scaffold(
                    bottomBar = {
                        BottomNavigationBar(
                            items = listOf(
                                BottomNavItem(
                                    name = stringResource(id = R.string.dashboard),
                                    route = "home",
                                    icon = Icons.Filled.Wallet
                                ),
                                BottomNavItem(
                                    name = stringResource(id = R.string.loyaltyCards),
                                    route = "merchants",
                                    icon = Icons.Filled.AddBox
                                ),
                                BottomNavItem(
                                    name = stringResource(id = R.string.settings),
                                    route = "settings",
                                    icon = Icons.Filled.Tune
                                )
                            ),
                            navController = navController,
                            onItemClick = {
                                navController.navigate(it.route)
                            }
                        )
                    }
                ) {
                    Navigation(
                        navController = navController,
                        scannedLoyaltyCardViewModel = scannedLoyaltyCardViewModel,
                        storiesViewModel = storiesViewModel,
                        loyaltyCardViewModel = loyaltyCardViewModel,
                        context = this,
                        locationManager = locationManager,
                        onLanguageChanged = {
                            currentLanguage.value = it
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Picks up new stories when the app comes back to the foreground (cached for a few minutes).
        storiesViewModel.refresh()
    }
}
