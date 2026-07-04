package mx.pepe.filedeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.pepe.filedeck.domain.model.RecentCategory
import mx.pepe.filedeck.ui.theme.FileDeckFonts
import mx.pepe.filedeck.ui.theme.FileDeckTheme

/** Horizontally scrollable category chips for the Recientes section. */
@Composable
fun FilterChips(
    selected: RecentCategory,
    onSelect: (RecentCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = FileDeckTheme.colors
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        RecentCategory.chips.forEach { cat ->
            val active = cat == selected
            Text(
                text = cat.label,
                color = if (active) Color.White else c.text2,
                fontFamily = FileDeckFonts.sans,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) c.accent else c.surface2)
                    .border(1.dp, if (active) c.accent else c.border, RoundedCornerShape(9.dp))
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 13.dp, vertical = 7.dp),
            )
        }
    }
}
