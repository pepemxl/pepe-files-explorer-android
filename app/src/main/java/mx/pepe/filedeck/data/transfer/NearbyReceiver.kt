package mx.pepe.filedeck.data.transfer

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.net.ServerSocket
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Minimal LAN receiver: opens a TCP socket and writes each incoming stream to
 * [destDir]. A functional base for "Recibir" — the framing/handshake protocol
 * (device discovery, filename negotiation) is intentionally simple and marked
 * for extension.
 */
@Singleton
class NearbyReceiver @Inject constructor() {

    private var job: Job? = null
    var port: Int = 0
        private set

    fun start(scope: CoroutineScope, destDir: File, onFile: (File) -> Unit) {
        if (job?.isActive == true) return
        job = scope.launch(Dispatchers.IO) {
            ServerSocket(0).use { server ->
                port = server.localPort
                while (isActive) {
                    val socket = server.accept()
                    val out = File(destDir, "recibido_${System.currentTimeMillis()}.bin")
                    socket.use { s ->
                        s.getInputStream().use { input ->
                            out.outputStream().use { fout -> input.copyTo(fout) }
                        }
                    }
                    onFile(out)
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
