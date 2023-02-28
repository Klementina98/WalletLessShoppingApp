package com.example.walletless.data.data_source.remote.loyaltyCard

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import java.lang.Exception

class LoyaltyCardRemoteDataSourceImpl(
    val firebaseDB: DatabaseReference
) : LoyaltyCardRemoteDataSource {
    override suspend fun getLoyaltyCards() {
        firebaseDB.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                //whenEver there is a change data this method will be called
                try {
                    val allCards: List<LoyaltyCardDTO> = snapshot.children.map { dataSnapshot ->
                        dataSnapshot.getValue(LoyaltyCardDTO::class.java)!!
                    }
                    println("Something is happening")

                } catch (e: Exception) {
                    println(e.message)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Cancelled", "onCancelled: ${error.toException()}")
            }
        })
    }
}