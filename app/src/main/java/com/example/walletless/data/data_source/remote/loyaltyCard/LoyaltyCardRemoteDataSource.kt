package com.example.walletless.data.data_source.remote.loyaltyCard

import com.example.walletless.common.Constants
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface LoyaltyCardRemoteDataSource {
    suspend fun getLoyaltyCards()
}