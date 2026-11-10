package com.walletless.walletlessApp.data.data_source.remote.story

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseKeysTest {

    @Test
    fun plainKeys_areSafe() {
        assertTrue("4".isSafeFirebaseKey())
        assertTrue("ewDkIQJobPbeb0Sly8Qd9lcrogr1".isSafeFirebaseKey())
        assertTrue("-Nabc_DEF-123".isSafeFirebaseKey())
        assertTrue("a".repeat(128).isSafeFirebaseKey())
    }

    @Test
    fun emptyOrTooLong_isNotSafe() {
        assertFalse("".isSafeFirebaseKey())
        assertFalse("a".repeat(129).isSafeFirebaseKey())
    }

    @Test
    fun pathAndIllegalCharacters_areNotSafe() {
        listOf("users/abc", "a/b", "/", "..", "a.b", "a\$b", "a#b", "a[b", "a]b", "a b", "a\nb")
            .forEach { assertFalse("'$it' must be rejected", it.isSafeFirebaseKey()) }
    }
}
