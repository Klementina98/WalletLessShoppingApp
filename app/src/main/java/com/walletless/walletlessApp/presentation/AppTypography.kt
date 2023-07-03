package com.walletless.walletlessApp.presentation

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle

@Immutable
data class AppTypography(
    val display1: TextStyle = TextStyle.Default,
    val display2: TextStyle = TextStyle.Default,
    val heading1: TextStyle = TextStyle.Default,
    val heading2: TextStyle = TextStyle.Default,
    val heading3: TextStyle = TextStyle.Default,
    val heading6: TextStyle = TextStyle.Default,
    val heading7: TextStyle = TextStyle.Default,
    val heading8: TextStyle = TextStyle.Default,
    val subline: TextStyle = TextStyle.Default,
    val caption1: TextStyle = TextStyle.Default,
    val caption2: TextStyle = TextStyle.Default,
    val caption3: TextStyle = TextStyle.Default,
    val caption4: TextStyle = TextStyle.Default,
    val caption5: TextStyle = TextStyle.Default,
    val body1: TextStyle = TextStyle.Default,
    val body2: TextStyle = TextStyle.Default,
    val button: TextStyle = TextStyle.Default,
)

val LocalAppTypography = staticCompositionLocalOf { AppTypography() }
