package com.walletless.walletlessApp.data.repository

import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.LocationEntity
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardEntity
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSource
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardWithLocations
import com.walletless.walletlessApp.domain.Location
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.presentation.camera.BarcodeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScannedCardRepositoryImplTest {

    private class FakeLocalDataSource : ScannedCardLocalDataSource {
        val stored = MutableStateFlow<List<ScannedCardWithLocations>>(emptyList())
        var lastDeleted: ScannedCardWithLocations? = null

        override suspend fun saveScannedCard(scannedCardWithLocations: ScannedCardWithLocations) {
            stored.value = stored.value + scannedCardWithLocations
        }

        override fun getScannedCards(): Flow<List<ScannedCardWithLocations>> = stored

        override suspend fun deleteScannedCard(scannedCardWithLocations: ScannedCardWithLocations) {
            lastDeleted = scannedCardWithLocations
            stored.value = stored.value.filterNot {
                it.scannedCardEntity.cardId == scannedCardWithLocations.scannedCardEntity.cardId
            }
        }
    }

    private val dataSource = FakeLocalDataSource()
    private val repository = ScannedCardRepositoryImpl(dataSource)

    private val card = ScannedCard(
        cardId = "card-1",
        name = "Shop",
        imageUrl = "http://img",
        locations = listOf(Location(44.0, 20.0), Location(45.0, 21.0)),
        scannedCode = "123456",
        typeOfCode = BarcodeType.EAN13
    )

    @Test
    fun saveScannedCard_storesEntityAndLocationsLinkedByCardId() = runBlocking {
        repository.saveScannedCard(card)

        val stored = dataSource.stored.value.single()
        assertEquals(
            ScannedCardEntity("card-1", "Shop", "http://img", "123456", BarcodeType.EAN13),
            stored.scannedCardEntity
        )
        assertEquals(
            listOf(
                LocationEntity(longitude = 20.0, latitude = 44.0, cardId = "card-1"),
                LocationEntity(longitude = 21.0, latitude = 45.0, cardId = "card-1")
            ),
            stored.locations
        )
    }

    @Test
    fun getScannedCards_mapsStoredCardsBackToDomain() = runBlocking {
        repository.saveScannedCard(card)

        val cards = repository.getScannedCards().first()

        assertEquals(listOf(card), cards)
    }

    @Test
    fun getScannedCards_emitsAgainWhenStoreChanges() = runBlocking {
        assertTrue(repository.getScannedCards().first().isEmpty())

        repository.saveScannedCard(card)

        assertEquals(1, repository.getScannedCards().first().size)
    }

    @Test
    fun deleteScannedCard_removesTheCard() = runBlocking {
        repository.saveScannedCard(card)

        repository.deleteScannedCard(card)

        assertTrue(repository.getScannedCards().first().isEmpty())
        assertEquals("card-1", dataSource.lastDeleted?.scannedCardEntity?.cardId)
    }

    @Test
    fun cardWithoutLocations_roundTripsWithEmptyLocations() = runBlocking {
        val unknown = card.copy(cardId = "unknown", locations = emptyList())

        repository.saveScannedCard(unknown)

        assertEquals(listOf(unknown), repository.getScannedCards().first())
    }
}
