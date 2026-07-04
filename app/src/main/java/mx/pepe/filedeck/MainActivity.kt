package mx.pepe.filedeck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import mx.pepe.filedeck.ui.nav.AppRoot
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val appVm: AppViewModel = hiltViewModel()
            val settings by appVm.settings.collectAsStateWithLifecycle()
            FileDeckTheme(theme = settings.theme, accentHex = settings.accent) {
                AppRoot()
            }
        }
    }
}
