package com.walletless.walletlessApp.presentation.loyaltyCard

import com.walletless.walletlessApp.presentation.loyaltyCard.components.normalizeWebsiteUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WebsiteUrlTest {

    @Test
    fun blankUrlReturnsNull() {
        assertNull(normalizeWebsiteUrl(""))
        assertNull(normalizeWebsiteUrl("   "))
    }

    @Test
    fun httpAndHttpsAreKept() {
        assertEquals("http://shop.mk", normalizeWebsiteUrl("http://shop.mk"))
        assertEquals("https://shop.mk/a", normalizeWebsiteUrl(" https://shop.mk/a "))
    }

    @Test
    fun missingSchemeDefaultsToHttps() {
        assertEquals("https://shop.mk", normalizeWebsiteUrl("shop.mk"))
    }

    @Test
    fun nonHttpSchemesAreRejected() {
        assertNull(normalizeWebsiteUrl("javascript:alert(1)"))
        assertNull(normalizeWebsiteUrl("intent://scan/#Intent;end"))
        assertNull(normalizeWebsiteUrl("file:///etc/hosts"))
    }
}
