package mx.pepe.filedeck.domain.model

/** A single file or directory shown in lists/grids across the app. */
data class FileNode(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val modifiedEpochMs: Long,
    val type: FileType,
    val category: RecentCategory,
    val isDir: Boolean,
) {
    val readableSize: String get() = formatBytes(sizeBytes)

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes <= 0) return "0 B"
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            var value = bytes.toDouble()
            var i = 0
            while (value >= 1024 && i < units.lastIndex) {
                value /= 1024; i++
            }
            return if (i == 0) "${bytes} B" else String.format("%.1f %s", value, units[i])
        }
    }
}
