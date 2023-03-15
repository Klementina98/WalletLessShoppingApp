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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.walletless.R
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.navigation.Screen

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun LoyaltyCardItem(navController: NavController, loyaltyCard: LoyaltyCard){
    Card(modifier = Modifier
        .fillMaxWidth(),
    shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        //TODO: KGJ - you need to pass the cardID while navigating
        onClick = { navController.navigate("${Screen.CameraScan.route}/${loyaltyCard.id}") }
    ) {
        Text(text = loyaltyCard.name)
        Image(modifier = Modifier
            .fillMaxSize(),
            painter = painterResource(id = R.drawable.zalando_card),
            contentDescription = "Loyalty Card Url")
    }
}