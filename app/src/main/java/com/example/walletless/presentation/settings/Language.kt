package com.example.walletless.presentation.settings

sealed class Language(val code: String, var displayName: String) {
    object English : Language("en", "English")
    object Macedonian : Language("mk", "Macedonian")
}
