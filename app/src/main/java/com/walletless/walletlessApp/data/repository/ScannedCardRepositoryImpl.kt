package com.walletless.walletlessApp.data.repository

import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSource
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.toScannedCardWithLocationsDomain
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.domain.ScannedCardRepository
import com.walletless.walletlessApp.domain.toScannedCardWithLocations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScannedCardRepositoryImpl @Inject constructor(
    private val localDataSource: ScannedCardLocalDataSource

) : ScannedCardRepository {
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