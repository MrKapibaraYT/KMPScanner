package org.mrkapibara.kmpscanner

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class ScanTarget(
    val host: String,
    val portRange: IntRange = 1..1024
)

data class PortResult(
    val port: Int,
    val serviceName: String,
    val riskLevel: RiskLevel
)

enum class RiskLevel { LOW, MEDIUM, HIGH, CRITICAL }

class ScanRepository(
    private val networkClient: NetworkClient
) {

    fun scanTarget(target: ScanTarget): Flow<PortResult> = flow {
        for (port in COMMON_PORTS.keys) {
            if (port !in target.portRange) continue
            val isOpen = networkClient.checkPort(target.host, port)
            if (isOpen) {
                emit(
                    PortResult(
                        port        = port,
                        serviceName = COMMON_PORTS[port] ?: "Unknown",
                        riskLevel   = assessRisk(port)
                    )
                )
            }
        }
    }

    fun assessRisk(port: Int): RiskLevel = when (port) {
        23, 21       -> RiskLevel.CRITICAL  // Telnet, FTP — plaintext auth
        3389, 5900   -> RiskLevel.HIGH      // RDP, VNC — remote desktop
        22, 3306, 5432, 27017 -> RiskLevel.MEDIUM  // SSH, DBs
        80, 8080     -> RiskLevel.MEDIUM    // HTTP — no TLS
        else         -> RiskLevel.LOW
    }

    companion object {
        val COMMON_PORTS = mapOf(
            21   to "FTP",
            22   to "SSH",
            23   to "Telnet",
            25   to "SMTP",
            53   to "DNS",
            80   to "HTTP",
            443  to "HTTPS",
            3306 to "MySQL",
            3389 to "RDP",
            5432 to "PostgreSQL",
            5900 to "VNC",
            8080 to "HTTP-Alt",
            8443 to "HTTPS-Alt",
            27017 to "MongoDB"
        )
    }
}