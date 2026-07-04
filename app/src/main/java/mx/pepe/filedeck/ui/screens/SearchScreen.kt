package mx.pepe.filedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.ui.components.FileRow
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

private val RECENT_SEARCHES = listOf("pdf", "contrato", "2026", ".apk", "screenshot")

@Composable
fun SearchScreen(vm: AppViewModel) {
    val c = FileDeckTheme.colors
    val nav by vm.nav.collectAsStateWithLifecycle()
    val results by vm.searchResults.collectAsStateWithLifecycle()
    val query = nav.query

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(13.dp))
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Icon(Icons.Rounded.Search, null, tint = c.text3, modifier = Modifier.size(18.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text("Buscar en todo el dispositivo…", color = c.text3, fontSize = 14.sp)
                }
                BasicTextField(
                    value = query,
                    onValueChange = vm::setQuery,
                    singleLine = true,
                    textStyle = LocalTextStyle.current.merge(
                        TextStyle(color = c.text, fontSize = 14.sp, fontFamily = FileDeckFonts.sans),
                    ),
                    cursorBrush = SolidColor(c.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Rounded.Close, "Limpiar", tint = c.text3,
                    modifier = Modifier.size(18.dp).clickable { vm.setQuery("") },
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        when {
            query.isBlank() -> {
                MonoCaption("BÚSQUEDAS RECIENTES")
                Spacer(Modifier.height(9.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    RECENT_SEARCHES.forEach { q ->
                        Text(
                            q, color = c.text2, fontSize = 12.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(c.surface2)
                                .border(1.dp, c.border, RoundedCornerShape(9.dp))
                                .clickable { vm.setQuery(q) }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            results.isNotEmpty() -> {
                MonoCaption("${results.size} RESULTADOS")
                Spacer(Modifier.height(6.dp))
                results.forEach { node ->
                    FileRow(node = node, subtitle = "${node.path} · ${node.readableSize}", onClick = { vm.openFolder(node) })
                }
            }

            else -> {
                Text(
                    "sin coincidencias para “$query”",
                    color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                )
            }
        }
    }
}

@Composable
private fun MonoCaption(text: String) {
    val c = FileDeckTheme.colors
    Text(text, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 11.sp, fontWeight = FontWeight.Medium)
}
