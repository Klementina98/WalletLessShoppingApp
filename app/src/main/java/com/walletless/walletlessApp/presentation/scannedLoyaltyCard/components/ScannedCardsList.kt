package com.walletless.walletlessApp.presentation.scannedLoyaltyCard.components

import ScannedCardItem
import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.walletless.walletlessApp.domain.ScannedCard

@SuppressLint("StateFlowValueCalledInComposition", "UnusedMaterialScaffoldPaddingParameter")
@Composable
fun ScannedCardsList(sortedScannedCards: List<ScannedCard>, deleteScannedCard: (ScannedCard) -> Unit) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 40.dp, start = 16.dp, end = 16.dp, top = 16.dp),
        verticalArrangement = Arrangement.Top
    ) {

        itemsIndexed(
            items = sortedScannedCards,
            key = { index, item -> item.hashCode() }
        ) { index, item ->
            ScannedCardItem(item, deleteScannedCard)
        }
    }
}

