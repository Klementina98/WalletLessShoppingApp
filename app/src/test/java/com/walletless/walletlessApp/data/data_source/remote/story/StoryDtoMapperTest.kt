package com.walletless.walletlessApp.data.data_source.remote.story

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class StoryDtoMapperTest {

    private fun dto(
        imageUrl: String = "https://cdn.example.com/a.webp",
        scheduleDate: Double = 100.0,
        expirationDate: Double = 200.0,
        promotionUrl: String? = "https://shop.example.com/offer"
    ) = StoryDTO(imageUrl, scheduleDate, expirationDate, promotionUrl)

    @Test
    fun validRecord_isMapped() {
        val story = dto().toDomainModel("s1", "m1")

        assertEquals("s1", story?.id)
        assertEquals("m1", story?.merchantId)
        assertEquals("https://cdn.example.com/a.webp", story?.imageUrl)
        assertEquals(100_000L, story?.startsAt)
        assertEquals(200_000L, story?.expiresAt)
        assertEquals(0, story?.order)
        assertEquals("https://shop.example.com/offer", story?.linkUrl)
    }

    @Test
    fun secondsWithDecimals_areConvertedToMilliseconds() {
        // values copied from a real record written by the merchant app
        val story = dto(scheduleDate = 1696946200.494145, expirationDate = 1697032600.494151)
            .toDomainModel("s", "m")

        assertEquals(1696946200494L, story?.startsAt)
        assertEquals(1697032600494L, story?.expiresAt)
    }

    @Test
    fun defaultRecord_isRejected() {
        assertNull(StoryDTO().toDomainModel("s1", "m1"))
    }

    @Test
    fun invalidDates_areRejected() {
        assertNull(dto(scheduleDate = Double.NaN).toDomainModel("s", "m"))
        assertNull(dto(expirationDate = Double.NaN).toDomainModel("s", "m"))
        assertNull(dto(expirationDate = Double.POSITIVE_INFINITY).toDomainModel("s", "m"))
        assertNull(dto(scheduleDate = -1.0).toDomainModel("s", "m"))
        assertNull(dto(expirationDate = -5.0).toDomainModel("s", "m"))
    }

    @Test
    fun invalidTimeWindow_isRejected() {
        assertNull(dto(scheduleDate = 200.0, expirationDate = 200.0).toDomainModel("s", "m"))
        assertNull(dto(scheduleDate = 300.0, expirationDate = 200.0).toDomainModel("s", "m"))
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
    fun imageFromFirebaseStorage_isAccepted() {
        // same shape as the images the merchant app uploads (port 443 and a query string)
        val url = "https://firebasestorage.googleapis.com:443/v0/b/app.appspot.com/o/uid%2Fstory.jpg?alt=media&token=placeholder"
        assertNotNull(dto(imageUrl = url).toDomainModel("s", "m"))
    }

    @Test
    fun badLink_isDroppedButTheStoryIsKept() {
        listOf("http://shop.example.com", "javascript:alert(1)", "intent://x#Intent;end", "", "https://")
            .forEach { link ->
                val story = dto(promotionUrl = link).toDomainModel("s", "m")
                assertNotNull("story kept for link '$link'", story)
                assertNull("link dropped for '$link'", story?.linkUrl)
            }
    }

    @Test
    fun missingLink_isFine() {
        assertNull(dto(promotionUrl = null).toDomainModel("s", "m")?.linkUrl)
    }
}
