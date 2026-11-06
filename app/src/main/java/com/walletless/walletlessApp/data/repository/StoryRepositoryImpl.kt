package com.walletless.walletlessApp.data.repository

import com.walletless.walletlessApp.data.data_source.remote.story.StoryRemoteDataSource
import com.walletless.walletlessApp.data.data_source.remote.story.toDomainModel
import com.walletless.walletlessApp.domain.Story
import com.walletless.walletlessApp.domain.StoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap

class StoryRepositoryImpl(
    private val remoteDataSource: StoryRemoteDataSource,
    private val clock: () -> Long = System::currentTimeMillis,
    private val cacheTtlMillis: Long = DEFAULT_CACHE_TTL_MILLIS,
    private val maxStoriesPerMerchant: Int = DEFAULT_MAX_STORIES_PER_MERCHANT,
    maxParallelReads: Int = DEFAULT_MAX_PARALLEL_READS
) : StoryRepository {

    private class CacheEntry(val fetchedAt: Long, val stories: List<Story>)

    private val cache = ConcurrentHashMap<String, CacheEntry>()
    private val readPermits = Semaphore(maxParallelReads)

    override suspend fun getStories(merchantIds: List<String>): Map<String, List<Story>> {
        val ids = merchantIds.filter { it.isNotBlank() }.distinct()
        if (ids.isEmpty()) return emptyMap()

        val loaded = coroutineScope {
            ids.map { id ->
                async { id to readPermits.withPermit { loadStories(id) } }
            }.awaitAll()
        }

        val now = clock()
        return loaded.mapNotNull { (id, stories) ->
            val active = stories
                .filter { it.startsAt <= now && now < it.expiresAt }
                .sortedWith(compareBy({ it.order }, { it.startsAt }, { it.id }))
                .take(maxStoriesPerMerchant)
            if (active.isEmpty()) null else id to active
        }.toMap()
    }

    /**
     * All valid stories of a merchant, from the cache while it is fresh. On a failed read the
     * last known stories are used if there are any, and nothing is cached, so the next call
     * tries again. The time window is applied by the caller, so cached stories still expire.
     */
    private suspend fun loadStories(merchantId: String): List<Story> {
        val cached = cache[merchantId]
        if (cached != null && clock() - cached.fetchedAt < cacheTtlMillis) return cached.stories

        return try {
            val stories = remoteDataSource.getStories(merchantId)
                .mapNotNull { (storyId, dto) -> dto.toDomainModel(storyId, merchantId) }
            cache[merchantId] = CacheEntry(clock(), stories)
            stories
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            cached?.stories ?: emptyList()
        }
    }

    private companion object {
        const val DEFAULT_CACHE_TTL_MILLIS = 5 * 60 * 1000L
        const val DEFAULT_MAX_STORIES_PER_MERCHANT = 10
        const val DEFAULT_MAX_PARALLEL_READS = 4
    }
}
