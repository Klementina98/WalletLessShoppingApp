package com.example.walletless.presentation.scannedLoyaltyCard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.domain.LoyaltyCardRepository
import com.example.walletless.domain.LoyaltyCardWithLocationsDomain
import com.example.walletless.domain.ScannedLoyaltyCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScannedCardViewModel @Inject constructor(
    private val scannedCardsRepository: ScannedLoyaltyCardRepository,
    private val loyaltyCardsRepository: LoyaltyCardRepository,
) : ViewModel() {

    private val _scannedLoyaltyCards = MutableLiveData<List<LoyaltyCardWithLocationsDomain>>()
    val scannedLoyaltyCards: LiveData<List<LoyaltyCardWithLocationsDomain>> = _scannedLoyaltyCards

    private val _loyaltyCard = MutableLiveData<LoyaltyCard>()
    val loyaltyCard: LiveData<LoyaltyCard> = _loyaltyCard

    init {
        viewModelScope.launch {
            scannedCardsRepository.getLoyaltyCardsWithLocations()
                .collect { scannedLoyaltyCards ->
                    _scannedLoyaltyCards.value = scannedLoyaltyCards

                }
        }
    }

    private fun saveLoyaltyCardWithLocations(loyaltyCardWithLocationsDomain: LoyaltyCardWithLocationsDomain) {
        viewModelScope.launch {
            scannedCardsRepository.saveLoyaltyCardWithLocations(loyaltyCardWithLocationsDomain)
        }
    }

    fun saveScannedCard(cardId: String, code: String, format: String) {
        viewModelScope.launch {
            loyaltyCardsRepository.getLoyaltyCardById(cardId = cardId)
                .collect {
                    var scannedCard = LoyaltyCardWithLocationsDomain(
                        cardId = cardId,
                        scannedCode = code,
                        typeOfCode = format,
                        name = it.name,
                        imageUrl = "",
                        locations = it.locations
                    )
                    saveLoyaltyCardWithLocations(scannedCard)
                }
        }
    }
}