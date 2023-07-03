package com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard

import kotlinx.coroutines.flow.Flow

interface ScannedCardLocalDataSource {
    suspend fun saveScannedCard(scannedCardWithLocations: ScannedCardWithLocations)
    fun getScannedCards(): Flow<List<ScannedCardWithLocations>>

    suspend fun deleteScannedCard(scannedCardWithLocations: ScannedCardWithLocations)
}