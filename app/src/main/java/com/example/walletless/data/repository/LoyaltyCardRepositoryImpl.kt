package com.example.walletless.data.repository

import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSource
import com.example.walletless.domain.LoyaltyCardRepository
import javax.inject.Inject

class LoyaltyCardRepositoryImpl @Inject constructor(
    private val loyaltyCardRemoteDataSource: LoyaltyCardRemoteDataSource
) : LoyaltyCardRepository {
    override suspend fun getCards() {
        loyaltyCardRemoteDataSource.getLoyaltyCards()
    }
}