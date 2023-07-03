package com.walletless.walletlessApp.data.data_source.remote.loyaltyCard

import com.walletless.walletlessApp.data.data_source.remote.loyaltyCard.LoyaltyCardDTO
import kotlinx.coroutines.flow.Flow

interface LoyaltyCardRemoteDataSource {
    fun getLoyaltyCards(): Flow<List<LoyaltyCardDTO>>

    fun getLoyaltyCardById(cardId: String): Flow<LoyaltyCardDTO?>
}