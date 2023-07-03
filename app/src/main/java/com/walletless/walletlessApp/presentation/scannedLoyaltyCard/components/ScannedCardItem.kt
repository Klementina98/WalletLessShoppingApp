import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.walletless.walletlessApp.R
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.presentation.camera.CreateQRCode
import com.walletless.walletlessApp.presentation.scannedLoyaltyCard.components.RemoveConfirmationDialog


@OptIn(ExperimentalGlideComposeApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun ScannedCardItem(
    scannedCard: ScannedCard,
    deleteScannedCard: (ScannedCard) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }
    val showRemoveConfirmation = remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(bottom = 20.dp)
            .fillMaxWidth()
            .combinedClickable(
                onLongClick = {
                    showRemoveConfirmation.value = true
                },
                onClick = {
                    showDialog.value = true
                }
            ),
        shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        elevation = 8.dp
    ) {
        GlideImage(
            model = scannedCard.imageUrl,
            contentDescription = "",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth()
        )
    }

    // Dialog composable to show the QR code or remove confirmation
    if (showDialog.value) {
        Dialog(
            onDismissRequest = { showDialog.value = false },
            content = {
                Surface(
                    shape = RoundedCornerShape(corner = CornerSize(8.dp)),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = { showDialog.value = false },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(id = R.string.cancel),
                                tint = Color.Black
                            )
                        }
                    }
                    CreateQRCode(scannedCard)
                }
            }
        )
    }

    if (showRemoveConfirmation.value) {
        RemoveConfirmationDialog(
            scannedCard = scannedCard,
            onConfirm = {
                deleteScannedCard(scannedCard)
                showRemoveConfirmation.value = false
            },
            onDismiss = { showRemoveConfirmation.value = false }
        )
    }
}
