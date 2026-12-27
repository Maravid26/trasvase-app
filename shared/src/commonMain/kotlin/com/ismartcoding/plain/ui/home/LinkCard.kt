package com.ismartcoding.plain.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ismartcoding.plain.ui.resources.Res as UiRes
import com.ismartcoding.plain.ui.resources.laptop
import com.ismartcoding.plain.ui.resources.link
import com.ismartcoding.plain.ui.resources.lock
import com.ismartcoding.plain.ui.resources.smartphone
import com.ismartcoding.plain.ui.theme.AppTheme
import com.ismartcoding.plain.ui.theme.linkCard
import org.jetbrains.compose.resources.painterResource

/** Tarjeta principal de Inicio: el estado del enlace entre el móvil y el PC. */
@Composable
internal fun LinkCard(
    active: Boolean,
    encrypted: Boolean,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    toggle: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val background = MaterialTheme.colorScheme.linkCard
    // El fondo es oscuro en los dos modos, así que el contenido usa siempre el tema oscuro.
    AppTheme(useDarkTheme = true) {
        Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = background, contentColor = Color.White) {
            Column(Modifier.padding(top = 20.dp, bottom = 12.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val line = if (active) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.24f)
                    Icon(painterResource(UiRes.drawable.smartphone), contentDescription = null, Modifier.size(36.dp))
                    LinkLine(line)
                    Box(Modifier.size(32.dp).background(line, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(
                            painterResource(if (encrypted) UiRes.drawable.lock else UiRes.drawable.link),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (active) background else Color.White,
                        )
                    }
                    LinkLine(line)
                    Icon(painterResource(UiRes.drawable.laptop), contentDescription = null, Modifier.size(40.dp))
                }
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            subtitle,
                            modifier = Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFC4E2DC),
                        )
                    }
                    toggle()
                }
                content()
            }
        }
    }
}

@Composable
private fun RowScope.LinkLine(color: Color) {
    Box(Modifier.weight(1f).padding(horizontal = 10.dp).height(3.dp).background(color, CircleShape))
}
