package com.example.walletless.presentation.loyaltyCard

import androidx.lifecycle.ViewModel
import com.example.walletless.domain.LoyaltyCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoyaltyCardViewModel @Inject constructor(
    val repository: LoyaltyCardRepository
) : ViewModel() {
}