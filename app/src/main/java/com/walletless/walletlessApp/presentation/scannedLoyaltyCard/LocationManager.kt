package com.walletless.walletlessApp.presentation.scannedLoyaltyCard

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.walletless.walletlessApp.domain.Location
import com.walletless.walletlessApp.domain.UserLocationSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Single, app-wide source of the user's location (provided as a Hilt singleton).
 * It only checks permission and fetches updates; asking the user for the permission is done by
 * the Activity, because a permission request needs an Activity and this class only holds the
 * application context.
 */
class LocationManager(context: Context) : UserLocationSource {

    private val appContext = context.applicationContext

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    private val _userLocation = MutableStateFlow<Location?>(null)
    override val userLocation: StateFlow<Location?> = _userLocation

    private var isRequestingUpdates = false

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationResult.lastLocation?.let { location ->
                _userLocation.value = Location(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            }
        }
    }

    fun isLocationPermissionGranted(): Boolean {
        return isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ||
                isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    private fun isGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(appContext, permission) ==
                PackageManager.PERMISSION_GRANTED
    }

    /**
     * Starts receiving location updates if the permission is granted. Safe to call many times:
     * only one update request is ever registered.
     */
    @SuppressLint("MissingPermission") // checked in isLocationPermissionGranted()
    fun fetchUserLocation() {
        if (!isLocationPermissionGranted() || isRequestingUpdates) return

        isRequestingUpdates = true
        val locationRequest = LocationRequest.create()
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            null
        ).addOnFailureListener {
            // Allow a later call to try again.
            isRequestingUpdates = false
        }
    }
}
