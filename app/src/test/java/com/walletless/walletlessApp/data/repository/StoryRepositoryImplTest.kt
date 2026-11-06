package com.walletless.walletlessApp.data.repository

import com.walletless.walletlessApp.data.data_source.remote.story.StoryDTO
import com.walletless.walletlessApp.data.data_source.remote.story.StoryRemoteDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class StoryRepositoryImplTest {

    private class FakeRemote : StoryRemoteDataSource {
        val data = mutableMapOf<String, List<Pair<String, StoryDTO>>>()
        val failing = mutableSetOf<String>()
        var cancelOnRead = false
        val calls = mutableListOf<String>()
        var readDelayMillis = 0L
        var concurrent = 0
        var maxConcurrent = 0

        override suspend fun getStories(merchantId: String): List<Pair<String, StoryDTO>> {
            calls += merchantId
            concurrent++
            maxConcurrent = maxOf(maxConcurrent, concurrent)
            try {
                if (readDelayMillis > 0) delay(readDelayMillis)
                if (cancelOnRead) throw CancellationException("cancelled")
                if (merchantId in failing) throw IllegalStateException("network")
                return data[merchantId].orEmpty()
            } finally {
                concurrent--
            }
        }
    }

    private var now = 1_000L
    private val remote = FakeRemote()

    private fun repository(
        ttl: Long = 60_000L,
        cap: Int = 10,
        parallel: Int = 4
    ) = StoryRepositoryImpl(remote, { now }, ttl, cap, parallel)

    private fun story(
        imageUrl: String = "https://cdn.example.com/a.webp",
        startsAt: Long = 0L,
        expiresAt: Long = 10_000L,
        order: Int = 0
    ) = StoryDTO(imageUrl, startsAt, expiresAt, order, null)

    private fun ids(result: Map<String, List<*>>, merchant: String) =
        (result[merchant] ?: emptyList<Any>()).map { (it as com.walletless.walletlessApp.domain.Story).id }

    @Test
    fun emptyInput_returnsEmptyAndDoesNotReadAnything() = runTest {
        assertTrue(repository().getStories(emptyList()).isEmpty())
        assertTrue(repository().getStories(listOf("", "  ")).isEmpty())
        assertTrue(remote.calls.isEmpty())
    }

    @Test
    fun returnsActiveStoriesAndOmitsMerchantsWithoutAny() = runTest {
        remote.data["m1"] = listOf("s1" to story())
        // m2 has nothing

        val result = repository().getStories(listOf("m1", "m2"))

        assertEquals(setOf("m1"), result.keys)
        assertEquals(listOf("s1"), ids(result, "m1"))
    }

    @Test
    fun notStartedAndExpiredStoriesAreHidden() = runTest {
        remote.data["m1"] = listOf(
            "future" to story(startsAt = now + 1, expiresAt = now + 100),
            "expired" to story(startsAt = 0, expiresAt = now),
            "live" to story(startsAt = now, expiresAt = now + 1)
        )

        val result = repository().getStories(listOf("m1"))

        assertEquals(listOf("live"), ids(result, "m1"))
    }

    @Test
    fun merchantWithOnlyInactiveStories_isOmitted() = runTest {
        remote.data["m1"] = listOf("expired" to story(startsAt = 0, expiresAt = 500))

        assertTrue(repository().getStories(listOf("m1")).isEmpty())
    }

    @Test
    fun storiesAreOrderedByOrderThenStartThenId() = runTest {
        remote.data["m1"] = listOf(
            "c" to story(order = 2),
            "b" to story(order = 1, startsAt = 5),
            "a" to story(order = 1, startsAt = 5),
            "first" to story(order = 1, startsAt = 1)
        )

        val result = repository().getStories(listOf("m1"))

        assertEquals(listOf("first", "a", "b", "c"), ids(result, "m1"))
    }

    @Test
    fun storiesPerMerchantAreCapped() = runTest {
        remote.data["m1"] = (1..5).map { "s$it" to story(order = it) }

        val result = repository(cap = 3).getStories(listOf("m1"))

        assertEquals(listOf("s1", "s2", "s3"), ids(result, "m1"))
    }

    @Test
    fun invalidRecordsAreDropped() = runTest {
        remote.data["m1"] = listOf(
            "http" to story(imageUrl = "http://cdn.example.com/a.webp"),
            "badWindow" to story(startsAt = 500, expiresAt = 500),
            "ok" to story()
        )

        val result = repository().getStories(listOf("m1"))

        assertEquals(listOf("ok"), ids(result, "m1"))
    }

    @Test
    fun oneFailingMerchantDoesNotAffectTheOthers() = runTest {
        remote.data["good"] = listOf("s1" to story())
        remote.failing += "bad"

        val result = repository().getStories(listOf("bad", "good"))

        assertEquals(setOf("good"), result.keys)
    }

    @Test
    fun failedReadIsNotCached_soTheNextCallRetries() = runTest {
        val repository = repository()
        remote.failing += "m1"
        assertTrue(repository.getStories(listOf("m1")).isEmpty())

        remote.failing.clear()
        remote.data["m1"] = listOf("s1" to story())
        val result = repository.getStories(listOf("m1"))

        assertEquals(listOf("s1"), ids(result, "m1"))
        assertEquals(2, remote.calls.size)
    }

    @Test
    fun staleStoriesAreUsedWhenARefreshFails() = runTest {
        val repository = repository(ttl = 1_000L)
        remote.data["m1"] = listOf("s1" to story())
        assertEquals(listOf("s1"), ids(repository.getStories(listOf("m1")), "m1"))

        now += 2_000L // cache is now stale
        remote.failing += "m1"
        val result = repository.getStories(listOf("m1"))

        assertEquals(listOf("s1"), ids(result, "m1"))
    }

    @Test
    fun freshCacheIsUsed_andRefetchedAfterTheTtl() = runTest {
        val repository = repository(ttl = 1_000L)
        remote.data["m1"] = listOf("s1" to story())

        repository.getStories(listOf("m1"))
        now += 999L
        repository.getStories(listOf("m1"))
        assertEquals(1, remote.calls.size)

        now += 1L // exactly the ttl
        repository.getStories(listOf("m1"))
        assertEquals(2, remote.calls.size)
    }

    @Test
    fun cachedStoriesStillExpire() = runTest {
        val repository = repository(ttl = 60_000L)
        remote.data["m1"] = listOf("s1" to story(expiresAt = now + 500))
        assertEquals(listOf("s1"), ids(repository.getStories(listOf("m1")), "m1"))

        now += 600L // still cached, but the story has expired
        val result = repository.getStories(listOf("m1"))

        assertEquals(1, remote.calls.size)
        assertTrue(result.isEmpty())
    }

    @Test
    fun duplicateMerchantIdsAreReadOnce() = runTest {
        remote.data["m1"] = listOf("s1" to story())

        repository().getStories(listOf("m1", "m1", "m1"))

        assertEquals(listOf("m1"), remote.calls)
    }

    @Test
    fun parallelReadsAreLimited() = runTest {
        remote.readDelayMillis = 100L
        (1..6).forEach { remote.data["m$it"] = listOf("s" to story()) }

        repository(parallel = 2).getStories((1..6).map { "m$it" })

        assertEquals(2, remote.maxConcurrent)
        assertEquals(6, remote.calls.size)
    }

    @Test
    fun cancellationIsNotSwallowed() = runTest {
        remote.cancelOnRead = true

        try {
            repository().getStories(listOf("m1"))
            fail("expected CancellationException")
        } catch (e: CancellationException) {
            // expected
        }
    }
}
