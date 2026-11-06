package com.walletless.walletlessApp.presentation.scannedLoyaltyCard

import com.walletless.walletlessApp.domain.Location
import com.walletless.walletlessApp.domain.LoyaltyCard
import com.walletless.walletlessApp.domain.LoyaltyCardRepository
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.domain.ScannedCardRepository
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScannedCardViewModelTest {

    private class FakeScannedCardRepository : ScannedCardRepository {
        val cards = MutableStateFlow<List<ScannedCard>>(emptyList())

        override suspend fun saveScannedCard(scannedCard: ScannedCard) {
            cards.value = cards.value + scannedCard
        }

        override fun getScannedCards(): Flow<List<ScannedCard>> = cards

        override suspend fun deleteScannedCard(scannedCard: ScannedCard) {
            cards.value = cards.value.filterNot { it.cardId == scannedCard.cardId }
        }
    }

    private class FakeLoyaltyCardRepository(
        private val cards: Map<String, LoyaltyCard> = emptyMap(),
        private val error: Exception? = null
    ) : LoyaltyCardRepository {
        override fun getCards(): Flow<List<LoyaltyCard>> = MutableStateFlow(cards.values.toList())

        override suspend fun getLoyaltyCardById(cardId: String): LoyaltyCard? {
            error?.let { throw it }
            return cards[cardId]
        }
    }

    private class FakeUserLocationSource : UserLocationSource {
        override val userLocation = MutableStateFlow<Location?>(null)
    }

    private val scannedRepository = FakeScannedCardRepository()
    private val locationSource = FakeUserLocationSource()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(loyaltyRepository: LoyaltyCardRepository = FakeLoyaltyCardRepository()) =
        ScannedCardViewModel(scannedRepository, loyaltyRepository, locationSource)

    private fun scannedCard(id: String, vararg locations: Location) = ScannedCard(
        cardId = id,
        name = id,
        imageUrl = "",
        locations = locations.toList(),
        scannedCode = "123",
        typeOfCode = BarcodeType.QR_CODE
    )

    private fun ScannedCardViewModel.cardIds(): List<String> =
        (scannedCardState.value as ScannedCardState.Success).scannedCards.map { it.cardId }

    @Test
    fun noSavedCards_stateIsEmpty() {
        assertEquals(ScannedCardState.Empty, viewModel().scannedCardState.value)
    }

    @Test
    fun withoutUserLocation_cardsKeepSavedOrder() {
        scannedRepository.cards.value = listOf(
            scannedCard("far", Location(10.0, 10.0)),
            scannedCard("near", Location(0.1, 0.1))
        )

        assertEquals(listOf("far", "near"), viewModel().cardIds())
    }

    @Test
    fun whenUserLocationArrives_cardsAreResortedNearestFirst() {
        scannedRepository.cards.value = listOf(
            scannedCard("far", Location(10.0, 10.0)),
            scannedCard("near", Location(0.1, 0.1))
        )
        val viewModel = viewModel()

        locationSource.userLocation.value = Location(0.0, 0.0)

        assertEquals(listOf("near", "far"), viewModel.cardIds())
    }

    @Test
    fun whenUserMoves_orderFollowsTheNewLocation() {
        scannedRepository.cards.value = listOf(
            scannedCard("west", Location(0.0, -10.0)),
            scannedCard("east", Location(0.0, 10.0))
        )
        val viewModel = viewModel()

        locationSource.userLocation.value = Location(0.0, -9.0)
        assertEquals(listOf("west", "east"), viewModel.cardIds())

        locationSource.userLocation.value = Location(0.0, 9.0)
        assertEquals(listOf("east", "west"), viewModel.cardIds())
    }

    @Test
    fun cardsSavedAfterLocationIsKnown_areSortedToo() {
        val viewModel = viewModel()
        locationSource.userLocation.value = Location(0.0, 0.0)

        scannedRepository.cards.value = listOf(
            scannedCard("far", Location(10.0, 10.0)),
            scannedCard("near", Location(0.1, 0.1))
        )

        assertEquals(listOf("near", "far"), viewModel.cardIds())
    }

    @Test
    fun manyLocationUpdates_doNotStackCollectorsOnTheCardsFlow() {
        scannedRepository.cards.value = listOf(scannedCard("a", Location(1.0, 1.0)))
        viewModel()

        repeat(20) { locationSource.userLocation.value = Location(it.toDouble(), 0.0) }

        assertEquals(1, scannedRepository.cards.subscriptionCount.value)
    }

    @Test
    fun deletingTheLastCard_stateBecomesEmpty() {
        val card = scannedCard("a", Location(1.0, 1.0))
        scannedRepository.cards.value = listOf(card)
        val viewModel = viewModel()

        viewModel.deleteScannedCard(card)

        assertEquals(ScannedCardState.Empty, viewModel.scannedCardState.value)
    }

    @Test
    fun saveScannedCard_usesDetailsOfTheRemoteCard() {
        val remote = LoyaltyCard(
            id = "m1",
            name = "Merchant",
            imageUrl = "http://img",
            locations = listOf(Location(1.0, 2.0)),
            websiteURL = ""
        )
        val viewModel = viewModel(FakeLoyaltyCardRepository(mapOf("m1" to remote)))

        viewModel.saveScannedCard("m1", "code-1", BarcodeType.QR_CODE)

        val saved = scannedRepository.cards.value.single()
        assertEquals("m1", saved.cardId)
        assertEquals("Merchant", saved.name)
        assertEquals("http://img", saved.imageUrl)
        assertEquals(listOf(Location(1.0, 2.0)), saved.locations)
        assertEquals("code-1", saved.scannedCode)
    }

    @Test
    fun saveScannedCard_unknownRemoteCard_savesNothingAndDoesNotCrash() {
        viewModel().saveScannedCard("missing", "code", BarcodeType.QR_CODE)

        assertTrue(scannedRepository.cards.value.isEmpty())
    }

    @Test
    fun saveScannedCard_lookupFailure_savesNothingAndDoesNotCrash() {
        val failing = FakeLoyaltyCardRepository(error = IllegalStateException("offline"))

        viewModel(failing).saveScannedCard("m1", "code", BarcodeType.QR_CODE)

        assertTrue(scannedRepository.cards.value.isEmpty())
    }

    @Test
    fun saveUnknownScannedCard_savesCardWithoutLocations() {
        viewModel().saveUnknownScannedCard("My card", "code", BarcodeType.QR_CODE)

        val saved = scannedRepository.cards.value.single()
        assertEquals("My card", saved.name)
        assertTrue(saved.locations.isEmpty())
        assertTrue(saved.cardId.isNotBlank())
    }
}
