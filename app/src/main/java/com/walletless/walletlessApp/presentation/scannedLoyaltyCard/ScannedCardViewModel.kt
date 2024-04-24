package com.walletless.walletlessApp.presentation.scannedLoyaltyCard

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.walletless.walletlessApp.domain.LoyaltyCardRepository
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.domain.ScannedCardRepository
import com.walletless.walletlessApp.presentation.camera.BarcodeType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.lang.Math.atan2
import java.lang.Math.cos
import java.lang.Math.sin
import java.lang.Math.sqrt
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ScannedCardViewModel @Inject constructor(
    private val scannedCardsRepository: ScannedCardRepository,
    private val loyaltyCardsRepository: LoyaltyCardRepository,
    private val locationManager: LocationManager
) : ViewModel() {

    private val _scannedCardState = MutableStateFlow<ScannedCardState>(ScannedCardState.Loading)
    val scannedCardState: StateFlow<ScannedCardState> = _scannedCardState

    init {
        observeUserLocation()
    }

    private fun observeUserLocation() {
        viewModelScope.launch {
            locationManager.userLocation
                .collect { location ->
                    getAllScannedLoyaltyCards(location)
                }
        }
    }

    private suspend fun getAllScannedLoyaltyCards(userLocation: Location?) {
        scannedCardsRepository.getScannedCards()
            .collect { scannedLoyaltyCards ->
                if (scannedLoyaltyCards.isNotEmpty()) {
                    val sortedCards = sortCardsByDistance(scannedLoyaltyCards, userLocation)
                    _scannedCardState.value = ScannedCardState.Success(sortedCards)
                } else {
                    _scannedCardState.value = ScannedCardState.Empty
                }
            }
    }


    fun sortCardsByDistance(cards: List<ScannedCard>, userLocation: Location?): List<ScannedCard> {
        return if (userLocation != null) {
            cards.map { card ->
                val closestLocation = card.locations.minByOrNull { location ->
                    calculateDistance(
                        userLocation.latitude,
                        userLocation.longitude,
                        location.latitude,
                        location.longitude
                    )
                }
                val distance = closestLocation?.let { location ->
                    calculateDistance(
                        userLocation.latitude,
                        userLocation.longitude,
                        location.latitude,
                        location.longitude
                    )
                } ?: 0.0
                card.copy(distanceFromUser = distance)
            }.sortedBy { card -> card.distanceFromUser }
        } else {
            cards
        }
    }


    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371 // Radius of the Earth in kilometers

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }

    private fun saveLoyaltyCardWithLocations(scannedCard: ScannedCard) {
        viewModelScope.launch {
            scannedCardsRepository.saveScannedCard(scannedCard)
        }
    }

    fun saveScannedCard(cardId: String, code: String, format: BarcodeType) {
        viewModelScope.launch {
            // here i will need to check if the cardId is generated from UUID or it's
            // existing one from remote
            loyaltyCardsRepository.getLoyaltyCardById(cardId = cardId)
                .collect {
                    var scannedCard = ScannedCard(
                        cardId = cardId,
                        scannedCode = code,
                        typeOfCode = format,
                        name = it.name,
                        imageUrl = it.imageUrl,
                        locations = it.locations
                    )
                    saveLoyaltyCardWithLocations(scannedCard)
                }
        }
    }

    fun saveUnknownScannedCard(cardName: String, code: String, format: BarcodeType) {
        viewModelScope.launch {
            saveLoyaltyCardWithLocations(
                ScannedCard(
                    cardId = UUID.randomUUID().toString(),
                    name = cardName,
                    imageUrl = "",
                    locations = emptyList(),
                    scannedCode = code,
                    typeOfCode = format,
                )
            )
        }
    }

    fun deleteScannedCard(card: ScannedCard) {
        viewModelScope.launch {
            scannedCardsRepository.deleteScannedCard(card)
        }
    }
}
