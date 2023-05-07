package com.example.walletless.presentation.scannedLoyaltyCard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.domain.LoyaltyCardRepository
import com.example.walletless.domain.ScannedCardRepository
import com.example.walletless.domain.ScannedCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScannedCardViewModel @Inject constructor(
    private val scannedCardsRepository: ScannedCardRepository,
    private val loyaltyCardsRepository: LoyaltyCardRepository,
) : ViewModel() {

    private val _scannedLoyaltyCards = MutableStateFlow(emptyList<ScannedCard>())
    val scannedLoyaltyCards: StateFlow<List<ScannedCard>> = _scannedLoyaltyCards

    private val _loyaltyCard = MutableLiveData<LoyaltyCard>()
    val loyaltyCard: LiveData<LoyaltyCard> = _loyaltyCard

    init {
        viewModelScope.launch {
            getAllScannedLoyaltyCards()
        }
    }

    private suspend fun getAllScannedLoyaltyCards(){
        scannedCardsRepository.getScannedCards()
            .collect { scannedLoyaltyCards ->
                _scannedLoyaltyCards.value = scannedLoyaltyCards
            }
    }

    private fun saveLoyaltyCardWithLocations(scannedCard: ScannedCard) {
        viewModelScope.launch {
            scannedCardsRepository.saveScannedCard(scannedCard)
        }
    }

    fun saveScannedCard(cardId: String, code: String, format: String) {
        viewModelScope.launch {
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
    fun deleteScannedCard(card: ScannedCard) {
        viewModelScope.launch {
            scannedCardsRepository.deleteScannedCard(card)
        }
    }
}
