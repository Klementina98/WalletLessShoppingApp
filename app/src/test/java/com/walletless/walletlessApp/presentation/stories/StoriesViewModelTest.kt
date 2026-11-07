package com.walletless.walletlessApp.presentation.stories

import com.walletless.walletlessApp.domain.Location
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.domain.ScannedCardRepository
import com.walletless.walletlessApp.domain.SeenStoriesStore
import com.walletless.walletlessApp.domain.Story
import com.walletless.walletlessApp.domain.StoryRepository
import com.walletless.walletlessApp.domain.UserLocationSource
import com.walletless.walletlessApp.presentation.camera.BarcodeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StoriesViewModelTest {

    private class FakeScannedCardRepository : ScannedCardRepository {
        val cards = MutableStateFlow<List<ScannedCard>>(emptyList())
        override suspend fun saveScannedCard(scannedCard: ScannedCard) {}
        override fun getScannedCards(): Flow<List<ScannedCard>> = cards
        override suspend fun deleteScannedCard(scannedCard: ScannedCard) {}
    }

    private class FakeStoryRepository : StoryRepository {
        val stories = mutableMapOf<String, List<Story>>()
        var failure: Exception? = null
        val requests = mutableListOf<List<String>>()

        override suspend fun getStories(merchantIds: List<String>): Map<String, List<Story>> {
            requests += merchantIds
            failure?.let { throw it }
            return merchantIds.mapNotNull { id -> stories[id]?.let { id to it } }.toMap()
        }
    }

    private class FakeSeenStoriesStore : SeenStoriesStore {
        private val seen = MutableStateFlow<Set<String>>(emptySet())
        override val seenStoryIds: StateFlow<Set<String>> = seen
        var removeExpiredCalls = 0

        override fun markSeen(story: Story) {
            seen.value = seen.value + story.seenKey
        }

        override fun removeExpired(now: Long) {
            removeExpiredCalls++
        }
    }

    private class FakeUserLocationSource : UserLocationSource {
        override val userLocation = MutableStateFlow<Location?>(null)
    }

    private val scannedRepository = FakeScannedCardRepository()
    private val storyRepository = FakeStoryRepository()
    private val seenStore = FakeSeenStoriesStore()
    private val locationSource = FakeUserLocationSource()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() =
        StoriesViewModel(scannedRepository, storyRepository, seenStore, locationSource)

    private fun card(id: String, name: String = id, imageUrl: String = "https://logo/$id", vararg locations: Location) =
        ScannedCard(
            cardId = id,
            name = name,
            imageUrl = imageUrl,
            locations = locations.toList(),
            scannedCode = "123",
            typeOfCode = BarcodeType.QR_CODE
        )

    private fun story(id: String, merchantId: String) = Story(
        id = id,
        merchantId = merchantId,
        imageUrl = "https://cdn/$id.webp",
        startsAt = 0,
        expiresAt = 10_000,
        order = 0
    )

    private fun StoriesViewModel.ids() = rowItems.value.map { it.merchant.merchantId }

    @Test
    fun noCards_noRowAndNoStoryRequest() {
        val viewModel = viewModel()

        assertTrue(viewModel.rowItems.value.isEmpty())
        assertTrue(storyRepository.requests.isEmpty())
    }

    @Test
    fun cardsWithoutImage_areTreatedAsUnknownCards_andNotRequested() {
        scannedRepository.cards.value = listOf(card("unknown", imageUrl = ""), card("m1"))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"))

        val viewModel = viewModel()

        assertEquals(listOf(listOf("m1")), storyRepository.requests)
        assertEquals(listOf("m1"), viewModel.ids())
    }

    @Test
    fun merchantsWithoutActiveStories_areHidden() {
        scannedRepository.cards.value = listOf(card("m1"), card("m2"))
        storyRepository.stories["m2"] = listOf(story("s1", "m2"))

        assertEquals(listOf("m2"), viewModel().ids())
    }

    @Test
    fun rowItemCarriesMerchantDetailsAndItsStories() {
        scannedRepository.cards.value = listOf(card("m1", name = "Shop"))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"), story("s2", "m1"))

        val item = viewModel().rowItems.value.single()

        assertEquals("Shop", item.merchant.name)
        assertEquals("https://logo/m1", item.merchant.logoUrl)
        assertEquals(listOf("s1", "s2"), item.merchant.stories.map { it.id })
        assertTrue(item.hasUnseen)
    }

    @Test
    fun hasUnseen_turnsFalseOnlyWhenEveryStoryWasSeen() {
        scannedRepository.cards.value = listOf(card("m1"))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"), story("s2", "m1"))
        val viewModel = viewModel()

        seenStore.markSeen(story("s1", "m1"))
        assertTrue(viewModel.rowItems.value.single().hasUnseen)

        seenStore.markSeen(story("s2", "m1"))
        assertFalse(viewModel.rowItems.value.single().hasUnseen)
    }

    @Test
    fun startIndex_isTheFirstUnseenStory_andUpdatesAsStoriesAreSeen() {
        scannedRepository.cards.value = listOf(card("m1"))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"), story("s2", "m1"), story("s3", "m1"))
        val viewModel = viewModel()
        assertEquals(0, viewModel.rowItems.value.single().startIndex)

        seenStore.markSeen(story("s1", "m1"))
        assertEquals(1, viewModel.rowItems.value.single().startIndex)

        seenStore.markSeen(story("s2", "m1"))
        assertEquals(2, viewModel.rowItems.value.single().startIndex)
    }

    @Test
    fun startIndex_isZeroWhenEveryStoryWasSeen() {
        scannedRepository.cards.value = listOf(card("m1"))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"), story("s2", "m1"))
        val viewModel = viewModel()

        seenStore.markSeen(story("s1", "m1"))
        seenStore.markSeen(story("s2", "m1"))

        assertEquals(0, viewModel.rowItems.value.single().startIndex)
    }

    @Test
    fun onStorySeen_remembersTheStoryAndClearsTheUnseenRing() {
        scannedRepository.cards.value = listOf(card("m1"))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"))
        val viewModel = viewModel()
        assertTrue(viewModel.rowItems.value.single().hasUnseen)

        viewModel.onStorySeen(story("s1", "m1"))

        assertEquals(setOf("m1/s1"), seenStore.seenStoryIds.value)
        assertFalse(viewModel.rowItems.value.single().hasUnseen)
    }

    @Test
    fun sameStoryIdsUnderDifferentMerchants_areSeenIndependently() {
        scannedRepository.cards.value = listOf(card("m1"), card("m2"), card("m3"))
        for (merchant in listOf("m1", "m2", "m3")) {
            storyRepository.stories[merchant] = listOf(story("-test-1", merchant), story("-test-2", merchant))
        }
        val viewModel = viewModel()

        viewModel.onStorySeen(story("-test-1", "m1"))
        viewModel.onStorySeen(story("-test-2", "m1"))

        val byMerchant = viewModel.rowItems.value.associateBy { it.merchant.merchantId }
        assertFalse(byMerchant.getValue("m1").hasUnseen)
        assertTrue(byMerchant.getValue("m2").hasUnseen)
        assertTrue(byMerchant.getValue("m3").hasUnseen)
        assertEquals(0, byMerchant.getValue("m2").startIndex)
        assertEquals(0, byMerchant.getValue("m3").startIndex)
    }

    @Test
    fun unseenMerchantsComeBeforeSeenOnes_evenWhenFarther() {
        locationSource.userLocation.value = Location(0.0, 0.0)
        scannedRepository.cards.value = listOf(
            card("near", locations = arrayOf(Location(0.1, 0.1))),
            card("far", locations = arrayOf(Location(10.0, 10.0)))
        )
        storyRepository.stories["near"] = listOf(story("n1", "near"))
        storyRepository.stories["far"] = listOf(story("f1", "far"))
        seenStore.markSeen(story("n1", "near"))

        assertEquals(listOf("far", "near"), viewModel().ids())
    }

    @Test
    fun amongEqualSeenState_nearestComesFirst() {
        locationSource.userLocation.value = Location(0.0, 0.0)
        scannedRepository.cards.value = listOf(
            card("far", locations = arrayOf(Location(10.0, 10.0))),
            card("near", locations = arrayOf(Location(0.1, 0.1))),
            card("noLocations")
        )
        listOf("far", "near", "noLocations").forEach { storyRepository.stories[it] = listOf(story("s-$it", it)) }

        assertEquals(listOf("near", "far", "noLocations"), viewModel().ids())
    }

    @Test
    fun withoutUserLocation_merchantsAreOrderedByName() {
        scannedRepository.cards.value = listOf(
            card("1", name = "banana"),
            card("2", name = "Apple"),
            card("3", name = "cherry")
        )
        listOf("1", "2", "3").forEach { storyRepository.stories[it] = listOf(story("s$it", it)) }

        assertEquals(listOf("2", "1", "3"), viewModel().ids())
    }

    @Test
    fun locationChange_reordersWithoutLoadingStoriesAgain() {
        scannedRepository.cards.value = listOf(
            card("west", locations = arrayOf(Location(0.0, -10.0))),
            card("east", locations = arrayOf(Location(0.0, 10.0)))
        )
        listOf("west", "east").forEach { storyRepository.stories[it] = listOf(story("s-$it", it)) }
        val viewModel = viewModel()

        locationSource.userLocation.value = Location(0.0, -9.0)
        assertEquals(listOf("west", "east"), viewModel.ids())
        locationSource.userLocation.value = Location(0.0, 9.0)
        assertEquals(listOf("east", "west"), viewModel.ids())

        assertEquals(1, storyRepository.requests.size)
    }

    @Test
    fun scanningAnotherMerchant_loadsItsStories_andRemovingOneHidesItAtOnce() {
        scannedRepository.cards.value = listOf(card("m1"))
        listOf("m1", "m2").forEach { storyRepository.stories[it] = listOf(story("s-$it", it)) }
        val viewModel = viewModel()
        assertEquals(listOf("m1"), viewModel.ids())

        scannedRepository.cards.value = listOf(card("m1"), card("m2"))
        assertEquals(setOf("m1", "m2"), viewModel.ids().toSet())

        scannedRepository.cards.value = listOf(card("m2"))
        assertEquals(listOf("m2"), viewModel.ids())
    }

    @Test
    fun changingOnlyTheLocationOfACard_doesNotReloadStories() {
        scannedRepository.cards.value = listOf(card("m1", locations = arrayOf(Location(1.0, 1.0))))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"))
        viewModel()

        scannedRepository.cards.value = listOf(card("m1", locations = arrayOf(Location(2.0, 2.0))))

        assertEquals(1, storyRepository.requests.size)
    }

    @Test
    fun loadFailure_leavesTheRowEmpty_andRefreshRecovers() {
        scannedRepository.cards.value = listOf(card("m1"))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"))
        storyRepository.failure = IllegalStateException("offline")
        val viewModel = viewModel()
        assertTrue(viewModel.rowItems.value.isEmpty())

        storyRepository.failure = null
        viewModel.refresh()

        assertEquals(listOf("m1"), viewModel.ids())
    }

    @Test
    fun refresh_loadsStoriesAgain() {
        scannedRepository.cards.value = listOf(card("m1"))
        storyRepository.stories["m1"] = listOf(story("s1", "m1"))
        val viewModel = viewModel()

        viewModel.refresh()

        assertEquals(2, storyRepository.requests.size)
    }

    @Test
    fun expiredSeenEntries_areCleanedUpAfterEachLoad() {
        scannedRepository.cards.value = listOf(card("m1"))
        val viewModel = viewModel()
        val afterFirstLoad = seenStore.removeExpiredCalls

        viewModel.refresh()

        assertTrue(afterFirstLoad >= 1)
        assertEquals(afterFirstLoad + 1, seenStore.removeExpiredCalls)
    }
}
