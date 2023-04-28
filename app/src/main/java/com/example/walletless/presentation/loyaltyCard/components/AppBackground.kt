package com.example.walletless.presentation.loyaltyCard.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview
@Composable
fun AppBackground() {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xff00ffff),
                        Color(0x4d9932cc)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1f, 1f),
                    tileMode = TileMode.Clamp
                )
            )


    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gradient = Brush.linearGradient(
                listOf(
                    Color(0xff00ffff),
                    Color(0x4d9932cc)
                ),
                Offset.Zero,
                Offset(size.width, size.height),
                tileMode = TileMode.Clamp
            )
            drawRect(brush = gradient)
        }
        Canvas(modifier = Modifier
            .size(300.dp)
            .offset((-100).dp, (-150).dp)) {
            val gradient = Brush.linearGradient(
                listOf(
                    Color(0x7fd1ffd9),
                    Color(0x998b32cc)
                ),
                Offset.Zero,
                Offset(size.width, size.height),
                tileMode = TileMode.Clamp
            )
            drawCircle(brush = gradient, radius = size.width / 2)
        }
        Canvas(modifier = Modifier
            .size(500.dp)
            .offset(300.dp)
            .rotate(30f)) {
            val gradient = Brush.linearGradient(
                listOf(
                    Color(0x998b32cc),
                    Color(0x7fd1ffd9)
                ),
                Offset.Zero,
                Offset(size.width, size.height),
                tileMode = TileMode.Clamp
            )
            drawRoundRect(
                brush = gradient,
                cornerRadius = CornerRadius(30f),
                topLeft = Offset.Zero,
                size = size
            )
        }
    }
}