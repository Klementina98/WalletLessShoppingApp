package com.example.walletless.presentation.scannedLoyaltyCard

import androidx.lifecycle.ViewModel
import com.example.walletless.domain.ScannedLoyaltyCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ScannedCardViewModel @Inject constructor(
    val repository: ScannedLoyaltyCardRepository
): ViewModel() {
}