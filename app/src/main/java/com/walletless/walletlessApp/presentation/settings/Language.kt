package com.walletless.walletlessApp.presentation.settings

sealed class Language(val code: String) {
    abstract val displayName: String

    object English : Language("en") {
        override val displayName: String = "English"
    }

    object Macedonian : Language("mk") {
        override val displayName: String = "Македонски"
    }

    companion object {
        fun getLanguageOptions(): List<Language> {
            return listOf(English, Macedonian)
        }

        fun getLanguageByCode(code: String): Language {
            return when (code) {
                English.code -> English
                Macedonian.code -> Macedonian
                else -> English // Default to English if the code is unrecognized
            }
        }
    }
}
