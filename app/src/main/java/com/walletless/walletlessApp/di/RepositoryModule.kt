package com.walletless.walletlessApp.di

import com.walletless.walletlessApp.data.data_source.local.ScannedCardsDao
import com.walletless.walletlessApp.data.data_source.local.loyaltyCard.LoyaltyCardLocalDataSource
import com.walletless.walletlessApp.data.data_source.local.loyaltyCard.LoyaltyCardLocalDataSourceImpl
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSource
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSourceImpl
import com.walletless.walletlessApp.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSource
import com.walletless.walletlessApp.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSourceImpl
import com.walletless.walletlessApp.data.repository.LoyaltyCardRepositoryImpl
import com.walletless.walletlessApp.data.repository.ScannedCardRepositoryImpl
import com.walletless.walletlessApp.domain.LoyaltyCardRepository
import com.walletless.walletlessApp.domain.ScannedCardRepository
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
    ) : LoyaltyCardRepository {
        return LoyaltyCardRepositoryImpl(loyaltyCardRemoteDataSource)
    }

    @Provides
    @Singleton
    fun provideScannedLoyaltyCardsRepository(localDataSource: ScannedCardLocalDataSource) : ScannedCardRepository {
        return ScannedCardRepositoryImpl(localDataSource)
    }

    @Provides
    @Singleton
    fun provideLoyaltyCardsRemoteDataSource(
        firebaseDB: DatabaseReference
    ) : LoyaltyCardRemoteDataSource {
        return LoyaltyCardRemoteDataSourceImpl(firebaseDB = firebaseDB)
    }

    @Provides
    @Singleton
    fun provideLoyaltyCardsLocalDataSource() : LoyaltyCardLocalDataSource {
        return LoyaltyCardLocalDataSourceImpl()
    }
}