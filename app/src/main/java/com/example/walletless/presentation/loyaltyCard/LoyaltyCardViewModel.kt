package com.example.walletless.presentation.loyaltyCard

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walletless.data.data_source.remote.loyaltyCard.LoyaltyCardDTO
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.domain.LoyaltyCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LoyaltyCardViewModel @Inject constructor(
    private val loyaltyCardRepository: LoyaltyCardRepository
) : ViewModel() {

    private val _loyaltyCards = MutableLiveData<List<LoyaltyCardDTO>>()
    val loyaltyCards: LiveData<List<LoyaltyCardDTO>> = _loyaltyCards

    fun loadLoyaltyCards() {
        viewModelScope.launch {
            loyaltyCardRepository.getCards() //we are collecting the emitted data here?
                .collect { cards ->
                    _loyaltyCards.value = cards
                }
        }
    }

}