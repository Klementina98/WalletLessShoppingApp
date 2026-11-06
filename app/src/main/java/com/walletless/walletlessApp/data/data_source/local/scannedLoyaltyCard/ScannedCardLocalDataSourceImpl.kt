package com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard

import com.walletless.walletlessApp.data.data_source.local.ScannedCardsDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class ScannedCardLocalDataSourceImpl @Inject constructor(
    private val scannedCardsDao: ScannedCardsDao

) : ScannedCardLocalDataSource {
    override suspend fun saveScannedCard(scannedCard: ScannedCardWithLocations) {
        scannedCardsDao.saveScannedCard(scannedCard.scannedCardEntity, scannedCard.locations)
    }

    override fun getScannedCards(): Flow<List<ScannedCardWithLocations>> {
        return scannedCardsDao.getScannedCards()
            .distinctUntilChanged() // optional - emits only distinct lists
    }

    override suspend fun deleteScannedCard(scannedCardWithLocations: ScannedCardWithLocations) {
        scannedCardsDao.deleteScannedCardWithLocations(scannedCardWithLocations.scannedCardEntity)
    }

}
