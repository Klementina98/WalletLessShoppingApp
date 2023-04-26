package com.example.walletless.presentation.scannedLoyaltyCard.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.walletless.domain.ScannedCardWithLocationsDomain
import com.example.walletless.presentation.camera.CreateQRCode

@OptIn(ExperimentalMaterialApi::class, ExperimentalGlideComposeApi::class)
@Composable
fun ScannedCardItem(scannedCardWithLocationsDomain: ScannedCardWithLocationsDomain) {
    // State variable to keep track of whether the dialog is shown or not
    val showDialog = remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.padding(bottom = 20.dp).fillMaxWidth(),
        shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        elevation = 8.dp,
        backgroundColor = Color.White,
        onClick = {
            // Set the state variable to show the dialog
            showDialog.value = true
        }
    ) {
        GlideImage(
            model = scannedCardWithLocationsDomain.imageUrl,
            contentDescription = "",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth()
        )
    }
    // Dialog composable to show the QR code
    if (showDialog.value) {
        Dialog(onDismissRequest = { showDialog.value = false }) {
            Surface(
                shape = RoundedCornerShape(corner = CornerSize(8.dp)),
                modifier = Modifier.padding(8.dp)
            ) {
                CreateQRCode(
                    scannedCardWithLocationsDomain.scannedCode,
                    scannedCardWithLocationsDomain.name
                )
            }
        }
    }
}
