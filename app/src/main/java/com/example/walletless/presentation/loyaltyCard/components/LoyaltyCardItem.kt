package com.example.walletless.presentation.loyaltyCard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role.Companion.Image
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.walletless.domain.LoyaltyCard
import com.example.walletless.navigation.Screen

@OptIn(ExperimentalMaterialApi::class, ExperimentalGlideComposeApi::class)
@Composable
fun LoyaltyCardItem(navController: NavController, loyaltyCard: LoyaltyCard) {
    navController.currentBackStackEntry?.arguments?.putParcelable("loyaltyCard", loyaltyCard)
    Card(
        modifier = Modifier.fillMaxWidth().padding(all = 4.dp),
        shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        elevation = 8.dp,
        backgroundColor = Color.White,
        onClick = {
            navController.navigate("${Screen.CameraScan.route}/${loyaltyCard.id}")
        }
    ) {
        Row(modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically) {
            GlideImage(
                model = loyaltyCard.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.size(180.dp).padding(10.dp)
            )
            Text(
                text = loyaltyCard.name,
                style = MaterialTheme.typography.h6,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

}
