package com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard

import com.walletless.walletlessApp.data.data_source.local.ScannedCardsDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ScannedCardLocalDataSourceImpl @Inject constructor(
    private val scannedCardsDao: ScannedCardsDao

) : ScannedCardLocalDataSource {
    override suspend fun saveScannedCard(scannedCard: ScannedCardWithLocations) {
        scannedCardsDao.insert(scannedCard.scannedCardEntity) // save LoyaltyCardEntity
        scannedCard.locations.forEach { location ->
            scannedCardsDao.insertLocation(location) // save LocationEntity
        }
    }

    override fun getScannedCards(): Flow<List<ScannedCardWithLocations>> {
        return scannedCardsDao.getScannedCards()
            .distinctUntilChanged() // optional - emits only distinct lists
    }

    override suspend fun deleteScannedCard(scannedCardWithLocations: ScannedCardWithLocations) {
        withContext(Dispatchers.IO) {
            scannedCardsDao.deleteScannedCard(scannedCardWithLocations.scannedCardEntity)
            scannedCardWithLocations.locations.forEach { location ->
                scannedCardsDao.deleteLocation(location)

            }
        }
    }

}