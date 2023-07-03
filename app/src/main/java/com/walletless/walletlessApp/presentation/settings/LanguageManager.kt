package com.walletless.walletlessApp.presentation.settings

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import java.util.*
object LanguageManager {
    private const val PREFERENCE_NAME = "LanguagePreference"
    private const val SELECTED_LANGUAGE = "SelectedLanguage"
    private var currentLanguage: Language? = null

    fun initialize(context: Context) {
        val sharedPreferences = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE)
        val savedLanguage = sharedPreferences.getString(SELECTED_LANGUAGE, null)

        if (savedLanguage != null) {
            currentLanguage = Language.getLanguageByCode(savedLanguage)
        } else {
            // Set the default language as English
            currentLanguage = Language.English
        }

        // Apply the language configuration
        applyLanguageConfiguration(context, currentLanguage!!.code)
    }

    private fun applyLanguageConfiguration(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val resources = context.resources
        val configuration = resources.configuration
        configuration.setLocale(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)
    }

    fun setLanguage(context: Context, languageCode: String, recreateActivity: Boolean) {
        val newLanguage = Language.getLanguageByCode(languageCode)
        if (currentLanguage != newLanguage) {
            currentLanguage = newLanguage

            val locale = Locale(languageCode)
            Locale.setDefault(locale)

            val resources = context.resources
            val configuration = resources.configuration
            configuration.setLocale(locale)
            resources.updateConfiguration(configuration, resources.displayMetrics)

            val sharedPreferences = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = sharedPreferences.edit()
            editor.putString(SELECTED_LANGUAGE, languageCode)
            editor.apply()

            if (recreateActivity) {
                (context as? Activity)?.recreate()
            }
        }
    }


    fun getCurrentLanguage(): Language {
        return currentLanguage ?: Language.English
    }
}
