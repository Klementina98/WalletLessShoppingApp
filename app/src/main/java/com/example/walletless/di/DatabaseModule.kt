package com.example.walletless.di

import android.content.Context
import androidx.room.Room
import com.example.walletless.data.data_source.local.LoyaltyCardsDao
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
    fun provideLoyaltyCardsDao(walletLessDatabase: WalletLessDatabase) : LoyaltyCardsDao =
        walletLessDatabase.loyaltyCardsDao()


    @Singleton
    @Provides
    fun provideAppDatabase (context: Context): WalletLessDatabase
        = Room.databaseBuilder(
        context,
        WalletLessDatabase::class.java,
        "wallet_less_db")
        .fallbackToDestructiveMigration()
        .build()

}