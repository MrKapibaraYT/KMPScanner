package org.mrkapibara.kmpscanner

import platform.Foundation.NSHost

actual class NetworkClient actual constructor() {

    actual suspend fun checkPort(host: String, port: Int): Boolean =
        try {
            // Basic reachability check via NSHost
            val host = NSHost.hostWithName(host)
            host?.addresses?.isNotEmpty() == true
        } catch (e: Exception) {
            false
        }

    actual suspend fun resolveDns(hostname: String): String? =
        try {
            NSHost.hostWithName(hostname)?.addresses?.firstOrNull() as? String
        } catch (e: Exception) {
            null
        }
}