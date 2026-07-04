package mx.pepe.filedeck.data.search

import mx.pepe.filedeck.data.settings.EngineId
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.RecentCategory

/** What an engine can do — lets the UI adapt (e.g. hide "reindexar" for MediaStore). */
data class EngineCaps(
    val needsIndex: Boolean,
    val supportsFullTree: Boolean,
    val supportsDirectories: Boolean,
)

/** Result of a reindex pass, surfaced in Ajustes. */
data class IndexOutcome(val files: Long, val dirs: Long, val tookMs: Long) {
    companion object { val NONE = IndexOutcome(0, 0, 0) }
}

/**
 * The runtime-swappable indexing/search strategy. The whole point of the app:
 * Home/Search/Files depend only on this interface, never on a concrete engine,
 * so switching strategies in Ajustes never touches the UI.
 *
 * Implementations: [RustFtsSearchEngine] (native walk + FTS5) and
 * [MediaStoreSearchEngine] (system media index).
 */
interface SearchEngine {
    val id: EngineId
    val capabilities: EngineCaps

    /** Rebuild the index for [roots]. No-op for engines where [EngineCaps.needsIndex] is false. */
    suspend fun reindex(roots: List<String>): IndexOutcome

    /** Full-text-ish search by name/path across everything the engine can see. */
    suspend fun search(query: String, limit: Int = 200): List<FileNode>

    /** Most-recent files in [category] (TODOS = all). */
    suspend fun recents(category: RecentCategory, limit: Int = 100): List<FileNode>

    /** Release native resources, if any. */
    fun close() {}
}
