package com.walletless.walletlessApp.presentation.loyaltyCard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.walletless.walletlessApp.domain.LoyaltyCardRepository
import com.walletless.walletlessApp.domain.NetworkChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoyaltyCardViewModel @Inject constructor(
    private val loyaltyCardRepository: LoyaltyCardRepository,
    private val networkChecker: NetworkChecker
) : ViewModel() {

    private val _loyaltyCardState = MutableStateFlow<LoyaltyCardState>(LoyaltyCardState.Loading)
    val loyaltyCardState: StateFlow<LoyaltyCardState> = _loyaltyCardState

    init {
        refreshLoyaltyCards()
    }

    fun refreshLoyaltyCards() {
        viewModelScope.launch {
            try {
                val hasInternetConnection = networkChecker.isConnected()
                if (hasInternetConnection) {
                    val cards = loyaltyCardRepository.getCards().first()
                    _loyaltyCardState.value = LoyaltyCardState.Success(cards)
                } else {
                    _loyaltyCardState.value = LoyaltyCardState.Error
                }
            } catch (e: Exception) {
                _loyaltyCardState.value = LoyaltyCardState.Error
            }
        }
    }
}
