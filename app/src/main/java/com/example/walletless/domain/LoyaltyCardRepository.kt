package com.example.walletless.domain

import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardDTO
import kotlinx.coroutines.flow.Flow

interface LoyaltyCardRepository {
    fun getCards() : Flow<List<LoyaltyCardDTO>>
}