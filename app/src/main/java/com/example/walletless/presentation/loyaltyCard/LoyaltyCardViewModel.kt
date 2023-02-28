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
    val repository: LoyaltyCardRepository
) : ViewModel() {

    private val _loyaltyCardsState = MutableLiveData<List<LoyaltyCard>>()
    val loyaltyCardsState : LiveData<List<LoyaltyCard>> = _loyaltyCardsState

    init {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.getCards()
            }
        }
    }

}