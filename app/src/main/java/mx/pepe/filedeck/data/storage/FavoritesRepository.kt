package mx.pepe.filedeck.data.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.FileType
import mx.pepe.filedeck.domain.model.RecentCategory
import javax.inject.Inject
import javax.inject.Singleton

/** Favorites + private-vault listings. In-memory, seeded from the design sample. */
@Singleton
class FavoritesRepository @Inject constructor() {

    private val _favorites = MutableStateFlow(sampleFavorites())
    val favorites: StateFlow<List<FileNode>> = _favorites.asStateFlow()

    private val _privates = MutableStateFlow(samplePrivates())
    val privates: StateFlow<List<FileNode>> = _privates.asStateFlow()

    fun toggleFavorite(node: FileNode) = _favorites.update { list ->
        if (list.any { it.path == node.path }) list.filterNot { it.path == node.path }
        else list + node
    }

    fun isFavorite(path: String): Boolean = _favorites.value.any { it.path == path }

    private fun sampleFavorites() = listOf(
        FileNode("Contrato_2026.pdf", "/Documents/Contrato_2026.pdf", 820_000, 0, FileType.PDF, RecentCategory.DOCUMENTOS, false),
        FileNode("Camera", "/DCIM/Camera", 0, 0, FileType.DIR, RecentCategory.OTROS, true),
        FileNode("manual_router.pdf", "/Download/manual_router.pdf", 3_200_000, 0, FileType.PDF, RecentCategory.DESCARGAS, false),
        FileNode("podcast_ep12.m4a", "/Music/podcast_ep12.m4a", 42_000_000, 0, FileType.M4A, RecentCategory.MUSICA, false),
    )

    private fun samplePrivates() = listOf(
        FileNode("fotos_privadas", "/vault/fotos_privadas", 0, 0, FileType.DIR, RecentCategory.OTROS, true),
        FileNode("documentos_banco.pdf", "/vault/documentos_banco.pdf", 1_400_000, 0, FileType.PDF, RecentCategory.DOCUMENTOS, false),
        FileNode("notas_personales.txt", "/vault/notas_personales.txt", 6_000, 0, FileType.TXT, RecentCategory.DOCUMENTOS, false),
        FileNode("passwords.kdbx", "/vault/passwords.kdbx", 22_000, 0, FileType.TXT, RecentCategory.DOCUMENTOS, false),
    )
}
