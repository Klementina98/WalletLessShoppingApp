package com.example.walletless.domain

import kotlinx.coroutines.flow.Flow

interface ScannedCardRepository {
    suspend fun saveScannedCard(scannedCard: ScannedCard)
    fun getScannedCards(): Flow<List<ScannedCard>>
    suspend fun deleteScannedCard(scannedCard: ScannedCard)
}