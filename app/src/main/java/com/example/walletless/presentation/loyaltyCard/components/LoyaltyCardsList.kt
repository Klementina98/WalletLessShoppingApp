package com.example.walletless.presentation.loyaltyCard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel

@Composable
fun LoyaltyCardList(viewModel: LoyaltyCardViewModel){
    val allLoyaltyCards = viewModel.loyaltyCards.value ?: emptyList()
    LazyColumn(modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center){

        itemsIndexed(allLoyaltyCards){_, item ->
            LoyaltyCardItem(item)
        }
    }
}