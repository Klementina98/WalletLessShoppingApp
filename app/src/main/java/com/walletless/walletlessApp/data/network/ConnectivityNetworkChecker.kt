package com.walletless.walletlessApp.data.network

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.walletless.walletlessApp.domain.NetworkChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConnectivityNetworkChecker(
    private val connectivityManager: ConnectivityManager
) : NetworkChecker {

    override suspend fun isConnected(): Boolean = withContext(Dispatchers.IO) {
        val network = connectivityManager.activeNetwork ?: return@withContext false
        connectivityManager.getNetworkCapabilities(network)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ?: false
    }
}
