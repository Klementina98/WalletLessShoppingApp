package com.walletless.walletlessApp.domain

interface NetworkChecker {
    /** True when the device currently has an active network with internet capability. */
    suspend fun isConnected(): Boolean
}
