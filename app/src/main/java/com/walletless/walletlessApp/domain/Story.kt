package com.walletless.walletlessApp.domain

/** One story (image) a merchant published. Times are epoch milliseconds. */
data class Story(
    val id: String,
    val merchantId: String,
    val imageUrl: String,
    val startsAt: Long,
    val expiresAt: Long,
    val order: Int,
    val linkUrl: String? = null
) {
    /**
     * Identifies this story in the seen state. The story id alone is not enough: ids are only
     * unique inside one merchant's node, so two merchants can have a story with the same id.
     */
    val seenKey: String get() = "$merchantId/$id"
}

/** The active stories of one merchant, with what is needed to show the merchant itself. */
data class MerchantStories(
    val merchantId: String,
    val name: String,
    val logoUrl: String,
    val stories: List<Story>
)
