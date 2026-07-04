package mx.pepe.filedeck.domain.model

/** Recents filter chips from the design. [key] matches the Rust `category` value. */
enum class RecentCategory(val key: String, val label: String) {
    TODOS("todos", "Todos"),
    IMAGENES("imagenes", "Imágenes"),
    VIDEOS("videos", "Videos"),
    DOCUMENTOS("documentos", "Documentos"),
    MUSICA("musica", "Música"),
    APK("apk", "APK"),
    BLUETOOTH("bluetooth", "Bluetooth"),
    DESCARGAS("descargas", "Descargas"),
    OTROS("otros", "Otros");

    companion object {
        private val byKey = entries.associateBy { it.key }
        fun fromKey(key: String?): RecentCategory = byKey[key] ?: OTROS

        /** The chip order shown in Home (excludes OTROS). */
        val chips: List<RecentCategory> =
            listOf(TODOS, IMAGENES, VIDEOS, DOCUMENTOS, MUSICA, APK, BLUETOOTH, DESCARGAS)
    }
}
