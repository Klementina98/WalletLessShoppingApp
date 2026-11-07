package com.walletless.walletlessApp.presentation.stories

import com.walletless.walletlessApp.domain.Story
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StoryNavigationTest {

    private fun story(id: String) = Story(
        id = id,
        merchantId = "m1",
        imageUrl = "https://cdn/$id.webp",
        startsAt = 0,
        expiresAt = 10_000,
        order = 0
    )

    @Test
    fun tapOnTheLeftThird_goesBack() {
        assertEquals(StoryTap.PREVIOUS, tapTarget(x = 0f, width = 300f))
        assertEquals(StoryTap.PREVIOUS, tapTarget(x = 99f, width = 300f))
    }

    @Test
    fun tapOnTheRest_goesForward() {
        assertEquals(StoryTap.NEXT, tapTarget(x = 100f, width = 300f))
        assertEquals(StoryTap.NEXT, tapTarget(x = 299f, width = 300f))
    }

    @Test
    fun next_movesForwardAndEndsAfterTheLastStory() {
        assertEquals(1, indexAfterNext(current = 0, count = 3))
        assertEquals(2, indexAfterNext(current = 1, count = 3))
        assertNull(indexAfterNext(current = 2, count = 3))
    }

    @Test
    fun next_onASingleStory_ends() {
        assertNull(indexAfterNext(current = 0, count = 1))
    }

    @Test
    fun previous_movesBackAndRestartsTheFirstStory() {
        assertEquals(1, indexAfterPrevious(2))
        assertEquals(0, indexAfterPrevious(1))
        assertEquals(0, indexAfterPrevious(0))
    }

    @Test
    fun firstUnseenIndex_isTheFirstStoryNotSeen() {
        val stories = listOf(story("s1"), story("s2"), story("s3"))

        assertEquals(0, firstUnseenIndex(stories, emptySet()))
        assertEquals(1, firstUnseenIndex(stories, setOf("m1/s1")))
        assertEquals(2, firstUnseenIndex(stories, setOf("m1/s1", "m1/s2")))
    }

    @Test
    fun firstUnseenIndex_skipsOnlyTheLeadingSeenStories() {
        val stories = listOf(story("s1"), story("s2"), story("s3"))

        assertEquals(0, firstUnseenIndex(stories, setOf("m1/s2", "m1/s3")))
    }

    @Test
    fun firstUnseenIndex_startsOverWhenEverythingWasSeen() {
        val stories = listOf(story("s1"), story("s2"))

        assertEquals(0, firstUnseenIndex(stories, setOf("m1/s1", "m1/s2")))
    }

    @Test
    fun firstUnseenIndex_isZeroForNoStories() {
        assertEquals(0, firstUnseenIndex(emptyList(), emptySet()))
    }
}
