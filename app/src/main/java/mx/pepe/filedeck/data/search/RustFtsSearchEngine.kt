package mx.pepe.filedeck.data.search

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.pepe.filedeck.data.settings.EngineId
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.FileType
import mx.pepe.filedeck.domain.model.RecentCategory
import mx.pepe.filedeck.rust.FileEntry
import mx.pepe.filedeck.rust.Indexer

/**
 * Wraps the native `filedeck-core` [Indexer] (walk + rayon + SQLite FTS5).
 * This is the CPU-intensive engine implemented in Rust; Kotlin only marshals.
 *
 * [Indexer] and [FileEntry] are UniFFI-generated (package mx.pepe.filedeck.rust)
 * and appear after `cargoBuild` + `generateUniffiBindings` run during the build.
 *
 * @param dbPath absolute path to the index db in app-private storage.
 */
class RustFtsSearchEngine(private val dbPath: String) : SearchEngine {

    override val id = EngineId.RUST_FTS
    override val capabilities = EngineCaps(
        needsIndex = true,
        supportsFullTree = true,
        supportsDirectories = true,
    )

    // The native handle is cheap to keep open; created lazily on first use.
    private val indexer: Indexer by lazy { Indexer(dbPath) }

    override suspend fun reindex(roots: List<String>): IndexOutcome = withContext(Dispatchers.IO) {
        val stats = indexer.reindex(roots)
        IndexOutcome(
            files = stats.files.toLong(),
            dirs = stats.dirs.toLong(),
            tookMs = stats.tookMs.toLong(),
        )
    }

    override suspend fun search(query: String, limit: Int): List<FileNode> =
        withContext(Dispatchers.IO) {
            indexer.search(query, limit.toUInt()).map { it.toNode() }
        }

    override suspend fun recents(category: RecentCategory, limit: Int): List<FileNode> =
        withContext(Dispatchers.IO) {
            indexer.recents(category.key, limit.toUInt()).map { it.toNode() }
        }

    override fun close() {
        runCatching { indexer.destroy() }
    }

    private fun FileEntry.toNode(): FileNode {
        val type = FileType.fromCode(kind)
        return FileNode(
            name = name,
            path = path,
            sizeBytes = size.toLong(),
            modifiedEpochMs = mtime,
            type = type,
            category = RecentCategory.fromKey(category),
            isDir = type == FileType.DIR,
        )
    }
}
