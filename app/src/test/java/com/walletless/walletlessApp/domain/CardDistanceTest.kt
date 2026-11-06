package com.walletless.walletlessApp.domain

import com.walletless.walletlessApp.presentation.camera.BarcodeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class CardDistanceTest {

    private fun card(id: String, vararg locations: Location) = ScannedCard(
        cardId = id,
        name = id,
        imageUrl = "",
        locations = locations.toList(),
        scannedCode = "123",
        typeOfCode = BarcodeType.QR_CODE
    )

    @Test
    fun distanceInKm_samePoint_isZero() {
        assertEquals(0.0, distanceInKm(44.8, 20.4, 44.8, 20.4), 1e-9)
    }

    @Test
    fun distanceInKm_belgradeToNoviSad_isAboutEightyKm() {
        val km = distanceInKm(44.7866, 20.4489, 45.2671, 19.8335)
        assertEquals(80.0, km, 10.0)
    }

    @Test
    fun distanceInKm_isSymmetric() {
        val ab = distanceInKm(10.0, 20.0, 30.0, 40.0)
        val ba = distanceInKm(30.0, 40.0, 10.0, 20.0)
        assertEquals(ab, ba, 1e-9)
    }

    @Test
    fun sortedByDistanceFrom_unknownUserLocation_returnsSameList() {
        val cards = listOf(card("a", Location(1.0, 1.0)))
        assertSame(cards, cards.sortedByDistanceFrom(null, null))
        assertSame(cards, cards.sortedByDistanceFrom(1.0, null))
    }

    @Test
    fun sortedByDistanceFrom_ordersNearestFirst() {
        val far = card("far", Location(10.0, 10.0))
        val near = card("near", Location(0.1, 0.1))
        val sorted = listOf(far, near).sortedByDistanceFrom(0.0, 0.0)
        assertEquals(listOf("near", "far"), sorted.map { it.cardId })
    }

    @Test
    fun sortedByDistanceFrom_usesClosestLocationOfEachCard() {
        val multi = card("multi", Location(50.0, 50.0), Location(0.2, 0.2))
        val other = card("other", Location(1.0, 1.0))
        val sorted = listOf(other, multi).sortedByDistanceFrom(0.0, 0.0)
        assertEquals(listOf("multi", "other"), sorted.map { it.cardId })
        assertEquals(distanceInKm(0.0, 0.0, 0.2, 0.2), sorted[0].distanceFromUser, 1e-9)
    }

    @Test
    fun sortedByDistanceFrom_cardWithoutLocations_getsZeroDistance() {
        val none = card("none")
        val sorted = listOf(none).sortedByDistanceFrom(5.0, 5.0)
        assertEquals(0.0, sorted[0].distanceFromUser, 0.0)
    }
}
