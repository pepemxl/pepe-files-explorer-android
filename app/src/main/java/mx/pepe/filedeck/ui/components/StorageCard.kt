package mx.pepe.filedeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.pepe.filedeck.domain.model.StorageSegment
import mx.pepe.filedeck.domain.model.StorageVolume
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

/** The multi-color usage bar. [segments] are fractions (0..1) of total capacity. */
@Composable
fun SegmentedBar(segments: List<StorageSegment>, height: Int = 7, modifier: Modifier = Modifier) {
    val c = FileDeckTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(c.surface2),
    ) {
        segments.forEach { seg ->
            if (seg.fraction > 0f) {
                Box(
                    Modifier
                        .weight(seg.fraction.coerceIn(0.0001f, 1f))
                        .fillMaxWidth()
                        .background(seg.color),
                )
            }
        }
        // Remaining free space is the uncolored track.
        val used = segments.sumOf { it.fraction.toDouble() }.toFloat().coerceIn(0f, 1f)
        if (used < 1f) Spacer(Modifier.weight(1f - used))
    }
}

/** Compact storage card for Home. */
@Composable
fun StorageCard(volume: StorageVolume, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = FileDeckTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(
                Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(c.accentWeak),
                contentAlignment = Alignment.Center,
            ) {
                Text(volume.tag, color = c.accent, fontFamily = FileDeckFonts.mono,
                    fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
            }
            Text(volume.label, color = c.text2, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        }
        Spacer(Modifier.height(11.dp))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("${volume.usedPercent}%", color = c.text, fontFamily = FileDeckFonts.mono,
                fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text(volume.usageText, color = c.text3, fontFamily = FileDeckFonts.mono, fontSize = 10.sp,
                modifier = Modifier.padding(bottom = 3.dp))
        }
        Spacer(Modifier.height(8.dp))
        SegmentedBar(volume.segments)
    }
}

/** Full storage panel with legend for the Files screen. */
@Composable
fun StoragePanel(volume: StorageVolume, modifier: Modifier = Modifier) {
    val c = FileDeckTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .padding(13.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(volume.label, color = c.text2, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text("${volume.usageText} · ${volume.freeText} libre", color = c.text3,
                fontFamily = FileDeckFonts.mono, fontSize = 11.sp)
        }
        Spacer(Modifier.height(9.dp))
        SegmentedBar(volume.segments, height = 9)
        Spacer(Modifier.height(11.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            volume.segments.forEach { seg ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(seg.color))
                    Text(seg.label, color = c.text2, fontSize = 10.5.sp)
                    Spacer(Modifier.width(0.dp))
                }
            }
        }
    }
}
