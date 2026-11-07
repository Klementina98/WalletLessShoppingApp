package com.walletless.walletlessApp.di

import android.content.Context
import com.walletless.walletlessApp.data.data_source.local.story.SharedPreferencesSeenStoriesStore
import com.walletless.walletlessApp.domain.SeenStoriesStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object StoriesModule {

    @Provides
    @Singleton
    fun provideSeenStoriesStore(context: Context): SeenStoriesStore {
        return SharedPreferencesSeenStoriesStore(context)
    }
}
