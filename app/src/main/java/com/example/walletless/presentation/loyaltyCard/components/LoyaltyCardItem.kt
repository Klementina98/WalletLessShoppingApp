package com.example.walletless.presentation.loyaltyCard.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.navigation.Screen

@OptIn(ExperimentalMaterialApi::class, ExperimentalGlideComposeApi::class)
@Composable
fun LoyaltyCardItem(navController: NavController, loyaltyCard: LoyaltyCard){
    navController.currentBackStackEntry?.arguments?.putParcelable("loyaltyCard", loyaltyCard)
    Card(modifier = Modifier
        .fillMaxWidth(),
    shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        onClick = {
            navController.navigate("${Screen.CameraScan.route}/${loyaltyCard.id}") }
    ) {
        Text(text = loyaltyCard.name)
        GlideImage(model = loyaltyCard.imageUrl, contentDescription = "", modifier =  Modifier.fillMaxWidth())
    }
}
