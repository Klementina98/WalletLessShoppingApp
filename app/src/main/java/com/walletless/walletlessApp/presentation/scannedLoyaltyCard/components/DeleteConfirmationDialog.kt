package com.walletless.walletlessApp.presentation.scannedLoyaltyCard.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.R

@Composable
fun RemoveConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    scannedCard: ScannedCard,
) {
    AlertDialog(onDismissRequest = onDismiss, title = {
        Text(
            text = scannedCard.name,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
        )
    }, text = {
        Text(
            stringResource(id = R.string.removeCard), color = Color.Black, fontSize = 18.sp
        )
    }, backgroundColor = Color.White.copy(alpha = 0.8f), confirmButton = {
        Button(
            onClick = onConfirm,
            modifier = Modifier.padding(8.dp),
            colors = ButtonDefaults.buttonColors(backgroundColor = Color.White.copy(alpha = 0.5f))
        ) {
            Text(stringResource(id = R.string.confirm), color = Color.Black)
        }
    }, dismissButton = {
        Button(
            onClick = onDismiss,
            modifier = Modifier.padding(8.dp),
            colors = ButtonDefaults.buttonColors(backgroundColor = Color.White.copy(alpha = 0.5f))

        ) {
            Text(stringResource(id = R.string.cancel), color = Color.Red)
        }
    }, shape = RoundedCornerShape(8.dp), contentColor = Color.Black
    )
}
