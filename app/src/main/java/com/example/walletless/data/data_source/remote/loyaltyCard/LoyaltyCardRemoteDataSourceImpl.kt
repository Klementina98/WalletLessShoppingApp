package com.example.walletless.data.data_source.remote.loyaltyCard

import com.google.firebase.firestore.FirebaseFirestore

class LoyaltyCardRemoteDataSourceImpl (
    val fireStore: FirebaseFirestore
        ) : LoyaltyCardRemoteDataSource {

    override suspend fun getLoyaltyCards(): List<LoyaltyCardDTO> {
        return super.getLoyaltyCards()
    }
}