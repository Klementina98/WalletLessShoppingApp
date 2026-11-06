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
abstract class ScannedCardsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(card: ScannedCardEntity)

    @Query("SELECT * FROM scanned_loyalty_cards")
    abstract fun getAll(): Flow<List<ScannedCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertLocation(location: LocationEntity)

    @Delete
    abstract suspend fun deleteScannedCard(scannedCard: ScannedCardEntity)

    @Delete
    abstract suspend fun deleteLocation(location: LocationEntity)

    @Query("DELETE FROM scanned_loyalty_cards_locations WHERE cardId = :cardId")
    abstract suspend fun deleteLocationsByCardId(cardId: String)

    @Transaction
    @Query("SELECT * FROM scanned_loyalty_cards where name =:loyaltyCardName")
    abstract suspend fun getLoyaltyCardWithLocation(loyaltyCardName: String): List<ScannedCardWithLocations>

    @Transaction
    @Query("SELECT * FROM scanned_loyalty_cards")
    abstract fun getScannedCards(): Flow<List<ScannedCardWithLocations>>

    /**
     * Saves the card and replaces its locations. Locations are matched by card id, not by their
     * own (auto-generated) id, so saving the same card again never duplicates its locations.
     */
    @Transaction
    open suspend fun saveScannedCard(card: ScannedCardEntity, locations: List<LocationEntity>) {
        insert(card)
        deleteLocationsByCardId(card.cardId)
        locations.forEach { insertLocation(it) }
    }

    /** Deletes the card together with all of its locations. */
    @Transaction
    open suspend fun deleteScannedCardWithLocations(card: ScannedCardEntity) {
        deleteLocationsByCardId(card.cardId)
        deleteScannedCard(card)
    }
}
