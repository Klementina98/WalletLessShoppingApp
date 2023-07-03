package com.walletless.walletlessApp.domain

import com.walletless.walletlessApp.domain.LoyaltyCard
import kotlinx.coroutines.flow.Flow

interface LoyaltyCardRepository {
    fun getCards() :Flow<List<LoyaltyCard>>

    fun getLoyaltyCardById(cardId: String): Flow<LoyaltyCard>
}