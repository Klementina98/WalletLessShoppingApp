package com.walletless.walletlessApp.presentation.loyaltyCard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Link
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.walletless.walletlessApp.R
import com.walletless.walletlessApp.domain.LoyaltyCard

@OptIn(ExperimentalMaterialApi::class, ExperimentalGlideComposeApi::class)
@Composable
fun LoyaltyCardItem(
    navController: NavController,
    loyaltyCard: LoyaltyCard,
    onCLickAction: () -> Unit,
) {
    navController.currentBackStackEntry?.arguments?.putParcelable("loyaltyCard", loyaltyCard)
    val uriHandler = LocalUriHandler.current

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
        Box {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(all = 10.dp)
                    .padding(start = 5.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlideImage(
                    model = loyaltyCard.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(10.dp)
                        )
                        .width(140.dp)
                )
                Text(
                    text = loyaltyCard.name,
                    style = MaterialTheme.typography.h6,
                    modifier = Modifier.padding(16.dp)
                )
            }
            val websiteUrl = normalizeWebsiteUrl(loyaltyCard.websiteURL)
            if (websiteUrl != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.25f))
                        .clickable(role = Role.Button) {
                            try {
                                uriHandler.openUri(websiteUrl)
                            } catch (e: IllegalArgumentException) {
                                // No browser available or malformed URI.
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Link,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.website),
                        style = MaterialTheme.typography.body2,
                        color = Color.White,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
        }
    }
}