package com.walletless.walletlessApp.di

import android.content.Context
import com.walletless.walletlessApp.domain.UserLocationSource
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.LocationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object LocationModule {

    @Singleton
    @Provides
    fun provideLocationManager(context: Context): LocationManager {
        return LocationManager(context)
    }

    // Same singleton instance, exposed through the interface the ViewModel depends on.
    @Provides
    fun provideUserLocationSource(locationManager: LocationManager): UserLocationSource {
        return locationManager
    }
}
