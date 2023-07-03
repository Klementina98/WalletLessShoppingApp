package com.walletless.walletlessApp.presentation.scannedLoyaltyCard

import com.walletless.walletlessApp.domain.ScannedCard

sealed class ScannedCardState {
    object Loading : ScannedCardState()
    object Empty : ScannedCardState()
    data class Success(val scannedCards: List<ScannedCard>) : ScannedCardState()
}
