package com.example.walletless.domain

import kotlinx.coroutines.flow.Flow

interface ScannedLoyaltyCardRepository {
    suspend fun saveLoyaltyCardWithLocations(loyaltyCardWithLocationsDomain: LoyaltyCardWithLocationsDomain)

    fun getLoyaltyCardsWithLocations(): Flow<List<LoyaltyCardWithLocationsDomain>>
}