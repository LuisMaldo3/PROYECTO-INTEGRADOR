package com.tecsup.tcweek.ui.results

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.tcweek.ui.theme.Departamentos
import com.tecsup.tcweek.ui.theme.VynkLineStrong

/*
 * Piezas visuales de T&C ARENA (clasificación y torneos): el fondo «de estadio», la marca, las píldoras sobre fondo
 * oscuro, el punto rojo de «en vivo» y el escudo de cada departamento. Sin emojis: todo con íconos y escudos.
 */

/** Colores propios de la arena: medallas y el azul profundo de la cabecera. */
internal val ArenaOro = Color(0xFFE2B23A)
internal val ArenaOroTexto = Color(0xFFA8781A)
internal val ArenaPlata = Color(0xFF9AA6B8)
internal val ArenaBronce = Color(0xFFC27A3A)
internal val ArenaVivo = Color(0xFFFF4D5A)
internal val ArenaCeleste = Color(0xFF1AA9DC)
internal val ArenaTextoClaro = Color(0xFFC9D8EE)
private val ArenaProfundo = Color(0xFF061733)
private val ArenaMarino = Color(0xFF0B2A5B)
private val ArenaAzul = Color(0xFF1557D0)

/** Números del marcador y de la tabla con cifras del mismo ancho, para que las columnas queden alineadas. */
internal val CifrasTabulares = TextStyle(fontFeatureSettings = "tnum")

/**
 * Fondo de estadio: marino profundo con un brillo azul arriba a la derecha y rayas diagonales muy suaves.
 * Funciona igual en tema claro y oscuro (la cabecera siempre es oscura).
 */
internal fun Modifier.fondoArena(): Modifier = this
    .background(Brush.linearGradient(listOf(ArenaProfundo, ArenaMarino, Color(0xFF0E3270))))
    .drawBehind {
        drawRect(Brush.radialGradient(listOf(ArenaAzul.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(size.width, 0f), radius = size.width * 0.75f))
        val paso = 14.dp.toPx()
        var x = -size.height
        while (x < size.width) {
            drawLine(Color.White.copy(alpha = 0.035f), Offset(x, size.height), Offset(x + size.height * 0.47f, 0f), 2.dp.toPx())
            x += paso
        }
    }

/** «T&C ARENA» con letras espaciadas, como la marca de una liga. */
@Composable
internal fun MarcaArena() {
    Row {
        Text("T&C ", color = Color(0xFF9FC0F0), fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 3.sp)
        Text("ARENA", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 3.sp)
    }
}

/** Texto pequeño en mayúsculas sobre la cabecera («TABLA GENERAL», «BÁSQUET · POR MARCADOR»). */
@Composable
internal fun AntetituloArena(texto: String, color: Color = ArenaCeleste) {
    Text(texto.uppercase(), color = color, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, letterSpacing = 1.6.sp)
}

/** Píldora translúcida para la cabecera oscura, opcionalmente con el punto de «en vivo». */
@Composable
internal fun PildoraArena(texto: String, vivo: Boolean = false) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (vivo) PuntoVivoArena()
        Text(texto, color = Color(0xFFDBE7FA), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

/** Punto rojo que late suavemente: el partido se está jugando. */
@Composable
internal fun PuntoVivoArena(tamano: Int = 7) {
    val latido by rememberInfiniteTransition(label = "vivo").animateFloat(
        0.85f, 1.25f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "latido")
    Box(Modifier.size(tamano.dp).scale(latido).clip(CircleShape).background(ArenaVivo))
}

/** Título de sección en mayúsculas («TABLA», «SEMIFINALES») con una acción opcional a la derecha. */
@Composable
internal fun TituloArena(texto: String, color: Color, modifier: Modifier = Modifier) {
    Text(texto.uppercase(), color = color, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, letterSpacing = 1.sp,
        modifier = modifier)
}

/** Escudo del departamento [id]; si no se conoce, un escudo vacío con borde punteado. */
@Composable
internal fun EscudoArena(id: String?, alto: Int = 28, atenuado: Boolean = false) {
    val d = Departamentos.porId(id)
    val ancho = (alto * 96 / 112).dp
    if (d == null) {
        Box(Modifier.size(width = ancho, height = alto.dp)
            .border(1.5.dp, VynkLineStrong, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 14.dp, bottomEnd = 14.dp)),
            contentAlignment = Alignment.Center) {
            Text("?", color = VynkLineStrong, fontWeight = FontWeight.ExtraBold)
        }
    } else {
        Image(painterResource(d.escudo), contentDescription = "Escudo de ${d.nombre}", contentScale = ContentScale.Fit,
            alpha = if (atenuado) 0.5f else 1f, modifier = Modifier.height(alto.dp).width(ancho))
    }
}
