package com.example.walletless

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.walletless.navigation.Navigation
import com.example.walletless.presentation.loyaltyCard.LoyaltyCardViewModel
import com.example.walletless.ui.theme.WalletLessTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: LoyaltyCardViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.loyaltyCardsState.observe(this) { _ ->
            // update UI with the latest loyalty cards data
            println("update UI with the latest loyalty cards data")
        }
        setContent {
            WalletLessTheme {
                Navigation()
            }
        }
    }
}