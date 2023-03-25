package com.example.walletless.data.data_source.remote.loyaltyCard

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class LoyaltyCardRemoteDataSourceImpl(
    val firebaseDB: DatabaseReference
) : LoyaltyCardRemoteDataSource {
    override fun getLoyaltyCards(): Flow<List<LoyaltyCardDTO>> = callbackFlow {

        // This listener will be called whenever there is a change in data
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    // Convert the snapshot to a list of LoyaltyCardDTO objects
                    val allCards: List<LoyaltyCardDTO> = snapshot.children.mapNotNull { dataSnapshot ->
                        dataSnapshot.getValue(LoyaltyCardDTO::class.java)
                    }
                    // Send the latest list of cards to the flow
                    trySend(allCards).isSuccess
                } catch (e: Exception) {
                    // If there is an error, emit an error to the flow
                    channel.close(e)
                }
            }
            override fun onCancelled(error: DatabaseError) {
                // If the listener is cancelled, emit an error to the flow
                channel.close(error.toException())
            }
        }
        // Add the listener to the Firebase reference
        firebaseDB.addValueEventListener(listener)
        // Remove the listener when the flow is cancelled
        awaitClose {
            firebaseDB.removeEventListener(listener)
        }
    }
    override fun getLoyaltyCardById(cardId: String): Flow<LoyaltyCardDTO?> = callbackFlow {
        // This listener will be called whenever there is a change in data
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    // Get the loyalty card with the specified ID
                    val loyaltyCard = snapshot.getValue(LoyaltyCardDTO::class.java)
                    // Send the latest loyalty card to the flow
                    trySend(loyaltyCard).isSuccess
                } catch (e: Exception) {
                    // If there is an error, emit an error to the flow
                    channel.close(e)
                }
            }
            override fun onCancelled(error: DatabaseError) {
                // If the listener is cancelled, emit an error to the flow
                channel.close(error.toException())
            }
        }
        // Add the listener to the Firebase reference for the specified card ID
        firebaseDB.child(cardId).addListenerForSingleValueEvent(listener)

        // Remove the listener when the flow is cancelled
        awaitClose {
            firebaseDB.child(cardId).removeEventListener(listener)
        }
    }

}