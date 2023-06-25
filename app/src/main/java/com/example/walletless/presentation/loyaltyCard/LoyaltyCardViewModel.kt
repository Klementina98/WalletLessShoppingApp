package com.example.walletless.presentation.loyaltyCard

import android.net.ConnectivityManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.domain.LoyaltyCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LoyaltyCardViewModel @Inject constructor(
    private val loyaltyCardRepository: LoyaltyCardRepository,
    private val connectivityManager: ConnectivityManager
) : ViewModel() {

    private val _loyaltyCardState = MutableStateFlow<LoyaltyCardState>(LoyaltyCardState.Loading)
    val loyaltyCardState: StateFlow<LoyaltyCardState> = _loyaltyCardState

    init {
        refreshLoyaltyCards()
    }

    fun refreshLoyaltyCards() {
        viewModelScope.launch {
            try {
                val hasInternetConnection = checkInternetConnection()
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

    private suspend fun checkInternetConnection(): Boolean {
        return withContext(Dispatchers.IO) {
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.isConnected ?: false
        }
    }
}
