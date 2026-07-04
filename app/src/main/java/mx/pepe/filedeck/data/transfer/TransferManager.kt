package mx.pepe.filedeck.data.transfer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

enum class TransferDirection { SEND, RECEIVE }

data class Transfer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val peer: String,
    val direction: TransferDirection,
    val progress: Float,      // 0f..1f
    val rate: String,
    val eta: String,
)

data class NearbyDevice(val name: String, val kind: String)

/**
 * Tracks active transfers and nearby devices. Backed by [NearbyReceiver] for the
 * receive path; the send path is driven by [RemoteClient]/SAF share intents.
 */
@Singleton
class TransferManager @Inject constructor() {

    private val _transfers = MutableStateFlow(sampleTransfers())
    val transfers: StateFlow<List<Transfer>> = _transfers.asStateFlow()

    private val _devices = MutableStateFlow(sampleDevices())
    val devices: StateFlow<List<NearbyDevice>> = _devices.asStateFlow()

    fun cancel(id: String) = _transfers.update { list -> list.filterNot { it.id == id } }

    fun track(transfer: Transfer) = _transfers.update { it + transfer }

    fun updateProgress(id: String, progress: Float) = _transfers.update { list ->
        list.map { if (it.id == id) it.copy(progress = progress) else it }
    }

    private fun sampleTransfers() = listOf(
        Transfer(name = "VID_20260702.mp4", peer = "Galaxy Tab S9",
            direction = TransferDirection.SEND, progress = 0.64f, rate = "12.4 MB/s", eta = "0:18"),
        Transfer(name = "album_viaje.zip", peer = "Pixel 8",
            direction = TransferDirection.RECEIVE, progress = 0.22f, rate = "8.1 MB/s", eta = "1:42"),
    )

    private fun sampleDevices() = listOf(
        NearbyDevice("Galaxy Tab S9", "WLAN"),
        NearbyDevice("Pixel 8", "WLAN"),
        NearbyDevice("Laptop-MX", "LAN"),
    )
}
