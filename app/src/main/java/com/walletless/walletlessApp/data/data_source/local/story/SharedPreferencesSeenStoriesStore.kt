package com.walletless.walletlessApp.data.data_source.local.story

import android.content.Context
import com.walletless.walletlessApp.domain.SeenStoriesStore
import com.walletless.walletlessApp.domain.Story
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Keeps the seen stories in SharedPreferences as "expiresAt:seenKey" entries (see [Story.seenKey]). Nothing here is
 * sent anywhere. Room is deliberately not used: a new table would need a schema version bump,
 * and the database is set to wipe itself when the version changes without a migration.
 */
class SharedPreferencesSeenStoriesStore(
    context: Context,
    preferencesName: String = DEFAULT_PREFERENCES_NAME
) : SeenStoriesStore {

    private val preferences = context.applicationContext
        .getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    private val expiryByStoryId = HashMap<String, Long>()

    private val _seenStoryIds = MutableStateFlow<Set<String>>(emptySet())
    override val seenStoryIds: StateFlow<Set<String>> = _seenStoryIds

    init {
        // getStringSet returns a set that must not be modified, so only read from it.
        preferences.getStringSet(KEY_ENTRIES, emptySet()).orEmpty().forEach { entry ->
            val expiresAt = entry.substringBefore(':', "").toLongOrNull()
            val storyId = entry.substringAfter(':', "")
            if (expiresAt != null && storyId.isNotEmpty()) expiryByStoryId[storyId] = expiresAt
        }
        _seenStoryIds.value = expiryByStoryId.keys.toSet()
    }

    @Synchronized
    override fun markSeen(story: Story) {
        if (expiryByStoryId.containsKey(story.seenKey)) return
        expiryByStoryId[story.seenKey] = story.expiresAt
        persistAndPublish()
    }

    @Synchronized
    override fun removeExpired(now: Long) {
        if (expiryByStoryId.values.removeAll { it <= now }) persistAndPublish()
    }

    private fun persistAndPublish() {
        preferences.edit()
            .putStringSet(KEY_ENTRIES, expiryByStoryId.map { (id, expiresAt) -> "$expiresAt:$id" }.toSet())
            .apply()
        _seenStoryIds.value = expiryByStoryId.keys.toSet()
    }

    private companion object {
        const val DEFAULT_PREFERENCES_NAME = "stories_prefs"
        const val KEY_ENTRIES = "seen_stories"
    }
}
