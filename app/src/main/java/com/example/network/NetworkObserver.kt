package com.example.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NetworkType(val displayLabel: String) {
    WIFI("Wi-Fi"),
    MOBILE("Mobile Data"),
    ETHERNET("Ethernet"),
    VPN("VPN"),
    OTHER("Network"),
    NONE("Offline")
}

enum class ConnectionStatus(val displayLabel: String) {
    CONNECTED("Connected"),
    NO_INTERNET("No Internet"),
    DISCONNECTED("Disconnected")
}

data class NetworkInfo(
    val type: NetworkType = NetworkType.NONE,
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED
) {
    val isConnected: Boolean get() = status == ConnectionStatus.CONNECTED
}

class NetworkObserver(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _networkInfo = MutableStateFlow(readCurrentNetworkInfo())
    val networkInfo: StateFlow<NetworkInfo> = _networkInfo.asStateFlow()

    private var isRegistered = false

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshNow()
        }

        override fun onLost(network: Network) {
            refreshNow()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            _networkInfo.value = mapCapabilities(networkCapabilities)
        }

        override fun onUnavailable() {
            _networkInfo.value = NetworkInfo(NetworkType.NONE, ConnectionStatus.DISCONNECTED)
        }
    }

    fun startObserving() {
        if (isRegistered) return
        val cm = connectivityManager ?: return
        refreshNow()
        runCatching {
            cm.registerDefaultNetworkCallback(networkCallback)
            isRegistered = true
        }
    }

    fun stopObserving() {
        if (!isRegistered) return
        val cm = connectivityManager ?: return
        runCatching {
            cm.unregisterNetworkCallback(networkCallback)
        }
        isRegistered = false
    }

    fun refreshNow(): NetworkInfo {
        val current = readCurrentNetworkInfo()
        _networkInfo.value = current
        return current
    }

    private fun readCurrentNetworkInfo(): NetworkInfo {
        val cm = connectivityManager ?: return NetworkInfo()
        return runCatching {
            val activeNetwork = cm.activeNetwork ?: return NetworkInfo()
            val caps = cm.getNetworkCapabilities(activeNetwork) ?: return NetworkInfo()
            mapCapabilities(caps)
        }.getOrDefault(NetworkInfo())
    }

    private fun mapCapabilities(caps: NetworkCapabilities): NetworkInfo {
        val type = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.MOBILE
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkType.VPN
            else -> NetworkType.OTHER
        }

        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val status = when {
            hasInternet && isValidated -> ConnectionStatus.CONNECTED
            hasInternet -> ConnectionStatus.NO_INTERNET
            else -> ConnectionStatus.DISCONNECTED
        }

        return NetworkInfo(type = type, status = status)
    }
}
