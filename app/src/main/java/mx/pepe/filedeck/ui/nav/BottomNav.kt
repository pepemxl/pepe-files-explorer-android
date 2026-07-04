package mx.pepe.filedeck.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@Composable
fun BottomNav(
    current: Screen,
    drawerOpen: Boolean,
    onSelect: (Screen) -> Unit,
    onMenu: () -> Unit,
) {
    val c = FileDeckTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surface)
            .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavItem(Icons.Rounded.Home, "Inicio", current == Screen.HOME) { onSelect(Screen.HOME) }
        NavItem(Icons.Rounded.Folder, "Archivos", current == Screen.FILES) { onSelect(Screen.FILES) }
        NavItem(Icons.Rounded.SwapVert, "Transferir", current == Screen.TRANSFER) { onSelect(Screen.TRANSFER) }
        NavItem(Icons.Rounded.Search, "Buscar", current == Screen.SEARCH) { onSelect(Screen.SEARCH) }
        NavItem(Icons.Rounded.Menu, "Menú", drawerOpen, onClick = onMenu)
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.NavItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val c = FileDeckTheme.colors
    val tint = if (active) c.accent else c.text3
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Text(label, color = tint, fontFamily = FileDeckFonts.sans, fontWeight = FontWeight.SemiBold, fontSize = 9.5.sp)
    }
}
