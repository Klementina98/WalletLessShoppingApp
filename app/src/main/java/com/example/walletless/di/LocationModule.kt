package com.example.walletless.di

import android.content.Context
import com.example.walletless.presentation.scannedLoyaltyCard.LocationManager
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
}