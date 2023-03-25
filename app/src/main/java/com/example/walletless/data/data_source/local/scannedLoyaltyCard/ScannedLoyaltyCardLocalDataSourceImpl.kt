package com.example.walletless.data.data_source.local.scannedLoyaltyCard

import com.example.walletless.data.data_source.local.LoyaltyCardsDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class ScannedLoyaltyCardLocalDataSourceImpl @Inject constructor(
    private val loyaltyCardsDao: LoyaltyCardsDao

) : ScannedLoyaltyCardLocalDataSource{
    override suspend fun saveLoyaltyCardWithLocations(scannedLoyaltyCardWithLocations: ScannedLoyaltyCardWithLocations) {
        loyaltyCardsDao.insert(scannedLoyaltyCardWithLocations.scannedCardEntity) // save LoyaltyCardEntity
        scannedLoyaltyCardWithLocations.locations.forEach { location ->
            loyaltyCardsDao.insertLocation(location) // save LocationEntity
        }
    }

    override fun getLoyaltyCardsWithLocations(): Flow<List<ScannedLoyaltyCardWithLocations>> {
        return loyaltyCardsDao.getLoyaltyCardsWithLocations()
            .distinctUntilChanged() // optional - emits only distinct lists
    }
}