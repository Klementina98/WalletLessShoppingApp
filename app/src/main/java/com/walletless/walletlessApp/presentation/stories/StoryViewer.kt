package com.walletless.walletlessApp.presentation.stories

import android.graphics.drawable.Drawable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.walletless.walletlessApp.R
import com.walletless.walletlessApp.domain.Story

private val CloseDragThreshold = 100.dp

/**
 * Full-screen story viewer for one merchant: progress bars, tap right or left to move, hold to
 * pause, swipe down to close, auto-advance and an optional "see the offer" link. Closing happens
 * after the last story, on swipe down, on the close button and on back.
 */
@Composable
fun StoryViewer(
    item: StoryRowItem,
    startIndex: Int,
    onStorySeen: (Story) -> Unit,
    onClose: () -> Unit
) {
    val stories = item.merchant.stories
    if (stories.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        StoryViewerContent(item, startIndex, onStorySeen, onClose)
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun StoryViewerContent(
    item: StoryRowItem,
    startIndex: Int,
    onStorySeen: (Story) -> Unit,
    onClose: () -> Unit
) {
    val stories = item.merchant.stories
    var index by rememberSaveable(item.merchant.merchantId) {
        mutableStateOf(startIndex.coerceIn(0, stories.lastIndex))
    }
    // The list can get shorter if the stories are refreshed while the viewer is open.
    val currentIndex = index.coerceIn(0, stories.lastIndex)
    val story = stories[currentIndex]

    var holding by remember { mutableStateOf(false) }
    var appPaused by remember { mutableStateOf(false) }
    var imageReady by remember(story.id) { mutableStateOf(false) }
    val progress = remember(story.id) { Animatable(0f) }

    val currentOnClose by rememberUpdatedState(onClose)
    val currentOnStorySeen by rememberUpdatedState(onStorySeen)
    val currentStories by rememberUpdatedState(stories)
    val currentIndexState by rememberUpdatedState(currentIndex)

    fun goNext() {
        val next = indexAfterNext(currentIndexState, currentStories.size)
        if (next == null) currentOnClose() else index = next
    }

    fun goPrevious() {
        index = indexAfterPrevious(currentIndexState)
    }

    // Pause while the app is in the background (home button, or the browser opened by the link).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) appPaused = true
            if (event == Lifecycle.Event.ON_RESUME) appPaused = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(story.id) { currentOnStorySeen(story) }

    // The timer only runs while the image is on screen and nobody is holding or away.
    LaunchedEffect(story.id, holding, appPaused, imageReady) {
        if (holding || appPaused || !imageReady) return@LaunchedEffect
        val remainingMillis = ((1f - progress.value) * StoryDurationMillis).toInt()
        progress.animateTo(1f, tween(remainingMillis, easing = LinearEasing))
        goNext()
    }

    val imageListener = remember(story.id) {
        { builder: RequestBuilder<Drawable> ->
            builder.listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?, model: Any?, target: Target<Drawable>?, isFirstResource: Boolean
                ): Boolean {
                    imageReady = true // do not get stuck on a broken image, move on after the delay
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable?, model: Any?, target: Target<Drawable>?,
                    dataSource: DataSource?, isFirstResource: Boolean
                ): Boolean {
                    imageReady = true
                    return false
                }
            })
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                var dragged = 0f
                val threshold = CloseDragThreshold.toPx()
                detectVerticalDragGestures(
                    onDragStart = { dragged = 0f },
                    onDragEnd = { if (dragged > threshold) currentOnClose() },
                    onDragCancel = { dragged = 0f }
                ) { _, dragAmount -> dragged += dragAmount }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        holding = true
                        tryAwaitRelease()
                        holding = false
                    },
                    // Defined so that releasing after a hold is not treated as a tap.
                    onLongPress = {},
                    onTap = { offset ->
                        when (tapTarget(offset.x, size.width.toFloat())) {
                            StoryTap.PREVIOUS -> goPrevious()
                            StoryTap.NEXT -> goNext()
                        }
                    }
                )
            }
    ) {
        GlideImage(
            model = story.imageUrl,
            contentDescription = stringResource(R.string.stories_of_merchant, item.merchant.name),
            contentScale = ContentScale.Fit,
            requestBuilderTransform = imageListener,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            ProgressBars(count = stories.size, currentIndex = currentIndex, currentProgress = progress.value)
            Header(item = item, onClose = onClose)
        }

        story.linkUrl?.let { url ->
            val uriHandler = LocalUriHandler.current
            Button(
                onClick = {
                    try {
                        uriHandler.openUri(url)
                    } catch (e: Exception) {
                        // no app can open the link; stay on the story
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            ) {
                Text(stringResource(R.string.stories_see_offer))
            }
        }
    }
}

@Composable
private fun ProgressBars(count: Int, currentIndex: Int, currentProgress: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(count) { position ->
            val fill = when {
                position < currentIndex -> 1f
                position == currentIndex -> currentProgress
                else -> 0f
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fill)
                        .background(Color.White)
                )
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun Header(item: StoryRowItem, onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlideImage(
            model = item.merchant.logoUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
        Text(
            text = item.merchant.name,
            style = MaterialTheme.typography.subtitle2,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.stories_close),
                tint = Color.White
            )
        }
    }
}
