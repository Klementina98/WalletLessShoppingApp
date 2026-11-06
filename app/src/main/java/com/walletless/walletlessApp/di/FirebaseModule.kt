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
const val STORIES_REFERENCE = "stories"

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

    /** Merchant stories: `stories/MKD/{merchantId}/{storyId}`. Read-only for the app. */
    @Singleton
    @Provides
    @Named(STORIES_REFERENCE)
    fun provideStoriesReference(): DatabaseReference {
        return FirebaseDatabase.getInstance().getReference("stories/MKD")
    }
}
