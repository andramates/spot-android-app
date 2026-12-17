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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class NetworkMonitor(context: Context) {
    private val appContext = context.applicationContext
    private val manager = requireNotNull(appContext.getSystemService(ConnectivityManager::class.java))

    fun isOnline(): Boolean {
        // For the offline demo, Airplane Mode is always treated as offline.
        if (Settings.Global.getInt(appContext.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1) {
            return false
        }
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun observe() = callbackFlow<Unit> {
        val airplaneReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(Unit)
            }
        }

        // Signals only: querying ConnectivityManager inside these callbacks
        // can return stale information while Android is switching networks.
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(Unit)
            }

            override fun onLost(network: Network) {
                trySend(Unit)
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(Unit)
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

        // Recheck even if the notification arrived before the default network
        // was restored. The ticker stops automatically with the collector.
        val ticker = launch {
            while (isActive) {
                trySend(Unit)
                delay(1_000L)
            }
        }

        awaitClose {
            ticker.cancel()
            manager.unregisterNetworkCallback(callback)
            appContext.unregisterReceiver(airplaneReceiver)
        }
    }
        .conflate()
        .map { isOnline() }
        .distinctUntilChanged()
        .flowOn(Dispatchers.IO)
}
