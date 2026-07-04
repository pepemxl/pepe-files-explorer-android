package mx.pepe.filedeck.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.ui.components.FileRow
import mx.pepe.filedeck.ui.components.FilterChips
import mx.pepe.filedeck.ui.components.StorageCard
import mx.pepe.filedeck.ui.nav.Screen
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(vm: AppViewModel) {
    val c = FileDeckTheme.colors
    val volumes by vm.volumes.collectAsStateWithLifecycle()
    val recents by vm.recents.collectAsStateWithLifecycle()
    val nav by vm.nav.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp),
    ) {
        SectionHeader("Almacenamiento", action = "VER TODO ›") { vm.go(Screen.FILES) }
        Row(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            volumes.forEach { vol ->
                StorageCard(
                    volume = vol,
                    onClick = { vm.openStorageInFiles(vol.id) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Recientes", trailing = "${recents.size} archivos")
        Spacer(Modifier.height(10.dp))
        FilterChips(selected = nav.filter, onSelect = vm::setFilter, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        if (recents.isEmpty()) {
            EmptyHint("— sin archivos en esta categoría —")
        } else {
            recents.forEach { node ->
                FileRow(
                    node = node,
                    subtitle = "${node.path.substringBeforeLast('/')} · ${node.readableSize}",
                    onClick = { vm.openFolder(node) },
                    trailing = { Text(shortTime(node.modifiedEpochMs), color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.sp) },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun SectionHeader(
    title: String,
    action: String? = null,
    trailing: String? = null,
    onAction: () -> Unit = {},
) {
    val c = FileDeckTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, color = c.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        when {
            action != null -> Text(
                action, color = c.accent, fontFamily = FileDeckFonts.mono, fontSize = 11.sp,
                modifier = Modifier.clickable(onClick = onAction),
            )
            trailing != null -> Text(
                trailing, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.sp,
            )
        }
    }
}

@Composable
fun EmptyHint(text: String) {
    val c = FileDeckTheme.colors
    Text(
        text, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 12.sp,
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
    )
}

private fun shortTime(epochMs: Long): String =
    if (epochMs <= 0) "—" else SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(epochMs))
