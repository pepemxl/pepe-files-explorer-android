package mx.pepe.filedeck.ui.nav

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.ui.screens.FavoritesScreen
import mx.pepe.filedeck.ui.screens.FilesScreen
import mx.pepe.filedeck.ui.screens.HomeScreen
import mx.pepe.filedeck.ui.screens.PrivateScreen
import mx.pepe.filedeck.ui.screens.RemoteScreen
import mx.pepe.filedeck.ui.screens.SearchScreen
import mx.pepe.filedeck.ui.screens.SettingsScreen
import mx.pepe.filedeck.ui.screens.TransferScreen
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@Composable
fun AppRoot() {
    val vm: AppViewModel = hiltViewModel()
    val nav by vm.nav.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val c = FileDeckTheme.colors

    PermissionGate(onGranted = { vm.reindex() }) {
        Box(Modifier.fillMaxSize().background(c.bg)) {
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.background(c.bg).padding(top = statusBarTop())) {
                    TopBar(
                        screen = nav.screen,
                        theme = settings.theme,
                        onMenu = vm::openDrawer,
                        onSearch = { vm.go(Screen.SEARCH) },
                        onToggleTheme = vm::toggleTheme,
                    )
                }
                Box(Modifier.weight(1f)) {
                    when (nav.screen) {
                        Screen.HOME -> HomeScreen(vm)
                        Screen.FILES -> FilesScreen(vm)
                        Screen.SEARCH -> SearchScreen(vm)
                        Screen.TRANSFER -> TransferScreen(vm)
                        Screen.REMOTE -> RemoteScreen(vm)
                        Screen.FAV -> FavoritesScreen(vm)
                        Screen.PRIVATE -> PrivateScreen(vm)
                        Screen.SETTINGS -> SettingsScreen(vm)
                    }
                }
                BottomNav(nav.screen, nav.drawerOpen, vm::go, vm::openDrawer)
            }
            if (nav.drawerOpen) {
                NavDrawer(current = nav.screen, onSelect = vm::go, onDismiss = vm::closeDrawer)
            }
        }
    }
}

/** Simple status-bar spacer so content clears the notch under edge-to-edge. */
@Composable
private fun statusBarTop() = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

// --- MANAGE_EXTERNAL_STORAGE gate ------------------------------------------

private fun hasAllFilesAccess(): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Environment.isExternalStorageManager()
    else true

@Composable
private fun PermissionGate(onGranted: () -> Unit, content: @Composable () -> Unit) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(hasAllFilesAccess()) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) granted = hasAllFilesAccess()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(granted) { if (granted) onGranted() }

    if (granted) content() else PermissionRequest {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:${context.packageName}"),
            )
            context.startActivity(intent)
        }
    }
}

@Composable
private fun PermissionRequest(onGrant: () -> Unit) {
    val c = FileDeckTheme.colors
    Column(
        modifier = Modifier.fillMaxSize().background(c.bg).padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(c.accentWeak),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Lock, null, tint = c.accent, modifier = Modifier.size(30.dp)) }
        Text(
            "Acceso a todos los archivos",
            color = c.text, fontWeight = FontWeight.Bold, fontSize = 18.sp,
            modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
        )
        Text(
            "FileDeck necesita el permiso “Acceso a todos los archivos” para explorar e indexar tu almacenamiento.",
            color = c.text2, fontSize = 13.sp, textAlign = TextAlign.Center, fontFamily = FileDeckFonts.sans,
        )
        Text(
            "Conceder permiso",
            color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            modifier = Modifier
                .padding(top = 22.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(c.accent)
                .clickable(onClick = onGrant)
                .padding(horizontal = 28.dp, vertical = 13.dp),
        )
    }
}
