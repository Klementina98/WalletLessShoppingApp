package com.example.walletless.presentation.loyaltyCard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.domain.LoyaltyCardRepository
import com.example.walletless.domain.ScannedCardWithLocationsDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoyaltyCardViewModel @Inject constructor(
    private val loyaltyCardRepository: LoyaltyCardRepository
) : ViewModel() {

    private val _loyaltyCards = MutableStateFlow(emptyList<LoyaltyCard>())
    val loyaltyCards: StateFlow<List<LoyaltyCard>> = _loyaltyCards

    private val _filteredLoyaltyCards = MutableStateFlow(emptyList<LoyaltyCard>())
    val filteredLoyaltyCards: StateFlow<List<LoyaltyCard>> = _filteredLoyaltyCards

    init {
        viewModelScope.launch {
            loyaltyCardRepository.getCards()
                .collect { cards ->
                    _loyaltyCards.value = cards
                    _filteredLoyaltyCards.value = cards
                }
        }
    }

    fun filterLoyaltyCards(query: String) {
        val filteredList = _loyaltyCards.value.filter {
            it.name.contains(query, ignoreCase = true)
        }
        _filteredLoyaltyCards.value = filteredList
    }

//    fun getLoyaltyCardById(cardId: String): LiveData<LoyaltyCard> {
//        val liveData = MutableLiveData<LoyaltyCard>()
//
//        viewModelScope.launch {
//            loyaltyCardRepository.getLoyaltyCardById(cardId)
//                .collect { loyaltyCard ->
//                    liveData.value = loyaltyCard
//                }
//        }
//        return liveData
//    }
}
