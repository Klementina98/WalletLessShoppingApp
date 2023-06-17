package com.example.walletless

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlusOne
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.rememberNavController
import com.example.walletless.navigation.BottomNavItem
import com.example.walletless.navigation.BottomNavigationBar
import com.example.walletless.navigation.Navigation
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel
import com.example.walletless.presentation.scannedLoyaltyCard.LocationManager
import com.example.walletless.presentation.scannedLoyaltyCard.ScannedCardViewModel
import com.example.walletless.ui.theme.WalletLessTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.*

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val loyaltyCardViewModel: LoyaltyCardViewModel by viewModels()
    private val scannedLoyaltyCardViewModel: ScannedCardViewModel by viewModels()
    private lateinit var locationManager: LocationManager


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    @SuppressLint("UnusedMaterialScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        locationManager = LocationManager(this)

        locationManager.requestLocationPermission()

        setContent {
            WalletLessTheme {
                val navController = rememberNavController()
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
                        setLocale = { language, context ->
                            setLocale(
                                language = language,
                                context = context
                            )
                        },
                        locationManager = locationManager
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

    private fun setLocale(language: String, context: Context) {
        val prefs = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString("selectedLanguage", language)
        editor.apply()

        val newLocale = Locale(language)
        Locale.setDefault(newLocale)

        val resources = context.resources
        val configuration = Configuration(resources.configuration)
        configuration.setLocale(newLocale)

        // Update the app's resources configuration with the new locale
        resources.updateConfiguration(configuration, resources.displayMetrics)

        // Recreate the activity to apply the updated configuration immediately
        (context as? Activity)?.recreate()
    }
}
