package com.walletless.walletlessApp.domain

import kotlinx.coroutines.flow.StateFlow

/** Emits the user's latest known location, or null while it is not available. */
interface UserLocationSource {
    val userLocation: StateFlow<Location?>
}
