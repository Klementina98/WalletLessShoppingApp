package com.walletless.walletlessApp.di

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

const val CATALOGUE_REFERENCE = "catalogue"
const val STORY_COLLECTIONS_REFERENCE = "storyCollections"

@InstallIn(SingletonComponent::class)
@Module
object FirebaseModule {

    /** Merchant catalogue: `MKD/{merchantId}`. */
    @Singleton
    @Provides
    @Named(CATALOGUE_REFERENCE)
    fun provideCatalogueReference(): DatabaseReference {
        return FirebaseDatabase.getInstance().getReference("MKD")
    }

    /**
     * Stories published with the WalletLessMerchant app: `storyCollections/{merchantUid}/stories/{storyId}`.
     * Read-only for this app.
     */
    @Singleton
    @Provides
    @Named(STORY_COLLECTIONS_REFERENCE)
    fun provideStoryCollectionsReference(): DatabaseReference {
        return FirebaseDatabase.getInstance().getReference("storyCollections")
    }
}
