package com.walletless.walletlessApp.data.data_source.remote.story

interface StoryRemoteDataSource {
    /**
     * One-shot read of all story records of a merchant as (storyId, record) pairs.
     * Empty when the merchant has none. Records that cannot be parsed are skipped.
     */
    suspend fun getStories(merchantId: String): List<Pair<String, StoryDTO>>
}
