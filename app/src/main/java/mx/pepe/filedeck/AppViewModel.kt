package mx.pepe.filedeck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.pepe.filedeck.data.remote.RemoteRepository
import mx.pepe.filedeck.data.search.IndexOutcome
import mx.pepe.filedeck.data.search.SearchEngine
import mx.pepe.filedeck.data.search.SearchEngineProvider
import mx.pepe.filedeck.data.settings.AppSettings
import mx.pepe.filedeck.data.settings.EngineId
import mx.pepe.filedeck.data.settings.SettingsRepository
import mx.pepe.filedeck.data.settings.SortOrder
import mx.pepe.filedeck.data.settings.ThemeMode
import mx.pepe.filedeck.data.storage.DirectoryLister
import mx.pepe.filedeck.data.storage.FavoritesRepository
import mx.pepe.filedeck.data.storage.StorageRepository
import mx.pepe.filedeck.data.transfer.TransferManager
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.RecentCategory
import mx.pepe.filedeck.domain.model.StorageVolume
import mx.pepe.filedeck.ui.nav.Screen
import mx.pepe.filedeck.ui.nav.ViewMode
import javax.inject.Inject

/** Central UI state, mirroring the single state machine in the design. */
data class NavState(
    val screen: Screen = Screen.HOME,
    val filter: RecentCategory = RecentCategory.TODOS,
    val storageId: String = "internal",
    val view: ViewMode = ViewMode.LIST,
    val query: String = "",
    val drawerOpen: Boolean = false,
    val currentPath: String? = null,
    val lastIndex: IndexOutcome? = null,
    val indexing: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class AppViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val engines: SearchEngineProvider,
    private val storageRepo: StorageRepository,
    private val lister: DirectoryLister,
    val remoteRepo: RemoteRepository,
    val transfers: TransferManager,
    val favoritesRepo: FavoritesRepository,
) : ViewModel() {

    private val _nav = MutableStateFlow(NavState())
    val nav: StateFlow<NavState> = _nav.asStateFlow()

    val settings: StateFlow<AppSettings> = settingsRepo.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val engine: StateFlow<SearchEngine?> = engines.current
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val volumes: StateFlow<List<StorageVolume>> =
        MutableStateFlow<List<StorageVolume>>(emptyList()).also { flow ->
            viewModelScope.launch { flow.value = storageRepo.volumes() }
        }.asStateFlow()

    /** Recents for the active filter + engine. */
    val recents: StateFlow<List<FileNode>> =
        combine(_nav.map { it.filter }.distinctUntilChanged(), engine) { f, e -> f to e }
            .flatMapLatest { (f, e) ->
                flow { emit(e?.let { runCatching { it.recents(f) }.getOrDefault(emptyList()) } ?: emptyList()) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Search results, debounced. */
    val searchResults: StateFlow<List<FileNode>> =
        combine(_nav.map { it.query }.distinctUntilChanged().debounce(250), engine) { q, e -> q to e }
            .flatMapLatest { (q, e) ->
                flow {
                    emit(if (q.isBlank() || e == null) emptyList()
                    else runCatching { e.search(q) }.getOrDefault(emptyList()))
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Files listing for the current directory (or the selected volume root). */
    val listing: StateFlow<List<FileNode>> =
        combine(_nav, settings, volumes) { nav, s, vols ->
            val path = nav.currentPath ?: vols.firstOrNull { it.id == nav.storageId }?.rootPath
            Triple(path, s.sort, s.showHidden)
        }.distinctUntilChanged().flatMapLatest { (path, sort, hidden) ->
            flow {
                emit(if (path == null) emptyList()
                else runCatching { lister.list(path, sort, hidden) }.getOrDefault(emptyList()))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentVolume: StateFlow<StorageVolume?> =
        combine(_nav.map { it.storageId }, volumes) { id, vols -> vols.firstOrNull { it.id == id } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ---- Navigation actions ----
    fun go(screen: Screen) = _nav.update { it.copy(screen = screen, drawerOpen = false) }
    fun openDrawer() = _nav.update { it.copy(drawerOpen = true) }
    fun closeDrawer() = _nav.update { it.copy(drawerOpen = false) }
    fun setFilter(c: RecentCategory) = _nav.update { it.copy(filter = c) }
    fun setStorage(id: String) = _nav.update { it.copy(storageId = id, currentPath = null) }
    fun setView(v: ViewMode) = _nav.update { it.copy(view = v) }
    fun setQuery(q: String) = _nav.update { it.copy(query = q) }
    fun openFolder(node: FileNode) {
        if (node.isDir) _nav.update { it.copy(screen = Screen.FILES, currentPath = node.path) }
    }
    fun openStorageInFiles(id: String) =
        _nav.update { it.copy(screen = Screen.FILES, storageId = id, currentPath = null) }

    // ---- Settings actions ----
    fun toggleTheme() = viewModelScope.launch {
        settingsRepo.setTheme(if (settings.value.theme == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK)
    }
    fun setTheme(t: ThemeMode) = viewModelScope.launch { settingsRepo.setTheme(t) }
    fun setAccent(hex: String) = viewModelScope.launch { settingsRepo.setAccent(hex) }
    fun setEngine(id: EngineId) = viewModelScope.launch { settingsRepo.setEngine(id) }
    fun setSort(s: SortOrder) = viewModelScope.launch { settingsRepo.setSort(s) }
    fun setHidden(v: Boolean) = viewModelScope.launch { settingsRepo.setHidden(v) }
    fun setThumbnails(v: Boolean) = viewModelScope.launch { settingsRepo.setThumbnails(v) }
    fun setFingerprint(v: Boolean) = viewModelScope.launch { settingsRepo.setFingerprint(v) }

    /** Rebuild the native index over the available storage roots. */
    fun reindex() = viewModelScope.launch {
        val e = engine.value ?: return@launch
        if (!e.capabilities.needsIndex) return@launch
        _nav.update { it.copy(indexing = true) }
        val roots = storageRepo.volumes().map { it.rootPath }
        val outcome = runCatching { e.reindex(roots) }.getOrDefault(IndexOutcome.NONE)
        _nav.update { it.copy(indexing = false, lastIndex = outcome) }
    }

    override fun onCleared() {
        engine.value?.close()
    }
}
