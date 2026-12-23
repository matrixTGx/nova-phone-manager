package com.nova.phonemanager.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class WifiInfoSnapshot(
    val isConnected: Boolean,
    val transportLabel: String,
    val linkSpeedMbps: Int?,
    val frequencyMhz: Int?,
    val rssiDbm: Int?
)

data class SpeedTestResult(
    val pingMs: Long,
    val downloadMbps: Double
)

class NetworkRepository(private val context: Context) {

    @Suppress("DEPRECATION")
    fun getWifiSnapshot(): WifiInfoSnapshot {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = cm.getNetworkCapabilities(network)
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val transport = when {
            isWifi -> "Wi-Fi"
            isCellular -> "Mobile Data"
            else -> "Offline"
        }

        if (!isWifi) {
            return WifiInfoSnapshot(isCellular, transport, null, null, null)
        }

        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val info = wm.connectionInfo
        return WifiInfoSnapshot(
            isConnected = true,
            transportLabel = transport,
            linkSpeedMbps = info?.linkSpeed,
            frequencyMhz = info?.frequency,
            rssiDbm = info?.rssi
        )
    }

    /**
     * Optional online speed test (only runs when explicitly triggered by user).
     */
    suspend fun runDownloadSpeedTest(
        testUrl: String = "https://speed.cloudflare.com/__down?bytes=5000000"
    ): SpeedTestResult = withContext(Dispatchers.IO) {
        val pingStart = System.nanoTime()
        val conn = (URL(testUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 15000
            requestMethod = "GET"
        }
        conn.connect()
        val pingMs = (System.nanoTime() - pingStart) / 1_000_000L

        val dlStart = System.nanoTime()
        var totalBytes = 0L
        val buffer = ByteArray(32 * 1024)
        conn.inputStream.use { input ->
            var read: Int
            while (input.read(buffer).also { read = it } != -1) {
                totalBytes += read
            }
        }
        conn.disconnect()

        val elapsedSec = ((System.nanoTime() - dlStart) / 1_000_000_000.0).coerceAtLeast(0.001)
        val mbps = (totalBytes * 8.0) / (elapsedSec * 1_000_000.0)
        SpeedTestResult(pingMs = pingMs, downloadMbps = mbps)
    }
}
