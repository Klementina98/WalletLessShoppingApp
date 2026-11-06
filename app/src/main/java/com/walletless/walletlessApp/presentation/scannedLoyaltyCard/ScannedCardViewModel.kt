package com.walletless.walletlessApp.presentation.scannedLoyaltyCard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.walletless.walletlessApp.domain.LoyaltyCardRepository
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.domain.ScannedCardRepository
import com.walletless.walletlessApp.domain.UserLocationSource
import com.walletless.walletlessApp.domain.sortedByDistanceFrom
import com.walletless.walletlessApp.presentation.camera.BarcodeType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ScannedCardViewModel @Inject constructor(
    private val scannedCardsRepository: ScannedCardRepository,
    private val loyaltyCardsRepository: LoyaltyCardRepository,
    private val userLocationSource: UserLocationSource
) : ViewModel() {

    private val _scannedCardState = MutableStateFlow<ScannedCardState>(ScannedCardState.Loading)
    val scannedCardState: StateFlow<ScannedCardState> = _scannedCardState

    init {
        observeScannedCards()
    }

    // combine/collectLatest semantics: a single collector that re-sorts whenever either the
    // saved cards or the user location change, instead of stacking a new collector per location.
    private fun observeScannedCards() {
        viewModelScope.launch {
            combine(
                scannedCardsRepository.getScannedCards(),
                userLocationSource.userLocation
            ) { scannedLoyaltyCards, userLocation ->
                if (scannedLoyaltyCards.isEmpty()) {
                    ScannedCardState.Empty
                } else {
                    ScannedCardState.Success(
                        scannedLoyaltyCards.sortedByDistanceFrom(
                            userLocation?.latitude,
                            userLocation?.longitude
                        )
                    )
                }
            }.collect { state ->
                _scannedCardState.value = state
            }
        }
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
            val loyaltyCard = try {
                loyaltyCardsRepository.getLoyaltyCardById(cardId = cardId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Lookup failed (e.g. no network or permission denied): nothing to save.
                null
            } ?: return@launch

            saveLoyaltyCardWithLocations(
                ScannedCard(
                    cardId = cardId,
                    scannedCode = code,
                    typeOfCode = format,
                    name = loyaltyCard.name,
                    imageUrl = loyaltyCard.imageUrl,
                    locations = loyaltyCard.locations
                )
            )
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
