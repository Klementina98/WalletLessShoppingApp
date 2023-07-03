package com.walletless.walletlessApp.data.data_source.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.LocationEntity
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardEntity
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardWithLocations
import kotlinx.coroutines.flow.Flow

@Dao
interface ScannedCardsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: ScannedCardEntity)

    @Query("SELECT * FROM scanned_loyalty_cards")
    fun getAll(): Flow<List<ScannedCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationEntity)

    @Delete
    suspend fun deleteScannedCard(scannedCard: ScannedCardEntity)
    @Delete
    suspend fun deleteLocation(location: LocationEntity)

    @Transaction
    @Query("SELECT * FROM scanned_loyalty_cards where name =:loyaltyCardName")
    suspend fun getLoyaltyCardWithLocation(loyaltyCardName: String): List<ScannedCardWithLocations>

    @Transaction
    @Query("SELECT * FROM scanned_loyalty_cards")
    fun getScannedCards(): Flow<List<ScannedCardWithLocations>>



}