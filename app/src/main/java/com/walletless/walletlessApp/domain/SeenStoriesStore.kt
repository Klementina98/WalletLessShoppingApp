package com.walletless.walletlessApp.domain

import kotlinx.coroutines.flow.StateFlow

/** Remembers, on this device only, which stories the user has already watched. */
interface SeenStoriesStore {
    /** Ids of the stories the user has seen. */
    val seenStoryIds: StateFlow<Set<String>>

    fun markSeen(story: Story)

    /** Forgets stories that expired at or before [now], so the stored list stays small. */
    fun removeExpired(now: Long)
}
