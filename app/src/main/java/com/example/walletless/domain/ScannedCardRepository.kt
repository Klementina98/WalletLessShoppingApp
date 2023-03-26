package com.example.walletless.domain

import kotlinx.coroutines.flow.Flow

interface ScannedCardRepository {
    suspend fun saveScannedCardWithLocations(scannedCardWithLocationsDomain: ScannedCardWithLocationsDomain)
    fun getScannedCardsWithLocations(): Flow<List<ScannedCardWithLocationsDomain>>
    suspend fun deleteScannedCardWithLocations(scannedCardWithLocationsDomain: ScannedCardWithLocationsDomain)
}