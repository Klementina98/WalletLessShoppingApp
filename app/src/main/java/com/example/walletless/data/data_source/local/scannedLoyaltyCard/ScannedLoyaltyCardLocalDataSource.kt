package com.example.walletless.data.data_source.local.scannedLoyaltyCard

import kotlinx.coroutines.flow.Flow

interface ScannedLoyaltyCardLocalDataSource {
    suspend fun saveLoyaltyCardWithLocations(scannedLoyaltyCardWithLocations: ScannedLoyaltyCardWithLocations)
    fun getLoyaltyCardsWithLocations(): Flow<List<ScannedLoyaltyCardWithLocations>>
}