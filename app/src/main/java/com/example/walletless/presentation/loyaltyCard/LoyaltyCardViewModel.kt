package com.example.walletless.presentation.loyaltyCard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.domain.LoyaltyCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoyaltyCardViewModel @Inject constructor(
    private val loyaltyCardRepository: LoyaltyCardRepository
) : ViewModel() {

    private val _loyaltyCards = MutableStateFlow(emptyList<LoyaltyCard>())
    val loyaltyCards: StateFlow<List<LoyaltyCard>> = _loyaltyCards

    private val _filteredLoyaltyCards = MutableStateFlow(emptyList<LoyaltyCard>())

    init {
        viewModelScope.launch {
            loyaltyCardRepository.getCards()
                .collect { cards ->
                    _loyaltyCards.value = cards
                    _filteredLoyaltyCards.value = cards
                }
        }
    }
}
