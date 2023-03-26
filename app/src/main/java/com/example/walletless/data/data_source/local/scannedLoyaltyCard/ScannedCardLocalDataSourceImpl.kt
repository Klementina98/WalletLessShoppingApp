package com.example.walletless.data.data_source.local.scannedLoyaltyCard

import com.example.walletless.data.data_source.local.ScannedCardsDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ScannedCardLocalDataSourceImpl @Inject constructor(
    private val scannedCardsDao: ScannedCardsDao

) : ScannedCardLocalDataSource{
    override suspend fun saveLoyaltyCardWithLocations(scannedCardWithLocations: ScannedCardWithLocations) {
        scannedCardsDao.insert(scannedCardWithLocations.scannedCardEntity) // save LoyaltyCardEntity
        scannedCardWithLocations.locations.forEach { location ->
            scannedCardsDao.insertLocation(location) // save LocationEntity
        }
    }

    override fun getLoyaltyCardsWithLocations(): Flow<List<ScannedCardWithLocations>> {
        return scannedCardsDao.getLoyaltyCardsWithLocations()
            .distinctUntilChanged() // optional - emits only distinct lists
    }

    override suspend fun deleteScannedCardWithLocations(scannedCardWithLocations: ScannedCardWithLocations) {
        withContext(Dispatchers.IO) {
            scannedCardsDao.deleteScannedCardWithLocations(scannedCardWithLocations.scannedCardEntity)
            scannedCardWithLocations.locations.forEach { location ->
                scannedCardsDao.deleteLocation(location)

            }
        }
    }

}