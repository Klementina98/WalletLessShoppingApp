package com.walletless.walletlessApp.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.walletless.walletlessApp.data.data_source.local.story.SharedPreferencesSeenStoriesStore
import com.walletless.walletlessApp.domain.Story
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesSeenStoriesStoreInstrumentedTest {

    private val name = "seen_stories_test_prefs"
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun store() = SharedPreferencesSeenStoriesStore(context, name)

    private fun story(id: String, expiresAt: Long = 1_000L, merchantId: String = "m1") = Story(
        id = id,
        merchantId = merchantId,
        imageUrl = "https://cdn/$id.webp",
        startsAt = 0,
        expiresAt = expiresAt,
        order = 0
    )

    @Test
    fun startsEmpty() {
        assertTrue(store().seenStoryIds.value.isEmpty())
    }

    @Test
    fun markedStoriesArePublishedAndSurviveANewInstance() {
        val first = store()
        first.markSeen(story("a"))
        first.markSeen(story("b"))
        assertEquals(setOf("m1/a", "m1/b"), first.seenStoryIds.value)

        assertEquals(setOf("m1/a", "m1/b"), store().seenStoryIds.value)
    }

    @Test
    fun markingTheSameStoryTwice_keepsOneEntry() {
        val store = store()
        store.markSeen(story("a"))
        store.markSeen(story("a"))

        assertEquals(setOf("m1/a"), store.seenStoryIds.value)
        assertEquals(setOf("m1/a"), store().seenStoryIds.value)
    }

    @Test
    fun storyIdsContainingColons_areKeptIntact() {
        val store = store()
        store.markSeen(story("weird:id:1"))

        assertEquals(setOf("m1/weird:id:1"), store().seenStoryIds.value)
    }

    @Test
    fun removeExpired_dropsOnlyStoriesThatExpiredAtOrBeforeNow() {
        val store = store()
        store.markSeen(story("old", expiresAt = 500))
        store.markSeen(story("edge", expiresAt = 1_000))
        store.markSeen(story("live", expiresAt = 2_000))

        store.removeExpired(now = 1_000)

        assertEquals(setOf("m1/live"), store.seenStoryIds.value)
        assertEquals(setOf("m1/live"), store().seenStoryIds.value)
    }

    @Test
    fun malformedStoredEntries_areIgnored() {
        context.getSharedPreferences(name, Context.MODE_PRIVATE).edit()
            .putStringSet("seen_stories", setOf("garbage", "abc:x", "1000:", ":noExpiry", "5000:good"))
            .commit()

        assertEquals(setOf("good"), store().seenStoryIds.value)
    }

    @Test
    fun sameStoryIdOfDifferentMerchants_areStoredSeparately() {
        val store = store()
        store.markSeen(story("-test-1", merchantId = "m1"))

        assertEquals(setOf("m1/-test-1"), store.seenStoryIds.value)
        assertEquals(setOf("m1/-test-1"), store().seenStoryIds.value)
    }
}
