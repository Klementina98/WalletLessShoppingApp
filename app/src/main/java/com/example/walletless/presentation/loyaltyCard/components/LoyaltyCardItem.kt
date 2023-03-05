package com.example.walletless.presentation.loyaltyCard.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.walletless.R
import com.example.walletless.domain.LoyaltyCard


@OptIn(ExperimentalMaterialApi::class)
//@Preview
@Composable
fun LoyaltyCardItem(loyaltyCard: LoyaltyCard){
    Card(modifier = Modifier
        .fillMaxWidth(),
    shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        onClick = {
        }
    ) {
        Text(text = loyaltyCard.name)
        Image(modifier = Modifier
            .fillMaxSize(),
            painter = painterResource(id = R.drawable.zalando_card),
            contentDescription = "Loyalty Card Url")
        
    }
}