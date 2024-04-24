package com.walletless.walletlessApp.presentation.loyaltyCard.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.walletless.walletlessApp.R
import com.walletless.walletlessApp.domain.LoyaltyCard
import com.walletless.walletlessApp.navigation.Screen

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun LoyaltyCardList(navController: NavController, loyaltyCards: List<LoyaltyCard>) {
    var searchText by remember { mutableStateOf("") }
    val showDialog = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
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
            loyaltyCards
        } else {
            loyaltyCards.filter { card ->
                card.name.contains(searchText, ignoreCase = true)
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 50.dp),
            verticalArrangement = Arrangement.Top
        ) {

            // Static LoyaltyCardItem
            item {
                StaticLoyaltyCardItem {
                    showDialog.value = true
                }
            }

            // Dynamic list of LoyaltyCardItems
            itemsIndexed(filteredLoyaltyCards) { _, item ->
                LoyaltyCardItem(navController, item) {
                    navController.navigate("${Screen.CameraScanRemoteLoyaltyCard.route}/${item.id}")
                }
            }
        }
    }
    if (showDialog.value) {
        CardNameInputDialog(
            onConfirm = { cardName ->
                navController.navigate("${Screen.CameraScanUnknownLoyaltyCard.route}/${cardName}")
            },
            onDismiss = {
                showDialog.value = false
            }
        )
    }
}


@Composable
fun CardNameInputDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var cardName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(id = R.string.enterCardName))
        },
        text = {
            OutlinedTextField(
                value = cardName,
                onValueChange = { cardName = it },
                label = { Text(text = stringResource(id = R.string.cardName) ) }
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(cardName)
                    onDismiss()
                }
            ) {
                Text(text = stringResource(id = R.string.confirm))
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss
            ) {
                Text(text = stringResource(id = R.string.cancel))
            }
        }
    )
}