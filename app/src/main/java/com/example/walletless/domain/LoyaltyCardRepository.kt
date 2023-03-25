package com.example.walletless.domain

import androidx.lifecycle.LiveData
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardDTO
import kotlinx.coroutines.flow.Flow

interface LoyaltyCardRepository {
    fun getCards() :Flow<List<LoyaltyCard>>

    fun getLoyaltyCardById(cardId: String): Flow<LoyaltyCard>
}