package mx.pepe.filedeck.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.pepe.filedeck.data.settings.ThemeMode
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@Composable
fun TopBar(
    screen: Screen,
    theme: ThemeMode,
    onMenu: () -> Unit,
    onSearch: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val c = FileDeckTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        IconBtn(Icons.Rounded.Menu, onMenu)
        Column(Modifier.weight(1f)) {
            Text(screen.title, color = c.text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(screen.subtitle, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.sp)
        }
        IconBtn(Icons.Rounded.Search, onSearch)
        // Theme toggle uses the accent color, matching the design's sun/moon button.
        Row(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(c.accentWeak)
                .clickable(onClick = onToggleTheme),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (theme == ThemeMode.DARK) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                contentDescription = "Cambiar tema",
                tint = c.accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun IconBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val c = FileDeckTheme.colors
    Row(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = c.text, modifier = Modifier.size(21.dp))
    }
}
