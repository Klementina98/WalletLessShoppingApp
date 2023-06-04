package com.example.walletless.presentation.loyaltyCard

import com.example.walletless.domain.LoyaltyCard

sealed class LoyaltyCardState {
    object Loading : LoyaltyCardState()
    data class Success(val loyaltyCards: List<LoyaltyCard>) : LoyaltyCardState()
    object Error : LoyaltyCardState()
}
