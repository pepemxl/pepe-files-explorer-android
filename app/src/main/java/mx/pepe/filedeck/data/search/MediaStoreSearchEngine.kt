package mx.pepe.filedeck.data.search

import android.content.Context
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.pepe.filedeck.data.settings.EngineId
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.FileType
import mx.pepe.filedeck.domain.model.RecentCategory

/**
 * Pure-Kotlin engine backed by the system [MediaStore] index. No own index
 * (reindex is a no-op), instant for media/downloads, but only sees content the
 * system has indexed. Same [SearchEngine] contract as [RustFtsSearchEngine], so
 * swapping between them from Ajustes is transparent to the UI.
 */
class MediaStoreSearchEngine(private val context: Context) : SearchEngine {

    override val id = EngineId.MEDIASTORE
    override val capabilities = EngineCaps(
        needsIndex = false,
        supportsFullTree = false,
        supportsDirectories = false,
    )

    override suspend fun reindex(roots: List<String>): IndexOutcome = IndexOutcome.NONE

    override suspend fun search(query: String, limit: Int): List<FileNode> =
        withContext(Dispatchers.IO) {
            if (query.isBlank()) emptyList()
            else runQuery(
                selection = "${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE ?",
                args = arrayOf("%${query.trim()}%"),
                limit = limit,
            )
        }

    override suspend fun recents(category: RecentCategory, limit: Int): List<FileNode> =
        withContext(Dispatchers.IO) {
            runQuery(selection = null, args = null, limit = limit * 3)
                .filter { category == RecentCategory.TODOS || it.category == category }
                .take(limit)
        }

    private fun runQuery(selection: String?, args: Array<String>?, limit: Int): List<FileNode> {
        val uri = MediaStore.Files.getContentUri("external")
        val cols = arrayOf(
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
        )
        val order = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC LIMIT $limit"
        val out = ArrayList<FileNode>()
        context.contentResolver.query(uri, cols, selection, args, order)?.use { c ->
            val nameIdx = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val dataIdx = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
            val sizeIdx = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
            val dateIdx = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)
            while (c.moveToNext()) {
                val path = c.getString(dataIdx) ?: continue
                val name = c.getString(nameIdx) ?: path.substringAfterLast('/')
                val type = FileType.fromExtension(name, isDir = false)
                out += FileNode(
                    name = name,
                    path = path,
                    sizeBytes = c.getLong(sizeIdx),
                    modifiedEpochMs = c.getLong(dateIdx) * 1000L,
                    type = type,
                    category = categorize(path, type),
                    isDir = false,
                )
            }
        }
        return out
    }

    /** Mirrors the Rust classifier so both engines bucket files identically. */
    private fun categorize(path: String, type: FileType): RecentCategory {
        val lower = path.lowercase()
        return when {
            lower.contains("/bluetooth") -> RecentCategory.BLUETOOTH
            lower.contains("/download") -> RecentCategory.DESCARGAS
            type == FileType.IMG || type == FileType.PNG -> RecentCategory.IMAGENES
            type == FileType.VID -> RecentCategory.VIDEOS
            type == FileType.PDF || type == FileType.DOC || type == FileType.XLS || type == FileType.TXT -> RecentCategory.DOCUMENTOS
            type == FileType.MP3 || type == FileType.M4A -> RecentCategory.MUSICA
            type == FileType.APK -> RecentCategory.APK
            else -> RecentCategory.OTROS
        }
    }
}
