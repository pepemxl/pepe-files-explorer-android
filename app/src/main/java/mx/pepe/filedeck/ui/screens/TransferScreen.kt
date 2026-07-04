package mx.pepe.filedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.data.transfer.Transfer
import mx.pepe.filedeck.data.transfer.TransferDirection
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@Composable
fun TransferScreen(vm: AppViewModel) {
    val c = FileDeckTheme.colors
    val transfers by vm.transfers.transfers.collectAsStateWithLifecycle()
    val devices by vm.transfers.devices.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionCard(
                title = "Enviar", subtitle = "selecciona y comparte", accent = true,
                icon = Icons.Rounded.ArrowUpward, modifier = Modifier.weight(1f),
            )
            ActionCard(
                title = "Recibir", subtitle = "esperando conexión", accent = false,
                icon = Icons.Rounded.ArrowDownward, modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(18.dp))
        MonoCaptionT("TRANSFERENCIAS ACTIVAS")
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            transfers.forEach { TransferRow(it) }
        }

        Spacer(Modifier.height(18.dp))
        MonoCaptionT("DISPOSITIVOS CERCANOS")
        Spacer(Modifier.height(8.dp))
        Column {
            devices.forEach { d ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(c.accent))
                    Text(d.name, color = c.text, fontWeight = FontWeight.Medium, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text(d.kind, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun ActionCard(
    title: String, subtitle: String, accent: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier,
) {
    val c = FileDeckTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(if (accent) c.accent else c.surface)
            .then(if (accent) Modifier else Modifier.border(1.dp, c.border, RoundedCornerShape(15.dp)))
            .padding(horizontal = 13.dp, vertical = 16.dp),
    ) {
        Icon(icon, null, tint = if (accent) Color.White else c.accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, color = if (accent) Color.White else c.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(subtitle, color = if (accent) Color.White.copy(alpha = 0.85f) else c.text3,
            fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp)
    }
}

@Composable
private fun TransferRow(t: Transfer) {
    val c = FileDeckTheme.colors
    val up = t.direction == TransferDirection.SEND
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(13.dp)).padding(horizontal = 13.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (up) "↑ ENV" else "↓ REC",
                color = if (up) c.accent else c.text2, fontFamily = FileDeckFonts.mono,
                fontWeight = FontWeight.SemiBold, fontSize = 9.sp,
                modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(if (up) c.accentWeak else c.surface2)
                    .padding(horizontal = 6.dp, vertical = 3.dp),
            )
            Text(t.name, color = c.text, fontWeight = FontWeight.Medium, fontSize = 12.5.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text("${(t.progress * 100).toInt()}%", color = c.accent, fontFamily = FileDeckFonts.mono,
                fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        }
        Spacer(Modifier.height(9.dp))
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)).background(c.surface2)) {
            Box(Modifier.fillMaxWidth(t.progress).height(6.dp).clip(RoundedCornerShape(4.dp)).background(c.accent))
        }
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(t.peer, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.sp)
            Text("${t.rate} · ${t.eta}", color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.sp)
        }
    }
}

@Composable
private fun MonoCaptionT(text: String) {
    val c = FileDeckTheme.colors
    Text(text, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 11.sp, fontWeight = FontWeight.Medium)
}
