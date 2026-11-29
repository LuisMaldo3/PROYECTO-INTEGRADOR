package com.tecsup.tcweek.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkText
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.VynkWarnSoft
import com.tecsup.tcweek.ui.theme.tonoSuave

/** Piezas compartidas por Catálogo y Agenda. */

internal val ColorMarino get() = com.tecsup.tcweek.ui.theme.VynkNavy
internal val ColorGris get() = VynkMuted
internal val ColorBorde get() = com.tecsup.tcweek.ui.theme.VynkLine
internal val ColorAzul get() = VynkBlue

/** Color de acento de una categoría (el mismo de su etiqueta): para puntos y bordes. */
fun colorCategoria(estilo: EstiloCategoria): Color = when (estilo.clase) {
    ClaseCategoria.CULTURAL -> ColorSeccion.PARA_TI
    ClaseCategoria.CONCURSO -> VynkWarn
    ClaseCategoria.OTRA -> VynkBlue
}

/** Categoría con los colores del cartel del T&C Week: azul para lo cultural y verde azulado para los concursos. */
@Composable
fun EtiquetaCategoria(estilo: EstiloCategoria) {
    val fondo: Color
    val texto: Color
    val icono: ImageVector
    when (estilo.clase) {
        ClaseCategoria.CULTURAL -> {
            texto = ColorSeccion.PARA_TI; fondo = tonoSuave(texto); icono = Icons.Filled.TheaterComedy
        }
        ClaseCategoria.CONCURSO -> {
            texto = VynkWarn; fondo = VynkWarnSoft; icono = Icons.Filled.EmojiEvents
        }
        ClaseCategoria.OTRA -> {
            fondo = VynkSurface2; texto = VynkText; icono = Icons.Filled.Star
        }
    }
    Surface(color = fondo, shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icono, contentDescription = null, tint = texto, modifier = Modifier.size(14.dp))
            Text(estilo.nombre, color = texto, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Título de cada día: «Lunes 19 de octubre · 3 actividades». */
@Composable
fun EncabezadoDia(titulo: String, detalle: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall, color = ColorMarino)
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = ColorGris)
        }
        HorizontalDivider(modifier = Modifier.padding(top = 6.dp), color = ColorBorde)
    }
}

/** Una línea de datos con su ícono (hora, lugar, organizador). */
@Composable
fun DatoConIcono(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icono, contentDescription = null, tint = ColorGris, modifier = Modifier.size(16.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall, color = ColorMarino)
    }
}

/** Color del texto de los cupos según el tono. */
fun TonoCupos.color(): Color = when (this) {
    TonoCupos.OK -> VynkOk
    TonoCupos.POCO -> VynkWarn
    TonoCupos.AGOTADO -> VynkError
    TonoCupos.NEUTRO -> ColorGris
}
