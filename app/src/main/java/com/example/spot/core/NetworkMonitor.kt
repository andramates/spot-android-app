package com.example.spot.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class NetworkMonitor(context: Context) {
    private val appContext = context.applicationContext
    private val manager = requireNotNull(appContext.getSystemService(ConnectivityManager::class.java))

    fun isOnline(): Boolean {
        // SPOT intentionally treats Airplane Mode as offline, even if Wi-Fi stays on.
        if (Settings.Global.getInt(appContext.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1) {
            return false
        }
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun observe() = callbackFlow {
        val airplaneReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(isOnline())
            }
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(isOnline())
            }

            override fun onLost(network: Network) {
                trySend(isOnline())
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(isOnline())
            }
        }

        ContextCompat.registerReceiver(
            appContext,
            airplaneReceiver,
            IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED),
            ContextCompat.RECEIVER_EXPORTED
        )
        try {
            manager.registerDefaultNetworkCallback(callback)
        } catch (e: Exception) {
            appContext.unregisterReceiver(airplaneReceiver)
            throw e
        }
        trySend(isOnline())

        awaitClose {
            manager.unregisterNetworkCallback(callback)
            appContext.unregisterReceiver(airplaneReceiver)
        }
    }.distinctUntilChanged()
}
