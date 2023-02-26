package com.example.walletless.data.data_source.remote.loyaltyCard

import com.example.walletless.common.Constants
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface LoyaltyCardRemoteDataSource {

//    private val firestore: FirebaseFirestore
//        get() = FirebaseFirestore.getInstance()
//
//    private val cardsCollection: CollectionReference
//        get() = firestore.collection(Constants.CARDS_COLLECTION)
//
//    suspend fun getLoyaltyCards() : List<LoyaltyCardDTO> {
//        return try {
//            cardsCollection.get().await().toObjects(LoyaltyCardDTO::class.java)
//        }catch (e: Exception){
//            emptyList()
//        }
//    }

    suspend fun getLoyaltyCards(): List<LoyaltyCardDTO>{
        return arrayListOf()
    }
}