package com.gdgocwidyatama.sukiwalls.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

enum class ConnectionState { UNKNOWN, AVAILABLE, UNAVAILABLE }

/** Collected only while the UI is started; cancellation releases the system callback. */
fun observeConnectivity(context: Context): Flow<ConnectionState> = callbackFlow {
    val manager = context.getSystemService(ConnectivityManager::class.java)
    fun publish() {
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork)
        val available = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        trySend(if (available) ConnectionState.AVAILABLE else ConnectionState.UNAVAILABLE)
    }
    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = publish()
        override fun onLost(network: Network) = publish()
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) = publish()
    }
    manager.registerDefaultNetworkCallback(callback)
    publish()
    awaitClose { manager.unregisterNetworkCallback(callback) }
}.distinctUntilChanged()
