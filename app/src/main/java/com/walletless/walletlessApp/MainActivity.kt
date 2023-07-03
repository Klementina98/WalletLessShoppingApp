package com.walletless.walletlessApp

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import com.walletless.walletlessApp.ui.theme.WalletLessTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.*

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val loyaltyCardViewModel: LoyaltyCardViewModel by viewModels()
    private val scannedLoyaltyCardViewModel: ScannedCardViewModel by viewModels()
    private lateinit var locationManager: LocationManager


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    @SuppressLint("UnusedMaterialScaffoldPaddingParameter", "UnrememberedMutableState")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LanguageManager.initialize(this)

        locationManager = LocationManager(this)

        locationManager.requestLocationPermission()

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

    // handle request permission result
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        locationManager.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

}
