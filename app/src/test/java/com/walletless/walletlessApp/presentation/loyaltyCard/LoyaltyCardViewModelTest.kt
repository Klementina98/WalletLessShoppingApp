package com.walletless.walletlessApp.presentation.loyaltyCard

import com.walletless.walletlessApp.domain.Location
import com.walletless.walletlessApp.domain.LoyaltyCard
import com.walletless.walletlessApp.domain.LoyaltyCardRepository
import com.walletless.walletlessApp.domain.NetworkChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoyaltyCardViewModelTest {

    private class FakeNetworkChecker(var connected: Boolean) : NetworkChecker {
        override suspend fun isConnected(): Boolean = connected
    }

    private class FakeLoyaltyCardRepository(
        var cardsFlow: () -> Flow<List<LoyaltyCard>> = { flowOf(emptyList()) }
    ) : LoyaltyCardRepository {
        var getCardsCalls = 0

        override fun getCards(): Flow<List<LoyaltyCard>> {
            getCardsCalls++
            return cardsFlow()
        }

        override suspend fun getLoyaltyCardById(cardId: String): LoyaltyCard? = null
    }

    private val cards = listOf(
        LoyaltyCard(id = "1", name = "A", locations = listOf(Location(1.0, 2.0)), websiteURL = ""),
        LoyaltyCard(id = "2", name = "B", websiteURL = "")
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun online_loadsCardsIntoSuccessState() {
        val repository = FakeLoyaltyCardRepository { flowOf(cards) }

        val viewModel = LoyaltyCardViewModel(repository, FakeNetworkChecker(connected = true))

        assertEquals(LoyaltyCardState.Success(cards), viewModel.loyaltyCardState.value)
    }

    @Test
    fun offline_isErrorAndDoesNotQueryTheRepository() {
        val repository = FakeLoyaltyCardRepository { flowOf(cards) }

        val viewModel = LoyaltyCardViewModel(repository, FakeNetworkChecker(connected = false))

        assertEquals(LoyaltyCardState.Error, viewModel.loyaltyCardState.value)
        assertEquals(0, repository.getCardsCalls)
    }

    @Test
    fun repositoryFailure_isError() {
        val repository = FakeLoyaltyCardRepository {
            flow { throw IllegalStateException("permission denied") }
        }

        val viewModel = LoyaltyCardViewModel(repository, FakeNetworkChecker(connected = true))

        assertEquals(LoyaltyCardState.Error, viewModel.loyaltyCardState.value)
    }

    @Test
    fun refreshAfterGoingOnline_recoversFromError() {
        val network = FakeNetworkChecker(connected = false)
        val repository = FakeLoyaltyCardRepository { flowOf(cards) }
        val viewModel = LoyaltyCardViewModel(repository, network)
        assertEquals(LoyaltyCardState.Error, viewModel.loyaltyCardState.value)

        network.connected = true
        viewModel.refreshLoyaltyCards()

        assertEquals(LoyaltyCardState.Success(cards), viewModel.loyaltyCardState.value)
    }

    @Test
    fun onlyTheFirstEmissionIsUsed() {
        val repository = FakeLoyaltyCardRepository { flowOf(cards, emptyList()) }

        val viewModel = LoyaltyCardViewModel(repository, FakeNetworkChecker(connected = true))

        assertEquals(LoyaltyCardState.Success(cards), viewModel.loyaltyCardState.value)
    }
}
