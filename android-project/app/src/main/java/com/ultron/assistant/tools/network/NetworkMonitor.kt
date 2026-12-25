package com.ultron.assistant.tools.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats

data class NetworkTelemetry(
    val linkType: String,
    val connected: Boolean,
    val totalRxMb: Long,
    val totalTxMb: Long,
    val downstreamKbps: Int
)

class NetworkMonitor(private val context: Context) {
    fun read(): NetworkTelemetry {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork
        val caps = net?.let { cm.getNetworkCapabilities(it) }
        val type = when {
            caps == null -> "offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "5g/cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
            else -> "connected"
        }
        val rxMb = (TrafficStats.getTotalRxBytes().coerceAtLeast(0L)) / (1024L * 1024L)
        val txMb = (TrafficStats.getTotalTxBytes().coerceAtLeast(0L)) / (1024L * 1024L)
        val downKbps = caps?.linkDownstreamBandwidthKbps ?: 0
        return NetworkTelemetry(type, caps != null, rxMb, txMb, downKbps)
    }

    fun getStatusSummary(): String {
        val t = read()
        return if (!t.connected) "Device is offline."
        else "Link ${t.linkType}, capacity ${t.downstreamKbps} kbps, RX ${t.totalRxMb} MB / TX ${t.totalTxMb} MB."
    }
}
