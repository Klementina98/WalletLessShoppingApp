package com.walletless.walletlessApp.data.data_source.remote.story

private val SAFE_KEY = Regex("[A-Za-z0-9_-]{1,128}")

/**
 * Keys read from the database (the merchant's user id) are used to build a path to read next.
 * Only plain keys are accepted, so a bad value cannot point at another node (`/`) or make
 * Firebase throw (`.`, `$`, `#`, `[`, `]`).
 */
internal fun String.isSafeFirebaseKey(): Boolean = SAFE_KEY.matches(this)
