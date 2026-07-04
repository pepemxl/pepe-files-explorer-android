package mx.pepe.filedeck.data.remote

import java.util.UUID

enum class RemoteProtocol(val tag: String, val defaultPort: Int, val implemented: Boolean) {
    FTP("FTP", 21, true),
    FTPS("FTPS", 990, true),
    SFTP("SFTP", 22, false),
    SMB("SMB", 445, false),
    WEBDAV("DAV", 443, false),
    DRIVE("GD", 0, false),
}

/** A saved remote endpoint shown on the Remoto screen. */
data class RemoteConnection(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val protocol: RemoteProtocol,
    val host: String,
    val port: Int = protocol.defaultPort,
    val username: String = "",
    val password: String = "",
    val connected: Boolean = false,
) {
    val address: String
        get() = when (protocol) {
            RemoteProtocol.DRIVE -> username
            else -> "${protocol.name.lowercase()}://$host${if (port > 0) ":$port" else ""}"
        }
    val statusLabel: String get() = if (connected) "Conectado" else "Desconectado"
}
