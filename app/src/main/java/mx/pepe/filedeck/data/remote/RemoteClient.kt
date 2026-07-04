package mx.pepe.filedeck.data.remote

import mx.pepe.filedeck.domain.model.FileNode
import java.io.File

/** Transport-agnostic remote filesystem client. One impl per [RemoteProtocol]. */
interface RemoteClient {
    suspend fun connect(conn: RemoteConnection)
    suspend fun list(path: String): List<FileNode>
    suspend fun download(remotePath: String, dest: File, onProgress: (Long) -> Unit = {})
    suspend fun upload(src: File, remotePath: String, onProgress: (Long) -> Unit = {})
    suspend fun disconnect()

    companion object {
        /** Factory: functional FTP/FTPS, the rest are clearly-marked stubs. */
        fun forProtocol(protocol: RemoteProtocol): RemoteClient = when (protocol) {
            RemoteProtocol.FTP, RemoteProtocol.FTPS -> FtpClient(secure = protocol == RemoteProtocol.FTPS)
            else -> UnsupportedRemoteClient(protocol)
        }
    }
}

/** Placeholder for protocols not yet wired (SFTP/SMB/WebDAV/Drive). */
class UnsupportedRemoteClient(private val protocol: RemoteProtocol) : RemoteClient {
    private fun fail(): Nothing =
        throw NotImplementedError("${protocol.name} aún no está implementado (stub tras RemoteClient).")
    override suspend fun connect(conn: RemoteConnection) = fail()
    override suspend fun list(path: String) = fail()
    override suspend fun download(remotePath: String, dest: File, onProgress: (Long) -> Unit) = fail()
    override suspend fun upload(src: File, remotePath: String, onProgress: (Long) -> Unit) = fail()
    override suspend fun disconnect() {}
}
