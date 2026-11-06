package com.walletless.walletlessApp.data.repository

import com.walletless.walletlessApp.data.data_source.remote.loyaltyCard.LocationDTO
import com.walletless.walletlessApp.data.data_source.remote.loyaltyCard.LoyaltyCardDTO
import com.walletless.walletlessApp.data.data_source.remote.loyaltyCard.LoyaltyCardRemoteDataSource
import com.walletless.walletlessApp.domain.Location
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class LoyaltyCardRepositoryImplTest {

    private class FakeRemoteDataSource(
        private val cards: Map<String, LoyaltyCardDTO> = emptyMap(),
        private val error: Exception? = null
    ) : LoyaltyCardRemoteDataSource {
        override fun getLoyaltyCards(): Flow<List<LoyaltyCardDTO>> = emptyFlow()

        override suspend fun getLoyaltyCardById(cardId: String): LoyaltyCardDTO? {
            error?.let { throw it }
            return cards[cardId]
        }
    }

    @Test
    fun getLoyaltyCardById_existingCard_isMappedToDomain() = runBlocking {
        val dto = LoyaltyCardDTO(
            id = "1",
            name = "Shop",
            imageUrl = "http://img",
            locations = listOf(LocationDTO(1.0, 2.0)),
            websiteURL = "http://shop"
        )
        val repository = LoyaltyCardRepositoryImpl(FakeRemoteDataSource(mapOf("1" to dto)))

        val card = repository.getLoyaltyCardById("1")

        assertEquals("Shop", card?.name)
        assertEquals("http://img", card?.imageUrl)
        assertEquals(listOf(Location(1.0, 2.0)), card?.locations)
        assertEquals("http://shop", card?.websiteURL)
    }

    @Test
    fun getLoyaltyCardById_missingCard_returnsNullInsteadOfCrashing() = runBlocking {
        val repository = LoyaltyCardRepositoryImpl(FakeRemoteDataSource())

        assertNull(repository.getLoyaltyCardById("does-not-exist"))
    }

    @Test
    fun getLoyaltyCardById_dataSourceFailure_isPropagated() = runBlocking {
        val repository = LoyaltyCardRepositoryImpl(FakeRemoteDataSource(error = IllegalStateException("boom")))

        try {
            repository.getLoyaltyCardById("1")
            fail("expected exception")
        } catch (e: IllegalStateException) {
            assertEquals("boom", e.message)
        }
    }
}
