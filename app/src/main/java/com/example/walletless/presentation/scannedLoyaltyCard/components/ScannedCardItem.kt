package com.example.walletless.presentation.scannedLoyaltyCard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.ListItem
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        onClick = {
            // Set the state variable to show the dialog
            showDialog.value = true
        }
    ) {
        ListItem(
            text = { Text(text = "") },
            trailing = {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowLeft,
                    contentDescription = null
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colors.surface)
        )
        GlideImage(
            model = scannedCardWithLocationsDomain.imageUrl,
            contentDescription = "",
            modifier = Modifier.fillMaxWidth()
        )
    }

    // Dialog composable to show the QR code
    if (showDialog.value) {
        Dialog(onDismissRequest = { showDialog.value = false }) {
            Surface(
                shape = RoundedCornerShape(corner = CornerSize(8.dp)),
                modifier = Modifier.padding(16.dp)
            ) {
                CreateQRCode(
                    scannedCardWithLocationsDomain.scannedCode,
                    scannedCardWithLocationsDomain.name
                )
            }
        }
    }
}
