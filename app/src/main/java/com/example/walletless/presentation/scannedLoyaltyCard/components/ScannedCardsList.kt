package com.example.walletless.presentation.scannedLoyaltyCard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.walletless.presentation.scannedLoyaltyCard.ScannedCardViewModel

@Composable
fun ScannedCardsList(viewModel: ScannedCardViewModel){
    val allLoyaltyCards = viewModel.scannedLoyaltyCards.value ?: emptyList()
    LazyColumn(modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center){
        itemsIndexed(allLoyaltyCards){_, item ->
            ScannedCardItem(item)
        }
    }
}