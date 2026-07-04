package mx.pepe.filedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.StorageVolume
import mx.pepe.filedeck.ui.components.FileGridCell
import mx.pepe.filedeck.ui.components.FileRow
import mx.pepe.filedeck.ui.components.StoragePanel
import mx.pepe.filedeck.ui.nav.ViewMode
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@Composable
fun FilesScreen(vm: AppViewModel) {
    val c = FileDeckTheme.colors
    val volumes by vm.volumes.collectAsStateWithLifecycle()
    val current by vm.currentVolume.collectAsStateWithLifecycle()
    val listing by vm.listing.collectAsStateWithLifecycle()
    val nav by vm.nav.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        // Storage tabs
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(c.surface)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            volumes.forEach { vol ->
                val active = vol.id == nav.storageId
                Text(
                    "${vol.tag}  ${vol.label}",
                    color = if (active) Color.White else c.text2,
                    fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (active) c.accent else Color.Transparent)
                        .clickable { vm.setStorage(vol.id) }
                        .padding(vertical = 9.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        current?.let { StoragePanel(it) }
        Spacer(Modifier.height(14.dp))

        // Breadcrumb + view toggle
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(breadcrumb(current, nav.currentPath), color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 11.sp)
            Row(
                Modifier.clip(RoundedCornerShape(9.dp)).background(c.surface2).padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                ViewChip("Lista", nav.view == ViewMode.LIST) { vm.setView(ViewMode.LIST) }
                ViewChip("Grid", nav.view == ViewMode.GRID) { vm.setView(ViewMode.GRID) }
            }
        }
        Spacer(Modifier.height(8.dp))

        if (listing.isEmpty()) {
            EmptyHint("— carpeta vacía —")
        } else if (nav.view == ViewMode.LIST) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                listing.forEach { node ->
                    FileRow(
                        node = node,
                        subtitle = fileMeta(node),
                        onClick = { vm.openFolder(node) },
                        trailing = { Text("›", color = c.text3, fontSize = 14.sp) },
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(listing, key = { it.path }) { node ->
                    FileGridCell(node = node, onClick = { vm.openFolder(node) })
                }
            }
        }
    }
}

@Composable
private fun ViewChip(label: String, active: Boolean, onClick: () -> Unit) {
    val c = FileDeckTheme.colors
    Text(
        label,
        color = if (active) Color.White else c.text2,
        fontWeight = FontWeight.SemiBold, fontSize = 11.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) c.accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

private fun fileMeta(node: FileNode): String =
    if (node.isDir) "carpeta" else "${node.readableSize} · archivo"

private fun breadcrumb(volume: StorageVolume?, path: String?): String {
    val label = volume?.label ?: "Interno"
    if (path == null || volume == null) return "$label / raíz"
    val rel = path.removePrefix(volume.rootPath).trim('/')
    return if (rel.isEmpty()) "$label / raíz" else "$label / $rel"
}
