package mx.pepe.filedeck.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

/** Slide-in navigation drawer listing all 8 sections. */
@Composable
fun NavDrawer(current: Screen, onSelect: (Screen) -> Unit, onDismiss: () -> Unit) {
    val c = FileDeckTheme.colors
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x80000000))
            .clickable(onClick = onDismiss),
    ) {
        Column(
            modifier = Modifier
                .width(284.dp)
                .fillMaxHeight()
                .background(c.bg)
                // Consume clicks so tapping the panel doesn't dismiss.
                .clickable(enabled = false) {},
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(c.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("F", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = FileDeckFonts.mono)
                }
                Column {
                    Text("FileDeck", color = c.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("v4.2.0 · pro", color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.sp)
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Screen.entries.forEach { item -> DrawerRow(item, item == current) { onSelect(item) } }
            }
        }
    }
}

@Composable
private fun DrawerRow(screen: Screen, active: Boolean, onClick: () -> Unit) {
    val c = FileDeckTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(if (active) c.accentWeak else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                .background(if (active) c.accent else c.surface2),
            contentAlignment = Alignment.Center,
        ) {
            Text(screen.drawerTag, color = if (active) Color.White else c.text2,
                fontFamily = FileDeckFonts.mono, fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
        }
        Text(screen.label, color = if (active) c.accent else c.text,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium, fontSize = 13.5.sp)
    }
}
