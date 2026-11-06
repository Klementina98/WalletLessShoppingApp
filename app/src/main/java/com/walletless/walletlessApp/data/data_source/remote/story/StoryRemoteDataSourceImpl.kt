package com.walletless.walletlessApp.data.data_source.remote.story

import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.tasks.await

class StoryRemoteDataSourceImpl(
    private val storiesDB: DatabaseReference
) : StoryRemoteDataSource {

    override suspend fun getStories(merchantId: String): List<Pair<String, StoryDTO>> {
        val snapshot = storiesDB.child(merchantId).get().await()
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
}
