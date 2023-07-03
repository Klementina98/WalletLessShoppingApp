package com.walletless.walletlessApp.presentation

import android.annotation.SuppressLint
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Typography
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun AppTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalAppTypography provides createTypography()) {
        MaterialTheme(
            colors = createColors(),
            typography = Typography(button = AppTheme.typography.button),
        ) {
            CompositionLocalProvider(LocalContentAlpha provides 1.0f) {
                content()
            }
        }
    }
}

object AppTheme {
    val typography: AppTypography
        @Composable
        get() = LocalAppTypography.current
}

@SuppressLint("ConflictingOnColor")
@Composable
private fun createColors() = lightColors(
    surface = Color.White,
    onPrimary = Color.Black,
//    onBackground = colorResource(id = R.color.trv_juri_700),
//    onSurface = colorResource(id = R.color.trv_juri_700),
    primary =Color.Black,
//    secondaryVariant = colorResource(id = R.color.trv_blue_700),
)

private fun createTypography() = AppTypography(
    display1 = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
    ),
    display2 = TextStyle(
        fontSize = 20.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
    ),
    heading1 = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 20.sp,
    ),
    heading2 = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 20.sp,
    ),

    caption1 = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 14.sp,
    ),
    body1 = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 20.sp,
    ),
    button = TextStyle(
        letterSpacing = 0.sp,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    ),
)
