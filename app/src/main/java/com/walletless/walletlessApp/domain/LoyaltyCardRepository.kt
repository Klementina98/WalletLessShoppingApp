package com.walletless.walletlessApp.domain

import kotlinx.coroutines.flow.Flow

interface LoyaltyCardRepository {
    fun getCards() :Flow<List<LoyaltyCard>>

    /** One-shot lookup. Returns null when no card with [cardId] exists. */
    suspend fun getLoyaltyCardById(cardId: String): LoyaltyCard?
}