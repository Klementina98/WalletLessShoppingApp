package com.walletless.walletlessApp.di

import androidx.room.Database
import androidx.room.RoomDatabase
import com.walletless.walletlessApp.data.data_source.local.ScannedCardsDao
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.LocationEntity
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardEntity

@Database(
    entities = [ScannedCardEntity::class, LocationEntity::class,],
    version = 1,
    exportSchema = false
)
abstract class WalletLessDatabase : RoomDatabase() {
    abstract fun loyaltyCardsDao(): ScannedCardsDao

}