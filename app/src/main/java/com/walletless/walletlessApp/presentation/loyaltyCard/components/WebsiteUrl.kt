package com.walletless.walletlessApp.presentation.loyaltyCard.components

/**
 * Returns a browsable http(s) URL for [raw], or null when it is blank or uses another scheme.
 * A missing scheme defaults to https.
 */
fun normalizeWebsiteUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val hasScheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(trimmed)
    val url = if (hasScheme) trimmed else "https://$trimmed"
    return if (url.startsWith("http://", ignoreCase = true) ||
        url.startsWith("https://", ignoreCase = true)
    ) url else null
}
