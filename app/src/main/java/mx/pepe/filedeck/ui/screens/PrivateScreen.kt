package mx.pepe.filedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.ui.components.FileRow
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@Composable
fun PrivateScreen(vm: AppViewModel) {
    val c = FileDeckTheme.colors
    val privates by vm.favoritesRepo.privates.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
        // Vault banner. BLOCKEAR would re-lock and require BiometricPrompt to re-enter.
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 14.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(c.accentWeak)
                .border(1.dp, c.accent, RoundedCornerShape(13.dp))
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Icon(Icons.Rounded.Lock, null, tint = c.accent, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text("Bóveda protegida", color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("cifrado local · desbloqueado", color = c.text2, fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp)
            }
            Text(
                "BLOQUEAR", color = c.accent, fontFamily = FileDeckFonts.mono, fontSize = 10.sp,
                modifier = Modifier.clip(RoundedCornerShape(7.dp)).border(1.dp, c.accent, RoundedCornerShape(7.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        privates.forEach { node ->
            FileRow(node = node, subtitle = favMeta(node), onClick = { vm.openFolder(node) })
        }
        Spacer(Modifier.height(12.dp))
    }
}
