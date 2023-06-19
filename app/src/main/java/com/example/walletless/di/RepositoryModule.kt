package com.example.walletless.di

import android.net.ConnectivityManager
import com.example.walletless.data.data_source.local.ScannedCardsDao
import com.example.walletless.data.data_source.local.loyaltyCard.LoyaltyCardLocalDataSource
import com.example.walletless.data.data_source.local.loyaltyCard.LoyaltyCardLocalDataSourceImpl
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSource
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSourceImpl
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSource
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSourceImpl
import com.example.walletless.data.repository.LoyaltyCardRepositoryImpl
import com.example.walletless.data.repository.ScannedCardRepositoryImpl
import com.example.walletless.domain.LoyaltyCardRepository
import com.example.walletless.domain.ScannedCardRepository
import com.google.firebase.database.DatabaseReference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object RepositoryModule {
    @Provides
    @Singleton
    fun provideScannedLoyaltyCardLocalDataSource(scannedCardsDao: ScannedCardsDao): ScannedCardLocalDataSource {
        return ScannedCardLocalDataSourceImpl(scannedCardsDao)
    }

    @Provides
    @Singleton
    fun provideLoyaltyCardsRepository(
        loyaltyCardRemoteDataSource: LoyaltyCardRemoteDataSource
    ) : LoyaltyCardRepository{
        return LoyaltyCardRepositoryImpl(loyaltyCardRemoteDataSource)
    }

    @Provides
    @Singleton
    fun provideScannedLoyaltyCardsRepository(localDataSource: ScannedCardLocalDataSource) : ScannedCardRepository{
        return ScannedCardRepositoryImpl(localDataSource)
    }

    @Provides
    @Singleton
    fun provideLoyaltyCardsRemoteDataSource(
        firebaseDB: DatabaseReference
    ) : LoyaltyCardRemoteDataSource{
        return LoyaltyCardRemoteDataSourceImpl(firebaseDB = firebaseDB)
    }

    @Provides
    @Singleton
    fun provideLoyaltyCardsLocalDataSource() : LoyaltyCardLocalDataSource{
        return LoyaltyCardLocalDataSourceImpl()
    }
}