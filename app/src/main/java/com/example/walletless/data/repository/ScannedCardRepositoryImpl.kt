package com.example.walletless.data.repository

import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSource
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.toLoyaltyCardWithLocationsDomain
import com.example.walletless.domain.ScannedCardWithLocationsDomain
import com.example.walletless.domain.ScannedCardRepository
import com.example.walletless.domain.toScannedCardWithLocations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScannedCardRepositoryImpl @Inject constructor(
    private val localDataSource: ScannedCardLocalDataSource

) : ScannedCardRepository{
    override suspend fun saveScannedCardWithLocations(scannedCardWithLocationsDomain: ScannedCardWithLocationsDomain) {
        localDataSource.saveLoyaltyCardWithLocations(scannedCardWithLocationsDomain.toScannedCardWithLocations())
    }
    override fun getScannedCardsWithLocations(): Flow<List<ScannedCardWithLocationsDomain>> {
        return localDataSource.getLoyaltyCardsWithLocations().map {cardList->
            cardList.map {card ->
                card.toLoyaltyCardWithLocationsDomain()
            }
        }
    }
    override suspend fun deleteScannedCardWithLocations(scannedCardWithLocationsDomain: ScannedCardWithLocationsDomain) {
        localDataSource.deleteScannedCardWithLocations(scannedCardWithLocationsDomain.toScannedCardWithLocations())
    }
}