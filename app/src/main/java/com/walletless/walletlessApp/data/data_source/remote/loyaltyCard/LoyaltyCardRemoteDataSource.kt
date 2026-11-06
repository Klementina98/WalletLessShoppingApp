package com.walletless.walletlessApp.data.data_source.remote.loyaltyCard

import kotlinx.coroutines.flow.Flow

interface LoyaltyCardRemoteDataSource {
    fun getLoyaltyCards(): Flow<List<LoyaltyCardDTO>>

    /** One-shot lookup. Returns null when no card with [cardId] exists. */
    suspend fun getLoyaltyCardById(cardId: String): LoyaltyCardDTO?
}