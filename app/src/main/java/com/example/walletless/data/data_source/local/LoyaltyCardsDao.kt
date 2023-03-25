package com.example.walletless.data.data_source.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.LocationEntity
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedLoyaltyCardWithLocations
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LoyaltyCardsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: ScannedCardEntity)

    @Query("SELECT * FROM scanned_loyalty_cards")
    fun getAll(): Flow<List<ScannedCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationEntity)

    @Transaction
    @Query("SELECT * FROM scanned_loyalty_cards where name =:loyaltyCardName")
    suspend fun getLoyaltyCardWithLocation(loyaltyCardName: String): List<ScannedLoyaltyCardWithLocations>

    @Transaction
    @Query("SELECT * FROM scanned_loyalty_cards")
    fun getLoyaltyCardsWithLocations(): Flow<List<ScannedLoyaltyCardWithLocations>>

}