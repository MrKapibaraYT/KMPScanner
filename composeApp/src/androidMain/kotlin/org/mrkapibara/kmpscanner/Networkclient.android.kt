package org.mrkapibara.kmpscanner

import android.os.Build
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket

actual class NetworkClient actual constructor() {

    actual suspend fun checkPort(host: String, port: Int): Boolean =
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), TIMEOUT_MS)
                    true
                }
            } else {
                TODO("VERSION.SDK_INT < KITKAT")
            }
        } catch (e: Exception) {
            false
        }

    actual suspend fun resolveDns(hostname: String): String? =
        try {
            InetAddress.getByName(hostname).hostAddress
        } catch (e: Exception) {
            null
        }

    companion object {
        private const val TIMEOUT_MS = 1500
    }
}