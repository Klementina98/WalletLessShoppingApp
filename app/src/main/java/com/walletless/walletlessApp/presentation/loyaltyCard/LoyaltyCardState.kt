package com.walletless.walletlessApp.presentation.loyaltyCard

import com.walletless.walletlessApp.domain.LoyaltyCard

sealed class LoyaltyCardState {
    object Loading : LoyaltyCardState()
    data class Success(val loyaltyCards: List<LoyaltyCard>) : LoyaltyCardState()
    object Error : LoyaltyCardState()
}
