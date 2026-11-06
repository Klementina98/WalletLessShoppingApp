package com.walletless.walletlessApp.data.data_source.remote.story

import androidx.annotation.Keep
import com.walletless.walletlessApp.domain.Story
import java.net.URI
import java.net.URISyntaxException

private const val MAX_URL_LENGTH = 2048

/** Firebase record at `stories/MKD/{merchantId}/{storyId}`. Defaults give Firebase a no-arg constructor. */
@Keep
data class StoryDTO(
    val imageUrl: String = "",
    val startsAt: Long = 0L,
    val expiresAt: Long = 0L,
    val order: Int = 0,
    val linkUrl: String? = null
)

/**
 * Maps a record to a [Story], or returns null when it must not be shown. The record comes from
 * the database, so it is treated as untrusted: the image must be an https URL, and the story must
 * have a valid time window. A link that is not https is dropped, but the story is kept.
 */
fun StoryDTO.toDomainModel(storyId: String, merchantId: String): Story? {
    if (!imageUrl.isHttpsUrl() || expiresAt <= startsAt) return null
    return Story(
        id = storyId,
        merchantId = merchantId,
        imageUrl = imageUrl,
        startsAt = startsAt,
        expiresAt = expiresAt,
        order = order,
        linkUrl = linkUrl?.takeIf { it.isHttpsUrl() }
    )
}

internal fun String.isHttpsUrl(): Boolean {
    if (isBlank() || length > MAX_URL_LENGTH) return false
    return try {
        val uri = URI(this)
        uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
    } catch (e: URISyntaxException) {
        false
    }
}
