package com.walletless.walletlessApp.di

import android.content.Context
import androidx.room.Room
import com.walletless.walletlessApp.data.data_source.local.ScannedCardLocationsCleanup
import com.walletless.walletlessApp.data.data_source.local.ScannedCardsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class DatabaseModule{

    @Singleton
    @Provides
    fun provideLoyaltyCardsDao(walletLessDatabase: WalletLessDatabase) : ScannedCardsDao =
        walletLessDatabase.loyaltyCardsDao()


    @Singleton
    @Provides
    fun provideAppDatabase (context: Context): WalletLessDatabase
        = Room.databaseBuilder(
        context,
        WalletLessDatabase::class.java,
        "wallet_less_db")
        .fallbackToDestructiveMigration()
        // Repairs orphaned and duplicated locations left by older app versions.
        .addCallback(ScannedCardLocationsCleanup)
        .build()

}