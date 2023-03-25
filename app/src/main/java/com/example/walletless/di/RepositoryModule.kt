package com.example.walletless.di

import com.example.walletless.data.data_source.local.LoyaltyCardsDao
import com.example.walletless.data.data_source.local.loyaltyCard.LoyaltyCardLocalDataSource
import com.example.walletless.data.data_source.local.loyaltyCard.LoyaltyCardLocalDataSourceImpl
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedLoyaltyCardLocalDataSource
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedLoyaltyCardLocalDataSourceImpl
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSource
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSourceImpl
import com.example.walletless.data.repository.LoyaltyCardRepositoryImpl
import com.example.walletless.data.repository.ScannedLoyaltyCardRepositoryImpl
import com.example.walletless.domain.LoyaltyCardRepository
import com.example.walletless.domain.ScannedLoyaltyCardRepository
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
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
    fun provideScannedLoyaltyCardLocalDataSource(loyaltyCardsDao: LoyaltyCardsDao): ScannedLoyaltyCardLocalDataSource {
        return ScannedLoyaltyCardLocalDataSourceImpl(loyaltyCardsDao)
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
    fun provideScannedLoyaltyCardsRepository(localDataSource: ScannedLoyaltyCardLocalDataSource) : ScannedLoyaltyCardRepository{
        return ScannedLoyaltyCardRepositoryImpl(localDataSource)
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