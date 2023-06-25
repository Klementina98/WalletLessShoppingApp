package com.example.walletless.presentation.loyaltyCard.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.walletless.R
import com.example.walletless.presentation.DefaultAppBar
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardState
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun LoyaltyCardWrapper(navController: NavController, viewModel: LoyaltyCardViewModel) {
    val loyaltyCardState by viewModel.loyaltyCardState.collectAsState()

    Box {
        AppBackground()

        Scaffold(
            topBar = { DefaultAppBar(title = stringResource(id = R.string.loyaltyCards)) },
            backgroundColor = Color.Transparent,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (loyaltyCardState) {
                    is LoyaltyCardState.Loading -> {
                        // Show CircularProgressBar
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color.Cyan
                            )
                        }
                    }
                    is LoyaltyCardState.Success -> {
                        val loyaltyCards = (loyaltyCardState as LoyaltyCardState.Success).loyaltyCards
                        LoyaltyCardList(navController, loyaltyCards)
                    }
                    is LoyaltyCardState.Error -> {
                        // Show Error Composable
                        ErrorState{
                            viewModel.refreshLoyaltyCards()}
                    }
                }
            }
        }
    }
}