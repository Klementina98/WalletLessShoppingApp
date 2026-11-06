package com.walletless.walletlessApp.domain

interface StoryRepository {
    /**
     * Returns the currently active stories (started and not expired) for each merchant, ordered
     * for display. Merchants without active stories are omitted. A merchant whose stories cannot
     * be loaded is treated as having none; it never fails the whole call.
     */
    suspend fun getStories(merchantIds: List<String>): Map<String, List<Story>>
}
