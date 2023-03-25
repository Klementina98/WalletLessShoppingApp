package com.example.walletless.data.data_source.remote.loyaltyCard

import kotlinx.coroutines.flow.Flow

interface LoyaltyCardRemoteDataSource {
    fun getLoyaltyCards(): Flow<List<LoyaltyCardDTO>>

    fun getLoyaltyCardById(cardId: String): Flow<LoyaltyCardDTO?>
}