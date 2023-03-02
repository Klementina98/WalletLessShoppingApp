package com.example.walletless.data.repository

import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardDTO
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSource
import com.example.walletless.domain.LoyaltyCardRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoyaltyCardRepositoryImpl @Inject constructor(
    private val loyaltyCardRemoteDataSource: LoyaltyCardRemoteDataSource
) : LoyaltyCardRepository {
    override fun getCards(): Flow<List<LoyaltyCardDTO>> {
        return loyaltyCardRemoteDataSource.getLoyaltyCards()
    }
}