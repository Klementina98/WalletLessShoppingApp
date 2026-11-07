package com.walletless.walletlessApp.presentation.stories

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.walletless.walletlessApp.R

private val UnseenRing = Brush.linearGradient(listOf(Color(0xFFFF4D8D), Color(0xFFFFA726)))
private val SeenRing = Brush.linearGradient(listOf(Color(0x40000000), Color(0x40000000)))

/** A single horizontal line of merchant circles. */
@Composable
fun StoriesRow(
    items: List<StoryRowItem>,
    onStoryClick: (StoryRowItem) -> Unit,
    modifier: Modifier = Modifier
) {
    // Fills the width so the circles start at the left edge, not centred by the parent column.
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.merchant.merchantId }) { item ->
            StoryCircle(item, onClick = { onStoryClick(item) })
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun StoryCircle(item: StoryRowItem, onClick: () -> Unit) {
    val description = if (item.hasUnseen) {
        stringResource(R.string.stories_of_merchant_new, item.merchant.name)
    } else {
        stringResource(R.string.stories_of_merchant, item.merchant.name)
    }

    Column(
        modifier = Modifier
            .width(72.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .border(3.dp, if (item.hasUnseen) UnseenRing else SeenRing, CircleShape)
                .padding(5.dp)
                .clip(CircleShape)
        ) {
            GlideImage(
                model = item.merchant.logoUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(
            text = item.merchant.name,
            style = MaterialTheme.typography.caption,
            color = Color.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
