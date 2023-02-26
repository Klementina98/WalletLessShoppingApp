package com.example.walletless.di

import com.example.walletless.data.data_source.local.loyaltyCard.LoyaltyCardLocalDataSource
import com.example.walletless.data.data_source.local.loyaltyCard.LoyaltyCardLocalDataSourceImpl
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSource
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSourceImpl
import com.example.walletless.data.repository.LoyaltyCardRepositoryImpl
import com.example.walletless.data.repository.ScannedLoyaltyCardRepositoryImpl
import com.example.walletless.domain.LoyaltyCardRepository
import com.example.walletless.domain.ScannedLoyaltyCardRepository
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
    fun provideLoyaltyCardsRepository() : LoyaltyCardRepository{
        return LoyaltyCardRepositoryImpl()
    }

    @Provides
    @Singleton
    fun provideScannedLoyaltyCardsRepository() : ScannedLoyaltyCardRepository{
        return ScannedLoyaltyCardRepositoryImpl()
    }

    @Provides
    @Singleton
    fun provideLoyaltyCardsRemoteDataSource(
        fireStore: FirebaseFirestore
    ) : LoyaltyCardRemoteDataSource{
        return LoyaltyCardRemoteDataSourceImpl(fireStore = fireStore)
    }

    @Provides
    @Singleton
    fun provideLoyaltyCardsLocalDataSource() : LoyaltyCardLocalDataSource{
        return LoyaltyCardLocalDataSourceImpl()
    }

}