package com.example.walletless.di

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.walletless.data.data_source.local.ScannedCardsDao
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.LocationEntity
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardEntity

@Database(
    entities = [ScannedCardEntity::class, LocationEntity::class,],
    version = 1,
    exportSchema = false
)
abstract class WalletLessDatabase : RoomDatabase() {
    abstract fun loyaltyCardsDao(): ScannedCardsDao

}