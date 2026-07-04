package mx.pepe.filedeck.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.FileType
import mx.pepe.filedeck.domain.model.RecentCategory
import org.apache.commons.net.ftp.FTPClient
import org.apache.commons.net.ftp.FTPFile
import org.apache.commons.net.ftp.FTPReply
import org.apache.commons.net.ftp.FTPSClient
import java.io.File
import java.io.IOException

/** Functional FTP/FTPS client backed by Apache commons-net. */
class FtpClient(private val secure: Boolean) : RemoteClient {

    private val ftp: FTPClient = if (secure) FTPSClient() else FTPClient()

    override suspend fun connect(conn: RemoteConnection) = withContext(Dispatchers.IO) {
        ftp.connect(conn.host, conn.port)
        if (!FTPReply.isPositiveCompletion(ftp.replyCode)) {
            ftp.disconnect()
            throw IOException("FTP rechazó la conexión: ${ftp.replyCode}")
        }
        val ok = ftp.login(conn.username.ifEmpty { "anonymous" }, conn.password)
        if (!ok) throw IOException("Credenciales FTP inválidas")
        ftp.enterLocalPassiveMode()
        ftp.setFileType(FTPClient.BINARY_FILE_TYPE)
    }

    override suspend fun list(path: String): List<FileNode> = withContext(Dispatchers.IO) {
        ftp.listFiles(path).orEmpty().map { it.toNode(path) }
    }

    override suspend fun download(remotePath: String, dest: File, onProgress: (Long) -> Unit) =
        withContext(Dispatchers.IO) {
            dest.outputStream().use { out ->
                ftp.retrieveFileStream(remotePath)?.use { input ->
                    val buf = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        total += n
                        onProgress(total)
                    }
                }
                ftp.completePendingCommand()
            }
            Unit
        }

    override suspend fun upload(src: File, remotePath: String, onProgress: (Long) -> Unit) =
        withContext(Dispatchers.IO) {
            src.inputStream().use { input ->
                ftp.storeFile(remotePath, input)
            }
            onProgress(src.length())
        }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        runCatching { if (ftp.isConnected) { ftp.logout(); ftp.disconnect() } }
        Unit
    }

    private fun FTPFile.toNode(parent: String): FileNode {
        val type = if (isDirectory) FileType.DIR else FileType.fromExtension(name, false)
        return FileNode(
            name = name,
            path = "$parent/$name".replace("//", "/"),
            sizeBytes = size,
            modifiedEpochMs = timestamp?.timeInMillis ?: 0L,
            type = type,
            category = RecentCategory.OTROS,
            isDir = isDirectory,
        )
    }
}
