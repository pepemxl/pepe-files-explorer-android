package mx.pepe.filedeck.data.search

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import mx.pepe.filedeck.data.settings.EngineId
import mx.pepe.filedeck.data.settings.SettingsRepository
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves the active [SearchEngine] from the persisted setting and caches one
 * instance per strategy. Consumers observe [current] (or call [get]) and never
 * hard-depend on a concrete engine — that is what makes indexing swappable.
 */
@Singleton
class SearchEngineProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    settingsRepository: SettingsRepository,
) {
    private val rust: SearchEngine by lazy {
        RustFtsSearchEngine(File(context.filesDir, "index.db").absolutePath)
    }
    private val mediaStore: SearchEngine by lazy { MediaStoreSearchEngine(context) }

    fun get(id: EngineId): SearchEngine = when (id) {
        EngineId.RUST_FTS -> rust
        EngineId.MEDIASTORE -> mediaStore
    }

    /** Emits the active engine, re-emitting only when the chosen strategy changes. */
    val current: Flow<SearchEngine> = settingsRepository.settings
        .map { it.engine }
        .distinctUntilChanged()
        .map { get(it) }
}
