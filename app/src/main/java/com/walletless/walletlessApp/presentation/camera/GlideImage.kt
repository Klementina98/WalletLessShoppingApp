package com.walletless.walletlessApp.presentation.camera

import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.bumptech.glide.Glide

@Composable
fun GlideImage(@DrawableRes resId: Int) {
    val context = LocalContext.current

    AndroidView(
        factory = { ctx ->
            val imageView = ImageView(ctx)
            Glide.with(context)
                .asGif()
                .load(resId)
                .into(imageView)
            imageView
        },
        update = { _ ->
            Glide.with(context).resumeRequests()
        }
    )
}
