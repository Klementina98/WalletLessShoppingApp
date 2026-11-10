package com.walletless.walletlessApp.data.data_source.remote.story

import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.tasks.await

/**
 * Reads the stories a merchant published with the WalletLessMerchant app. The catalogue entry
 * `MKD/{merchantId}/merchantId` holds the merchant's user id, and the stories are under
 * `storyCollections/{merchantUid}/stories`.
 */
class StoryRemoteDataSourceImpl(
    private val catalogueDB: DatabaseReference,
    private val storyCollectionsDB: DatabaseReference
) : StoryRemoteDataSource {

    override suspend fun getStories(merchantId: String): List<Pair<String, StoryDTO>> {
        if (!merchantId.isSafeFirebaseKey()) return emptyList()

        val merchantUid = readMerchantUid(merchantId)
        if (merchantUid == null || !merchantUid.isSafeFirebaseKey()) return emptyList()

        val snapshot = storyCollectionsDB.child(merchantUid).child(STORIES_NODE).get().await()
        return snapshot.children.mapNotNull { child ->
            val key = child.key ?: return@mapNotNull null
            val story = try {
                child.getValue(StoryDTO::class.java)
            } catch (e: DatabaseException) {
                null // malformed record (for example a field of the wrong type): skip it
            }
            story?.let { key to it }
        }
    }

    private suspend fun readMerchantUid(merchantId: String): String? {
        val snapshot = catalogueDB.child(merchantId).child(MERCHANT_UID_FIELD).get().await()
        return try {
            snapshot.getValue(String::class.java)
        } catch (e: DatabaseException) {
            null // not a string: treat as not linked
        }
    }

    private companion object {
        const val MERCHANT_UID_FIELD = "merchantId"
        const val STORIES_NODE = "stories"
    }
}
