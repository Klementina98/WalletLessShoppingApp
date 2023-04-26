package com.example.walletless.presentation.loyaltyCard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel

@Composable
fun LoyaltyCardList(navController: NavController, viewModel: LoyaltyCardViewModel) {
    val allLoyaltyCards = viewModel.loyaltyCards.value ?: emptyList()

    Column {

        SearchComponent(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color.White.copy(alpha = 0.1f),
            borderColor = Color.Black,
            borderWidth = 1,
            onSearchClicked = { /* Handle search click */ },
            onTextChanged = { searchText -> /* Handle text change */ },
            value = "Search text"
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            itemsIndexed(allLoyaltyCards) { _, item ->
                LoyaltyCardItem(navController, item)
            }
        }

    }




}