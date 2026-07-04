package mx.pepe.filedeck.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.data.settings.AppSettings
import mx.pepe.filedeck.data.settings.EngineId
import mx.pepe.filedeck.data.settings.SortOrder
import mx.pepe.filedeck.data.settings.ThemeMode
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme
import mx.pepe.filedeck.ui.theme.parseHexColor

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val c = FileDeckTheme.colors
    val s by vm.settings.collectAsStateWithLifecycle()
    val nav by vm.nav.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
        Caption("APARIENCIA")
        Card {
            Text("Tema", color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.height(11.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(c.surface2).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Seg("☀ Clásico", s.theme == ThemeMode.LIGHT, Modifier.weight(1f)) { vm.setTheme(ThemeMode.LIGHT) }
                Seg("☾ Oscuro", s.theme == ThemeMode.DARK, Modifier.weight(1f)) { vm.setTheme(ThemeMode.DARK) }
            }
            Spacer(Modifier.height(16.dp))
            Text("Color de acento", color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                AppSettings.ACCENTS.forEach { hex ->
                    val selected = hex.equals(s.accent, ignoreCase = true)
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(parseHexColor(hex))
                            .border(2.dp, if (selected) c.text else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { vm.setAccent(hex) },
                    )
                }
            }
        }

        // The runtime-swappable indexing/search strategy — the core of the app.
        Caption("MOTOR DE BÚSQUEDA")
        Card {
            EngineId.entries.forEach { engine ->
                EngineOption(
                    engine = engine,
                    selected = s.engine == engine,
                    onSelect = { vm.setEngine(engine) },
                )
                if (engine != EngineId.entries.last()) Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                val stats = nav.lastIndex
                Text(
                    when {
                        nav.indexing -> "Indexando…"
                        stats != null -> "${stats.files} archivos · ${stats.dirs} carpetas · ${stats.tookMs} ms"
                        else -> "Índice no construido"
                    },
                    color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp,
                )
                Text(
                    "REINDEXAR",
                    color = if (nav.indexing) c.text3 else c.accent, fontFamily = FileDeckFonts.mono,
                    fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .border(1.dp, if (nav.indexing) c.border else c.accent, RoundedCornerShape(7.dp))
                        .clickable(enabled = !nav.indexing) { vm.reindex() }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
        }

        Caption("GENERAL")
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(14.dp)),
        ) {
            LinkRow("AZ", "Ordenar por", "orden de archivos", s.sort.label) {
                vm.setSort(SortOrder.entries[(s.sort.ordinal + 1) % SortOrder.entries.size])
            }
            Divider()
            LinkRow("ES", "Idioma", "interfaz", "Español") {}
            Divider()
            ToggleRow("OC", "Mostrar ocultos", "archivos . y .nomedia", s.showHidden) { vm.setHidden(it) }
            Divider()
            ToggleRow("TH", "Miniaturas", "vista previa de medios", s.thumbnails) { vm.setThumbnails(it) }
            Divider()
            ToggleRow("FP", "Huella digital", "desbloquear bóveda", s.fingerprint) { vm.setFingerprint(it) }
            Divider()
            LinkRow("CA", "Limpiar caché", "datos temporales", "412 MB") {}
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "FileDeck v4.2.0 · build 20260704",
            color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        )
    }
}

@Composable
private fun Caption(text: String) {
    val c = FileDeckTheme.colors
    Text(text, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 11.sp, fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    val c = FileDeckTheme.colors
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(14.dp)).padding(14.dp),
        content = content,
    )
}

@Composable
private fun Seg(label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = FileDeckTheme.colors
    Text(
        label, color = if (active) Color.White else c.text2, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp,
        textAlign = TextAlign.Center,
        modifier = modifier.clip(RoundedCornerShape(8.dp)).background(if (active) c.accent else Color.Transparent)
            .clickable(onClick = onClick).padding(vertical = 9.dp),
    )
}

@Composable
private fun EngineOption(engine: EngineId, selected: Boolean, onSelect: () -> Unit) {
    val c = FileDeckTheme.colors
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp))
            .background(if (selected) c.accentWeak else c.surface2)
            .border(1.dp, if (selected) c.accent else c.border, RoundedCornerShape(11.dp))
            .clickable(onClick = onSelect).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            Modifier.size(18.dp).clip(RoundedCornerShape(50))
                .border(2.dp, if (selected) c.accent else c.text3, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(c.accent))
        }
        Column(Modifier.weight(1f)) {
            Text(engine.label, color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(engine.hint, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp)
        }
    }
}

@Composable
private fun RowTag(tag: String) {
    val c = FileDeckTheme.colors
    Box(
        Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(c.surface2),
        contentAlignment = Alignment.Center,
    ) {
        Text(tag, color = c.accent, fontFamily = FileDeckFonts.mono, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
    }
}

@Composable
private fun LinkRow(tag: String, label: String, hint: String, value: String, onClick: () -> Unit) {
    val c = FileDeckTheme.colors
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RowTag(tag)
        Column(Modifier.weight(1f)) {
            Text(label, color = c.text, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Text(hint, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp)
        }
        Text("$value ›", color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 11.sp)
    }
}

@Composable
private fun ToggleRow(tag: String, label: String, hint: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    val c = FileDeckTheme.colors
    Row(
        Modifier.fillMaxWidth().clickable { onToggle(!checked) }.padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RowTag(tag)
        Column(Modifier.weight(1f)) {
            Text(label, color = c.text, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Text(hint, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp)
        }
        Switch(checked)
    }
}

@Composable
private fun Switch(checked: Boolean) {
    val c = FileDeckTheme.colors
    val knobOffset by animateDpAsState(if (checked) 19.dp else 2.dp, label = "knob")
    Box(
        Modifier.width(40.dp).height(23.dp).clip(RoundedCornerShape(12.dp))
            .background(if (checked) c.accent else c.surface2),
    ) {
        Box(
            Modifier.padding(start = knobOffset, top = 2.dp).size(19.dp).clip(RoundedCornerShape(50)).background(Color.White),
        )
    }
}

@Composable
private fun Divider() {
    val c = FileDeckTheme.colors
    Box(Modifier.fillMaxWidth().height(1.dp).background(c.border))
}
