package com.tecsup.tcweek.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkBrandDeep
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSobreMarca
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.VynkWarnSoft
import com.tecsup.tcweek.ui.theme.tonoSuave

/*
 * Piezas visuales compartidas por todas las pantallas. Un solo lenguaje:
 *  - Superficie del tema, borde fino y sombra mínima (nada de bloques de color saturado).
 *  - El color de cada sección se usa solo como acento: el ícono y su recuadro tonal.
 *  - Cabeceras en marino de marca (iguales en claro y oscuro), con un destello del color de la sección.
 */

/** Indicador de un acceso rápido: un número o una palabra corta. [alerta] lo pinta en ámbar (algo requiere atención). */
data class IndicadorAcceso(val texto: String, val alerta: Boolean = false)

/**
 * Acceso rápido: tarjeta de superficie con el ícono en un recuadro tonal del color de la función y el nombre.
 * La [descripcion] no se muestra (menos texto en pantalla) pero se lee con el lector de pantalla.
 */
@Composable
fun AccesoRapido(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    indicador: IndicadorAcceso? = null,
    onClick: () -> Unit
) {
    val forma = RoundedCornerShape(18.dp)
    val lectura = buildString {
        append(titulo); append(". "); append(descripcion)
        if (indicador != null) { append(". "); append(indicador.texto) }
    }
    Box(
        modifier
            .heightIn(min = 96.dp)
            .sombraSuave(forma, 3.dp)
            .clip(forma)
            .background(VynkSurface)
            .border(BorderStroke(1.dp, VynkLine), forma)
            .presionable(onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = lectura }
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(tonoSuave(color, 0.12f, 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            Text(titulo, style = MaterialTheme.typography.labelMedium, color = VynkNavy, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (indicador != null) InsigniaIndicador(indicador, Modifier.align(Alignment.TopEnd).padding(8.dp))
    }
}

/** El mismo color, más oscuro: para el final de los degradados. */
fun oscurecer(color: Color, factor: Float = 0.78f): Color =
    Color(color.red * factor, color.green * factor, color.blue * factor, color.alpha)

/** Píldora del indicador: azul tenue normalmente, ámbar cuando es una alerta. */
@Composable
fun InsigniaIndicador(indicador: IndicadorAcceso, modifier: Modifier = Modifier, sobreColor: Boolean = false) {
    val fondo = when {
        indicador.alerta -> VynkWarnSoft
        sobreColor -> Color.White
        else -> VynkBlueSoft
    }
    val texto = when {
        indicador.alerta -> VynkWarn
        sobreColor -> VynkBrand
        else -> VynkBlue
    }
    Box(modifier.clip(RoundedCornerShape(50)).background(fondo).padding(horizontal = 7.dp, vertical = 2.dp)) {
        Text(indicador.texto, color = texto, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

/** Ícono en un recuadro de esquinas redondeadas con el color de la función en tono suave. */
@Composable
fun IconoRecuadro(icono: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(tonoSuave(color)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
    }
}

/** Cabecera de una sección dentro de una tarjeta: ícono, título y una línea de ayuda. */
@Composable
fun CabeceraSeccion(icono: ImageVector, titulo: String, descripcion: String? = null, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(VynkBlueSoft), contentAlignment = Alignment.Center) {
            Icon(icono, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall, color = VynkNavy)
            if (descripcion != null) Text(descripcion, style = MaterialTheme.typography.bodySmall, color = VynkMuted)
        }
    }
}

/**
 * Cabecera de cada pantalla: marino de marca (igual en claro y oscuro) con un destello del [color] de la sección,
 * ícono, título y una línea corta. [acciones] va a la derecha (botones de ícono) y [extra] debajo (cifras,
 * filtros rápidos, botones).
 */
@Composable
fun CabeceraColor(
    titulo: String,
    subtitulo: String?,
    icono: ImageVector,
    color: Color = VynkBlue,
    modifier: Modifier = Modifier,
    acciones: @Composable RowScope.() -> Unit = {},
    extra: (@Composable () -> Unit)? = null
) {
    Box(
        modifier.fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
            .background(Brush.linearGradient(listOf(VynkBrandDeep, VynkBrand)))
            // Destello del color de la sección: identifica la pantalla sin pintar toda la cabecera.
            // Se dibuja detrás (no es un hijo): antes era una caja de 220 dp que estiraba la cabecera y dejaba
            // media pantalla azul vacía en Actividades, Agenda, etc.
            .drawBehind {
                val radio = 110.dp.toPx()
                val centro = Offset(size.width - 50.dp.toPx(), 40.dp.toPx())
                drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.45f), Color.Transparent), centro, radio), radio, centro)
            }
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.22f))
                    .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(icono, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(titulo, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!subtitulo.isNullOrBlank()) Text(subtitulo, style = MaterialTheme.typography.bodySmall,
                        color = VynkSobreMarca, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically, content = acciones)
            }
            if (extra != null) Box(Modifier.padding(end = 8.dp)) { extra() }
        }
    }
}

/** Cifra blanca sobre una cabecera: número grande y etiqueta corta. */
@Composable
fun CifraCabecera(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.10f))
        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
        .padding(horizontal = 12.dp, vertical = 9.dp)) {
        Text(valor, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(etiqueta, color = VynkSobreMarca, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

/** Chip translúcido para elegir una opción sobre una cabecera de marca. */
@Composable
fun ChipCabecera(texto: String, elegido: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .background(if (elegido) Color.White else Color.White.copy(alpha = 0.12f))
            .presionable(onClick = onClick)
            .height(36.dp)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = if (elegido) VynkBrand else Color.White, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}
