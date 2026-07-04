package mx.pepe.filedeck.ui.nav

/** The 8 sections from the design, plus their app-bar title/subtitle. */
enum class Screen(val title: String, val subtitle: String, val drawerTag: String, val label: String) {
    HOME("FileDeck", "almacenamiento & recientes", "IN", "Inicio"),
    FILES("Archivos", "explorar almacenamiento", "FI", "Todos los archivos"),
    SEARCH("Buscar", "en todo el dispositivo", "BQ", "Buscar"),
    TRANSFER("Transferir", "enviar & recibir", "TR", "Transferir"),
    REMOTE("Remoto / FTP", "conexiones de red", "RM", "Remoto / FTP"),
    FAV("Favoritos", "acceso rápido", "FV", "Favoritos"),
    PRIVATE("Archivos privados", "bóveda cifrada", "PV", "Archivos privados"),
    SETTINGS("Ajustes", "preferencias", "AJ", "Ajustes"),
}

enum class ViewMode { LIST, GRID }
