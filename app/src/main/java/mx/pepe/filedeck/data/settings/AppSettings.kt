package mx.pepe.filedeck.data.settings

/** Search/index strategy — the runtime-swappable piece configured in Ajustes. */
enum class EngineId(val label: String, val hint: String) {
    RUST_FTS("Rust · índice FTS5", "walk nativo + SQLite full-text"),
    MEDIASTORE("MediaStore", "índice del sistema · solo medios");

    companion object {
        fun fromName(name: String?): EngineId =
            entries.firstOrNull { it.name == name } ?: RUST_FTS
    }
}

enum class ThemeMode { LIGHT, DARK }

enum class SortOrder(val label: String) {
    NAME("Nombre"), DATE("Fecha"), SIZE("Tamaño"), TYPE("Tipo")
}

/** Everything persisted in DataStore. Accent is stored as an ARGB hex string. */
data class AppSettings(
    val theme: ThemeMode = ThemeMode.DARK,
    val accent: String = "#3B82F6",
    val engine: EngineId = EngineId.RUST_FTS,
    val sort: SortOrder = SortOrder.NAME,
    val showHidden: Boolean = false,
    val thumbnails: Boolean = true,
    val fingerprint: Boolean = true,
) {
    companion object {
        /** Accent swatches offered in Ajustes (from the design). */
        val ACCENTS = listOf("#3B82F6", "#2563EB", "#0891B2", "#7C3AED", "#16A34A")
    }
}
