package mx.pepe.filedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.pepe.filedeck.AppViewModel
import mx.pepe.filedeck.data.remote.RemoteConnection
import mx.pepe.filedeck.data.remote.RemoteProtocol
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

@Composable
fun RemoteScreen(vm: AppViewModel) {
    val c = FileDeckTheme.colors
    val connections by vm.remoteRepo.connections.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
        Text(
            "+  Nueva conexión remota",
            color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 16.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(c.accent)
                .clickable {
                    // Demo: add a sample FTP endpoint. A full form dialog goes here.
                    vm.remoteRepo.add(
                        RemoteConnection(name = "Nuevo FTP", protocol = RemoteProtocol.FTP, host = "192.168.1.20"),
                    )
                }
                .padding(vertical = 13.dp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            connections.forEach { conn -> RemoteRow(conn) }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "PROTOCOLOS · FTP / FTPS / SFTP · SMB · WebDAV · Drive",
            color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 11.sp,
        )
    }
}

@Composable
private fun RemoteRow(conn: RemoteConnection) {
    val c = FileDeckTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(13.dp))
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(c.surface2),
            contentAlignment = Alignment.Center,
        ) {
            Text(conn.protocol.tag, color = c.text, fontFamily = FileDeckFonts.mono,
                fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(conn.name, color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
            Text(conn.address, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.5.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            conn.statusLabel,
            color = if (conn.connected) c.accent else c.text3,
            fontFamily = FileDeckFonts.mono, fontWeight = FontWeight.SemiBold, fontSize = 10.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(if (conn.connected) c.accentWeak else c.surface2)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
