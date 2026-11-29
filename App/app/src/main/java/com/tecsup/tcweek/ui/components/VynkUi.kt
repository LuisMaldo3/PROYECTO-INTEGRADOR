package com.tecsup.tcweek.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.tcweek.ui.theme.Archivo
import com.tecsup.tcweek.ui.theme.AreasTecsup
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSky
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.colorArea

/** «VYN» + «K» celeste, el mismo logo que en la web. */
@Composable
fun VynkLogo(tamano: TextUnit = 24.sp, color: Color = Color.White, modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = color)) { append("VYN") }
            withStyle(SpanStyle(color = VynkSky)) { append("K") }
        },
        fontFamily = Archivo,
        fontWeight = FontWeight.ExtraBold,
        fontSize = tamano,
        letterSpacing = 1.sp,
        modifier = modifier
    )
}

/** Franja con el color de las cinco áreas de Tecsup: el sello de identidad de la app. */
@Composable
fun FranjaAreas(modifier: Modifier = Modifier, alto: Int = 5) {
    Row(modifier.fillMaxWidth()) {
        AreasTecsup.forEach { area ->
            Box(Modifier.weight(1f).height(alto.dp).background(colorArea(area).fuerte))
        }
    }
}

/** Franja de áreas con su nombre debajo (pantalla de acceso). */
@Composable
fun FranjaAreasConNombre(colorTexto: Color = Color.White.copy(alpha = .9f)) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AreasTecsup.forEach { area ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth().height(3.dp).background(colorArea(area).fuerte, RoundedCornerShape(2.dp)))
                Text(area, color = colorTexto, fontSize = 9.sp, lineHeight = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Título de sección: limpio, sin adornos, con la acción a la derecha como enlace («Ver todo ›»).
 * El área táctil de la acción es de 48 dp de alto aunque se vea pequeña.
 */
@Composable
fun TituloSeccion(titulo: String, accion: String? = null, onAccion: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            titulo, style = MaterialTheme.typography.titleMedium, color = VynkNavy,
            fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f)
        )
        if (accion != null) Row(
            Modifier.clip(RoundedCornerShape(50)).presionable(onClick = onAccion)
                .semantics { role = Role.Button }
                .padding(start = 10.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(accion, style = MaterialTheme.typography.labelLarge, color = VynkBlue)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(18.dp))
        }
    }
}

/** Tarjeta base de las listas: superficie del tema, borde fino y sombra muy suave. */
@Composable
fun Tarjeta(modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().sombraSuave(RoundedCornerShape(20.dp), 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = VynkSurface,
        border = BorderStroke(1.dp, VynkLine),
        content = contenido
    )
}

/** Etiqueta pequeña tipo píldora. */
@Composable
fun Pildora(texto: String, fondo: Color, color: Color, modifier: Modifier = Modifier) {
    Surface(color = fondo, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(texto, color = color, style = MaterialTheme.typography.labelSmall, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

/** Etiqueta de área: punto de color + nombre. */
@Composable
fun EtiquetaArea(area: String) {
    val c = colorArea(area)
    Surface(color = c.suave, shape = RoundedCornerShape(50)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.width(7.dp).height(7.dp).background(c.fuerte, RoundedCornerShape(50)))
            Text(area, color = VynkNavy, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Texto secundario estándar. */
@Composable
fun TextoSuave(texto: String, modifier: Modifier = Modifier) {
    Text(texto, style = MaterialTheme.typography.bodySmall, color = VynkMuted, modifier = modifier)
}
