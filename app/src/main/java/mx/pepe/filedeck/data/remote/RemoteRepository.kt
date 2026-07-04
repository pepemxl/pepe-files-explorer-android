package mx.pepe.filedeck.data.remote

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory store of saved remote connections. Seeded with the sample set from
 * the design; add persistence (encrypted DataStore) later without touching the UI.
 */
@Singleton
class RemoteRepository @Inject constructor() {

    private val _connections = MutableStateFlow(sample())
    val connections: StateFlow<List<RemoteConnection>> = _connections.asStateFlow()

    fun add(conn: RemoteConnection) = _connections.update { it + conn }

    fun remove(id: String) = _connections.update { list -> list.filterNot { it.id == id } }

    private fun sample() = listOf(
        RemoteConnection(name = "Servidor FTP Oficina", protocol = RemoteProtocol.FTP,
            host = "192.168.1.10", port = 21, connected = true),
        RemoteConnection(name = "NAS Casa", protocol = RemoteProtocol.SMB,
            host = "192.168.1.5", connected = false),
        RemoteConnection(name = "Nextcloud", protocol = RemoteProtocol.WEBDAV,
            host = "cloud.midominio.mx", connected = true),
        RemoteConnection(name = "Drive Trabajo", protocol = RemoteProtocol.DRIVE,
            host = "", username = "trabajo@gmail.com", connected = true),
    )
}
