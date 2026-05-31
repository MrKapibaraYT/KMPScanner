package org.mrkapibara.kmpscanner

expect class NetworkClient() {
    suspend fun checkPort(host: String, port: Int): Boolean
    suspend fun resolveDns(hostname: String): String?
}