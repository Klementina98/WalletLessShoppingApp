package com.example.walletless.presentation.loyaltyCard.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.walletless.R
import com.example.walletless.presentation.DefaultAppBar
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun LoyaltyCardList(navController: NavController, viewModel: LoyaltyCardViewModel) {
    val allLoyaltyCards = viewModel.loyaltyCards.collectAsState()
    var searchText by remember { mutableStateOf("") }

    Box {
        AppBackground()

        Scaffold(
            topBar = { DefaultAppBar(title = stringResource(id = R.string.loyaltyCards)) },
            backgroundColor = Color.Transparent
        ) {

            Column(
                modifier = Modifier
                    .padding(top = 20.dp)
            ) {

                SearchComponent(
                    modifier = Modifier.fillMaxWidth(),
                    borderWidth = 1,
                    onSearchClicked = { /* Handle search click */ },
                    onTextChanged = { text -> searchText = text },
                    value = searchText
                )
                Spacer(modifier = Modifier.height(16.dp))
                val filteredLoyaltyCards = if (searchText.isBlank()) {
                    allLoyaltyCards.value
                } else {
                    allLoyaltyCards.value.filter { card ->
                        card.name.contains(searchText, ignoreCase = true)
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Top
                ) {
                    itemsIndexed(filteredLoyaltyCards) { _, item ->
                        LoyaltyCardItem(navController, item)
                    }
                }
            }
        }
    }
}