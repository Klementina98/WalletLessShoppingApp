package com.walletless.walletlessApp.data.data_source.remote.story

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class StoryDtoMapperTest {

    private fun dto(
        imageUrl: String = "https://cdn.example.com/a.webp",
        startsAt: Long = 100L,
        expiresAt: Long = 200L,
        order: Int = 1,
        linkUrl: String? = "https://shop.example.com/offer"
    ) = StoryDTO(imageUrl, startsAt, expiresAt, order, linkUrl)

    @Test
    fun validRecord_isMapped() {
        val story = dto().toDomainModel("s1", "m1")

        assertEquals("s1", story?.id)
        assertEquals("m1", story?.merchantId)
        assertEquals("https://cdn.example.com/a.webp", story?.imageUrl)
        assertEquals(100L, story?.startsAt)
        assertEquals(200L, story?.expiresAt)
        assertEquals(1, story?.order)
        assertEquals("https://shop.example.com/offer", story?.linkUrl)
    }

    @Test
    fun defaultRecord_isRejected() {
        assertNull(StoryDTO().toDomainModel("s1", "m1"))
    }

    @Test
    fun nonHttpsImage_isRejected() {
        assertNull(dto(imageUrl = "http://cdn.example.com/a.webp").toDomainModel("s", "m"))
        assertNull(dto(imageUrl = "file:///sdcard/a.webp").toDomainModel("s", "m"))
        assertNull(dto(imageUrl = "javascript:alert(1)").toDomainModel("s", "m"))
        assertNull(dto(imageUrl = "").toDomainModel("s", "m"))
        assertNull(dto(imageUrl = "   ").toDomainModel("s", "m"))
    }

    @Test
    fun malformedImageUrl_isRejected() {
        assertNull(dto(imageUrl = "https://").toDomainModel("s", "m"))
        assertNull(dto(imageUrl = "https://exa mple.com/a.webp").toDomainModel("s", "m"))
        assertNull(dto(imageUrl = "not a url").toDomainModel("s", "m"))
    }

    @Test
    fun tooLongImageUrl_isRejected() {
        val url = "https://cdn.example.com/" + "a".repeat(2100)
        assertNull(dto(imageUrl = url).toDomainModel("s", "m"))
    }

    @Test
    fun uppercaseHttpsScheme_isAccepted() {
        assertNotNull(dto(imageUrl = "HTTPS://cdn.example.com/a.webp").toDomainModel("s", "m"))
    }

    @Test
    fun invalidTimeWindow_isRejected() {
        assertNull(dto(startsAt = 200L, expiresAt = 200L).toDomainModel("s", "m"))
        assertNull(dto(startsAt = 300L, expiresAt = 200L).toDomainModel("s", "m"))
    }

    @Test
    fun badLink_isDroppedButTheStoryIsKept() {
        listOf("http://shop.example.com", "javascript:alert(1)", "intent://x#Intent;end", "", "https://")
            .forEach { link ->
                val story = dto(linkUrl = link).toDomainModel("s", "m")
                assertNotNull("story kept for link '$link'", story)
                assertNull("link dropped for '$link'", story?.linkUrl)
            }
    }

    @Test
    fun missingLink_isFine() {
        assertNull(dto(linkUrl = null).toDomainModel("s", "m")?.linkUrl)
    }
}
