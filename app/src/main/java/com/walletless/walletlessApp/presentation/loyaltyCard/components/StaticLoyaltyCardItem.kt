package com.walletless.walletlessApp.presentation.loyaltyCard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.walletless.walletlessApp.R

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun StaticLoyaltyCardItem(
    onCLickAction: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 6.dp),
        shape = RoundedCornerShape(corner = CornerSize(10.dp)),
        elevation = 0.dp,
        backgroundColor = Color.Transparent.copy(alpha = 0.2f),
        onClick = {
            onCLickAction()
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = 10.dp)
                .padding(start = 5.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Card(
                modifier = Modifier
                    .width(140.dp),
                backgroundColor = Color.White,
                shape = RoundedCornerShape(corner = CornerSize(10.dp)),
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .size(60.dp)
                )
            }
            Text(
                text = stringResource(id = R.string.addNewCard),
                style = MaterialTheme.typography.subtitle2,
                modifier = Modifier.padding(16.dp)
            )

        }
    }
}
