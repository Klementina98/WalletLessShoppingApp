package com.walletless.walletlessApp.presentation.stories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.walletless.walletlessApp.domain.MerchantStories
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.domain.ScannedCardRepository
import com.walletless.walletlessApp.domain.SeenStoriesStore
import com.walletless.walletlessApp.domain.Story
import com.walletless.walletlessApp.domain.StoryRepository
import com.walletless.walletlessApp.domain.UserLocationSource
import com.walletless.walletlessApp.domain.distanceInKm
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** One circle in the stories line: a merchant with its active stories. */
data class StoryRowItem(
    val merchant: MerchantStories,
    val hasUnseen: Boolean,
    /** Where the viewer starts: the first story not seen yet, or 0 when all were seen. */
    val startIndex: Int = 0
)

@HiltViewModel
class StoriesViewModel @Inject constructor(
    scannedCardRepository: ScannedCardRepository,
    private val storyRepository: StoryRepository,
    private val seenStoriesStore: SeenStoriesStore,
    userLocationSource: UserLocationSource
) : ViewModel() {

    private val refreshRequests = MutableStateFlow(0)

    // Only cards added from the merchant catalogue have stories. Cards added with the
    // unknown-card flow are saved without an image, so they are left out.
    private val merchantCards: Flow<List<ScannedCard>> = scannedCardRepository.getScannedCards()
        .map { cards -> cards.filter { it.imageUrl.isNotBlank() } }
        .distinctUntilChanged()

    // Stories are loaded again only when the set of merchants changes or on refresh(), not when
    // the user's location or the seen state change.
    private val storiesByMerchant: Flow<Map<String, List<Story>>> = combine(
        merchantCards.map { cards -> cards.map { it.cardId }.toSet() }.distinctUntilChanged(),
        refreshRequests
    ) { merchantIds, _ -> merchantIds }
        .map { merchantIds -> loadStories(merchantIds) }

    val rowItems: StateFlow<List<StoryRowItem>> = combine(
        merchantCards,
        storiesByMerchant,
        seenStoriesStore.seenStoryIds,
        userLocationSource.userLocation
    ) { cards, stories, seen, location ->
        buildRowItems(cards, stories, seen, location?.latitude, location?.longitude)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Loads stories again (served from the repository cache while it is fresh). */
    fun refresh() {
        refreshRequests.value += 1
    }

    /** Called by the viewer when a story is shown; remembered on this device only. */
    fun onStorySeen(story: Story) {
        seenStoriesStore.markSeen(story)
    }

    private suspend fun loadStories(merchantIds: Set<String>): Map<String, List<Story>> {
        if (merchantIds.isEmpty()) return emptyMap()
        val stories = try {
            storyRepository.getStories(merchantIds.toList())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyMap() // a failure must never affect the rest of the dashboard
        }
        seenStoriesStore.removeExpired(System.currentTimeMillis())
        return stories
    }

    private fun buildRowItems(
        cards: List<ScannedCard>,
        stories: Map<String, List<Story>>,
        seen: Set<String>,
        userLatitude: Double?,
        userLongitude: Double?
    ): List<StoryRowItem> {
        return cards
            .mapNotNull { card ->
                val active = stories[card.cardId]?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val item = StoryRowItem(
                    merchant = MerchantStories(card.cardId, card.name, card.imageUrl, active),
                    hasUnseen = active.any { it.seenKey !in seen },
                    startIndex = firstUnseenIndex(active, seen)
                )
                item to distanceTo(card, userLatitude, userLongitude)
            }
            // unseen first, then the nearest store, then by name
            .sortedWith(
                compareByDescending<Pair<StoryRowItem, Double>> { it.first.hasUnseen }
                    .thenBy { it.second }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.first.merchant.name }
            )
            .map { it.first }
    }

    /** Distance to the nearest store; equal for everyone while the user's location is unknown. */
    private fun distanceTo(card: ScannedCard, latitude: Double?, longitude: Double?): Double {
        if (latitude == null || longitude == null) return 0.0
        return card.locations
            .minOfOrNull { distanceInKm(latitude, longitude, it.latitude, it.longitude) }
            ?: Double.MAX_VALUE
    }
}
