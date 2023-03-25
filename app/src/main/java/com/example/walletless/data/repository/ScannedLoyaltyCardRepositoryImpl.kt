package com.example.walletless.data.repository

import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedLoyaltyCardLocalDataSource
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.toLoyaltyCardWithLocationsDomain
import com.example.walletless.domain.LoyaltyCardWithLocationsDomain
import com.example.walletless.domain.ScannedLoyaltyCardRepository
import com.example.walletless.domain.toLoyaltyCardWithLocations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScannedLoyaltyCardRepositoryImpl @Inject constructor(
    private val localDataSource: ScannedLoyaltyCardLocalDataSource

) : ScannedLoyaltyCardRepository{
    override suspend fun saveLoyaltyCardWithLocations(loyaltyCardWithLocationsDomain: LoyaltyCardWithLocationsDomain) {
        localDataSource.saveLoyaltyCardWithLocations(loyaltyCardWithLocationsDomain.toLoyaltyCardWithLocations())
    }
    override fun getLoyaltyCardsWithLocations(): Flow<List<LoyaltyCardWithLocationsDomain>> {
        return localDataSource.getLoyaltyCardsWithLocations().map {cardList->
            cardList.map {card ->
                card.toLoyaltyCardWithLocationsDomain()
            }
        }
    }
}