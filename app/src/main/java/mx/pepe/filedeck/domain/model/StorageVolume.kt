package mx.pepe.filedeck.domain.model

import androidx.compose.ui.graphics.Color

/** A usage segment of a storage bar (Apps/Imágenes/Vídeos/…). */
data class StorageSegment(val label: String, val fraction: Float, val color: Color)

/** An internal or SD storage volume with usage breakdown for the storage cards. */
data class StorageVolume(
    val id: String,          // "internal" | "sd"
    val tag: String,         // "INT" | "SD"
    val label: String,       // "Interno" | "Tarjeta SD"
    val rootPath: String,
    val totalBytes: Long,
    val usedBytes: Long,
    val segments: List<StorageSegment>,
    val available: Boolean = true,
) {
    val freeBytes: Long get() = (totalBytes - usedBytes).coerceAtLeast(0)
    val usedFraction: Float get() = if (totalBytes <= 0) 0f else (usedBytes.toFloat() / totalBytes)
    val usedPercent: Int get() = (usedFraction * 100).toInt()

    val usageText: String
        get() = "${FileNode.formatBytes(usedBytes)} / ${FileNode.formatBytes(totalBytes)}"
    val freeText: String get() = FileNode.formatBytes(freeBytes)
}
