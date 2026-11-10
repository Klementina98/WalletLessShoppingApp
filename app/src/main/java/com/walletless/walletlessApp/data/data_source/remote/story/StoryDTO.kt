package com.walletless.walletlessApp.data.data_source.remote.story

import androidx.annotation.Keep
import com.google.firebase.database.IgnoreExtraProperties
import com.walletless.walletlessApp.domain.Story
import java.net.URI
import java.net.URISyntaxException
import kotlin.math.roundToLong

private const val MAX_URL_LENGTH = 2048
private const val MILLIS_PER_SECOND = 1000.0

/**
 * Firebase record at `storyCollections/{merchantUid}/stories/{storyId}`, written by the
 * WalletLessMerchant app. Dates are epoch **seconds**, possibly with decimals. Other fields of the
 * record (`id`, `isFeatured`, `pathComponent`, ...) are not used. Defaults give Firebase a no-arg
 * constructor.
 */
@Keep
@IgnoreExtraProperties
data class StoryDTO(
    val imageUrl: String = "",
    val scheduleDate: Double = 0.0,
    val expirationDate: Double = 0.0,
    val promotionUrl: String? = null
)

/**
 * Maps a record to a [Story], or returns null when it must not be shown. The record comes from
 * the database, so it is treated as untrusted: the image must be an https URL, the dates must be
 * valid numbers, and the story must have a valid time window. A link that is not https is
 * dropped, but the story is kept. [merchantId] is the catalogue id of the merchant, not the
 * merchant app's user id. The merchant app has no story order, so stories are ordered by start time.
 */
fun StoryDTO.toDomainModel(storyId: String, merchantId: String): Story? {
    val startsAt = scheduleDate.secondsToMillis() ?: return null
    val expiresAt = expirationDate.secondsToMillis() ?: return null
    if (!imageUrl.isHttpsUrl() || expiresAt <= startsAt) return null
    return Story(
        id = storyId,
        merchantId = merchantId,
        imageUrl = imageUrl,
        startsAt = startsAt,
        expiresAt = expiresAt,
        order = 0,
        linkUrl = promotionUrl?.takeIf { it.isHttpsUrl() }
    )
}

/** Epoch seconds to epoch milliseconds, or null for a value that is not a valid date. */
private fun Double.secondsToMillis(): Long? =
    if (isFinite() && this >= 0.0) (this * MILLIS_PER_SECOND).roundToLong() else null

internal fun String.isHttpsUrl(): Boolean {
    if (isBlank() || length > MAX_URL_LENGTH) return false
    return try {
        val uri = URI(this)
        uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
    } catch (e: URISyntaxException) {
        false
    }
}
