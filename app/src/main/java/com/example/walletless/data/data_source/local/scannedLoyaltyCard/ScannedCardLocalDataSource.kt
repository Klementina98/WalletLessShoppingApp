package com.example.walletless.data.data_source.local.scannedLoyaltyCard

import kotlinx.coroutines.flow.Flow

interface ScannedCardLocalDataSource {
    suspend fun saveLoyaltyCardWithLocations(scannedCardWithLocations: ScannedCardWithLocations)
    fun getLoyaltyCardsWithLocations(): Flow<List<ScannedCardWithLocations>>

    suspend fun deleteScannedCardWithLocations(scannedCardWithLocations: ScannedCardWithLocations)
}