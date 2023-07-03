package com.walletless.walletlessApp.data.repository

import com.walletless.walletlessApp.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSource
import com.walletless.walletlessApp.data.data_source.remote.loyaltyCard.toDomainModel
import com.walletless.walletlessApp.domain.LoyaltyCard
import com.walletless.walletlessApp.domain.LoyaltyCardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LoyaltyCardRepositoryImpl @Inject constructor(
    private val loyaltyCardRemoteDataSource: LoyaltyCardRemoteDataSource
) : LoyaltyCardRepository {
    override fun getCards(): Flow<List<LoyaltyCard>> {
        return loyaltyCardRemoteDataSource.getLoyaltyCards().map { it.map { it.toDomainModel() } }
    }

    override fun getLoyaltyCardById(cardId: String): Flow<LoyaltyCard> {
        return loyaltyCardRemoteDataSource.getLoyaltyCardById(cardId).map { it!!.toDomainModel() }
    }
}