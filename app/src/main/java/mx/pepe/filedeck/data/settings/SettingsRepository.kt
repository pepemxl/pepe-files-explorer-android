package mx.pepe.filedeck.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filedeck_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val ACCENT = stringPreferencesKey("accent")
        val ENGINE = stringPreferencesKey("engine")
        val SORT = stringPreferencesKey("sort")
        val HIDDEN = booleanPreferencesKey("show_hidden")
        val THUMBS = booleanPreferencesKey("thumbnails")
        val FINGERPRINT = booleanPreferencesKey("fingerprint")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            theme = runCatching { ThemeMode.valueOf(p[Keys.THEME] ?: "DARK") }.getOrDefault(ThemeMode.DARK),
            accent = p[Keys.ACCENT] ?: AppSettings().accent,
            engine = EngineId.fromName(p[Keys.ENGINE]),
            sort = runCatching { SortOrder.valueOf(p[Keys.SORT] ?: "NAME") }.getOrDefault(SortOrder.NAME),
            showHidden = p[Keys.HIDDEN] ?: false,
            thumbnails = p[Keys.THUMBS] ?: true,
            fingerprint = p[Keys.FINGERPRINT] ?: true,
        )
    }

    suspend fun setTheme(theme: ThemeMode) = edit { it[Keys.THEME] = theme.name }
    suspend fun setAccent(hex: String) = edit { it[Keys.ACCENT] = hex }
    suspend fun setEngine(engine: EngineId) = edit { it[Keys.ENGINE] = engine.name }
    suspend fun setSort(sort: SortOrder) = edit { it[Keys.SORT] = sort.name }
    suspend fun setHidden(v: Boolean) = edit { it[Keys.HIDDEN] = v }
    suspend fun setThumbnails(v: Boolean) = edit { it[Keys.THUMBS] = v }
    suspend fun setFingerprint(v: Boolean) = edit { it[Keys.FINGERPRINT] = v }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit(block)
    }
}
