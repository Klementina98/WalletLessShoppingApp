package com.example.walletless.data.repository

import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSource
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.toScannedCardWithLocationsDomain
import com.example.walletless.domain.ScannedCard
import com.example.walletless.domain.ScannedCardRepository
import com.example.walletless.domain.toScannedCardWithLocations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScannedCardRepositoryImpl @Inject constructor(
    private val localDataSource: ScannedCardLocalDataSource

) : ScannedCardRepository{
    override suspend fun saveScannedCard(scannedCard: ScannedCard) {
        localDataSource.saveScannedCard(scannedCard.toScannedCardWithLocations())
    }
    override fun getScannedCards(): Flow<List<ScannedCard>> {
        return localDataSource.getScannedCards().map { cardList->
            cardList.map {card ->
                card.toScannedCardWithLocationsDomain()
            }
        }
    }
    override suspend fun deleteScannedCard(scannedCard: ScannedCard) {
        localDataSource.deleteScannedCard(scannedCard.toScannedCardWithLocations())
    }
}