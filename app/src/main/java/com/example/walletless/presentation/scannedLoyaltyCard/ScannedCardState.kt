package com.example.walletless.presentation.scannedLoyaltyCard

import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.domain.ScannedCard

sealed class ScannedCardState {
    object Loading : ScannedCardState()
    object Empty : ScannedCardState()
    data class Success(val scannedCards: List<ScannedCard>) : ScannedCardState()
}
