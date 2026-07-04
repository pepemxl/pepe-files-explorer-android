package mx.pepe.filedeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.pepe.filedeck.domain.model.FileNode
import mx.pepe.filedeck.domain.model.FileType
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

/** The colored type badge (IMG/PDF/DIR/…) from the design's `ico()` map. */
@Composable
fun FileIcon(type: FileType, big: Boolean = false, modifier: Modifier = Modifier) {
    val side = if (big) 46.dp else 38.dp
    val radius = if (big) 12.dp else 9.dp
    val fontSize = if (big) 11.sp else 10.sp
    Box(
        modifier = modifier
            .size(side)
            .clip(RoundedCornerShape(radius))
            .background(type.color),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = type.label,
            color = Color.White,
            fontFamily = FileDeckFonts.mono,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
        )
    }
}

/** A single-line file/folder row (Home recents, Files list, Search results…). */
@Composable
fun FileRow(
    node: FileNode,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    val c = FileDeckTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FileIcon(node.type)
        Column(Modifier.weight(1f)) {
            Text(
                node.name, color = c.text, fontFamily = FileDeckFonts.sans,
                fontWeight = FontWeight.Medium, fontSize = 13.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        trailing?.invoke()
    }
}

/** A grid cell used by the Files grid view. */
@Composable
fun FileGridCell(node: FileNode, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = FileDeckTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FileIcon(node.type, big = true)
        Text(
            node.name, color = c.text, fontFamily = FileDeckFonts.sans,
            fontWeight = FontWeight.Medium, fontSize = 11.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}
