package mx.pepe.filedeck.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.ui.components.FileRow
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@Composable
fun FavoritesScreen(vm: AppViewModel) {
    val c = FileDeckTheme.colors
    val favorites by vm.favoritesRepo.favorites.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 4.dp)) {
        if (favorites.isEmpty()) EmptyHint("— sin favoritos —")
        favorites.forEach { node ->
            FileRow(
                node = node,
                subtitle = favMeta(node),
                onClick = { vm.openFolder(node) },
                trailing = { Text("★", color = c.accent, fontSize = 15.sp) },
            )
        }
    }
}

internal fun favMeta(node: FileNode): String {
    val dir = node.path.substringBeforeLast('/', "")
    return if (node.isDir) "$dir · carpeta" else "$dir · ${node.readableSize}"
}
