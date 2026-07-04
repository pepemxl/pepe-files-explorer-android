package mx.pepe.filedeck.data.storage

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.pepe.filedeck.data.settings.SortOrder
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.FileType
import mx.pepe.filedeck.domain.model.RecentCategory
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Lists a single directory level (the Files browser) directly off the filesystem. */
@Singleton
class DirectoryLister @Inject constructor() {

    suspend fun list(
        path: String,
        sort: SortOrder,
        showHidden: Boolean,
    ): List<FileNode> = withContext(Dispatchers.IO) {
        val dir = File(path)
        val children = dir.listFiles()?.asList().orEmpty()
            .filter { showHidden || !it.name.startsWith(".") }
            .map { it.toNode() }

        // Directories first, then apply the chosen ordering.
        val comparator = when (sort) {
            SortOrder.NAME -> compareBy { it.name.lowercase() }
            SortOrder.DATE -> compareByDescending<FileNode> { it.modifiedEpochMs }
            SortOrder.SIZE -> compareByDescending<FileNode> { it.sizeBytes }
            SortOrder.TYPE -> compareBy { it.type.code }
        }
        children.sortedWith(compareByDescending<FileNode> { it.isDir }.then(comparator))
    }

    private fun File.toNode(): FileNode {
        val type = FileType.fromExtension(name, isDirectory)
        return FileNode(
            name = name,
            path = absolutePath,
            sizeBytes = if (isDirectory) 0 else length(),
            modifiedEpochMs = lastModified(),
            type = type,
            category = RecentCategory.OTROS,
            isDir = isDirectory,
        )
    }
}
