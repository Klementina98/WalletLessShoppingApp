package com.example.walletless.presentation.loyaltyCard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardDTO
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.domain.LoyaltyCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoyaltyCardViewModel @Inject constructor(
    private val loyaltyCardRepository: LoyaltyCardRepository
) : ViewModel() {

    private val _loyaltyCards = MutableLiveData<List<LoyaltyCard>>()
    val loyaltyCards: LiveData<List<LoyaltyCard>> = _loyaltyCards

    fun loadLoyaltyCards() {
        viewModelScope.launch {
            loyaltyCardRepository.getCards() //we are collecting the emitted data here
                .collect { cards ->
                    _loyaltyCards.value = cards
                }
        }
    }

}