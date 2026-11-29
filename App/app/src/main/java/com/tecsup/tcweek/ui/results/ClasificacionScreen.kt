package com.tecsup.tcweek.ui.results

import com.tecsup.tcweek.data.remote.mensajeAmigable

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.tecsup.tcweek.ui.components.TituloSeccion
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.draw.clip
import com.tecsup.tcweek.ui.components.CabeceraColor
import com.tecsup.tcweek.ui.components.ChipCabecera
import com.tecsup.tcweek.ui.components.CifraCabecera
import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.catalog.DialogoActividad
import com.tecsup.tcweek.ui.catalog.ImagenPortadaCatalogo

import com.tecsup.tcweek.ui.theme.Departamentos
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.colorArea
import com.tecsup.tcweek.ui.components.FranjaAreas
import com.tecsup.tcweek.ui.components.Tarjeta
import com.tecsup.tcweek.ui.theme.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.data.repository.AuthRepository
import com.tecsup.tcweek.data.remote.ClasificacionApi
import com.tecsup.tcweek.data.remote.TablaTcw
import com.tecsup.tcweek.data.remote.ResultadosCompetenciasApi
import com.tecsup.tcweek.data.remote.ResultadoOficial
import com.tecsup.tcweek.data.remote.ActividadCatalogo
import com.tecsup.tcweek.data.remote.CatalogoApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.tecsup.tcweek.data.remote.AreaPuntaje
import com.tecsup.tcweek.ui.catalog.TorneosReglas
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.tecsup.tcweek.R

/** Sprint 4: clasificación de las cinco áreas desde puntajes oficiales publicados. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClasificacionScreen(onVolver: () -> Unit) {
    val contexto = LocalContext.current
    val token = remember { AuthRepository(contexto).currentSession()?.llave.orEmpty() }
    var tabla by remember { mutableStateOf<TablaTcw?>(null) }
    var error by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(true) }
    var version by remember { mutableIntStateOf(0) }
    var seccion by remember { mutableIntStateOf(0) }
    var resultados by remember { mutableStateOf<List<ResultadoOficial>>(emptyList()) }
    var errorResultados by remember { mutableStateOf("") }
    var seleccionado by remember { mutableStateOf<ResultadoOficial?>(null) }
    var otraActividad by remember { mutableStateOf<ActividadCatalogo?>(null) }
    var similares by remember { mutableStateOf<List<ActividadCatalogo>>(emptyList()) }
    var cargandoRelacionadas by remember { mutableStateOf(false) }
    LaunchedEffect(token, version) {
        errorResultados = ""
        try { resultados = ResultadosCompetenciasApi.listar(token) }
        catch (e: Exception) { errorResultados = mensajeAmigable(e, "No se encontraron resultados oficiales.") }
    }
    LaunchedEffect(seleccionado?.actividadId, token) {
        similares = emptyList()
        if (seleccionado != null) {
            cargandoRelacionadas = true
            try { similares = CatalogoApi.similares(token, seleccionado!!.actividadId) }
            catch (_: Exception) { /* Un error en recomendaciones no oculta resultados oficiales. */ }
            finally { cargandoRelacionadas = false }
        }
    }
    LaunchedEffect(token, version) {
        cargando = true; error = ""
        try { tabla = ClasificacionApi.consultar(token) }
        catch (e: Exception) { error = mensajeAmigable(e, "No se pudieron cargar los puntos oficiales.") }
        finally { cargando = false }
    }
    val areas = tabla?.areas.orEmpty().sortedBy { it.posicion }
    Column(Modifier.fillMaxSize().background(com.tecsup.tcweek.ui.theme.VynkBackground).verticalScroll(rememberScrollState())) {
        CabeceraArena(
            seccion = seccion, onSeccion = { seccion = it }, onVolver = onVolver,
            areas = if (seccion == 0 && !cargando && error.isBlank()) areas else emptyList(),
            competencias = tabla?.totalCompetencias ?: 0
        )
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (seccion == 1) TorneosVista("arena")
            if (seccion == 0 && cargando) Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VynkBlue)
            }
            if (seccion == 0 && error.isNotBlank()) {
                Text(error, color = VynkError)
                Button(onClick = { version++ }) { Text("Volver a intentar") }
            }
            if (seccion == 0 && !cargando && error.isBlank()) {
                TituloArena("Tabla", VynkNavy, Modifier.padding(start = 2.dp, top = 2.dp))
                TablaArena(areas)

                Row(Modifier.fillMaxWidth().padding(top = 6.dp, start = 2.dp), verticalAlignment = Alignment.Bottom) {
                    TituloArena("Últimos campeones", VynkNavy, Modifier.weight(1f))
                    Text("${tabla?.totalCompetencias ?: 0} oficiales", color = VynkMuted, style = MaterialTheme.typography.labelMedium)
                }
                if (errorResultados.isNotBlank()) Text(errorResultados, color = VynkError)
                if (resultados.isEmpty() && errorResultados.isBlank())
                    Text("Aún no se han publicado ganadores oficiales.", color = VynkMuted)
                resultados.forEach { resultado -> FilaCampeon(resultado) { seleccionado = resultado } }
            }
        }
    }
    seleccionado?.let { resultado ->
        AlertDialog(
            onDismissRequest = { seleccionado = null },
            title = { Text(resultado.nombre, color = VynkNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    if (resultado.portadaUrl.isNotBlank())
                        ImagenPortadaCatalogo(resultado.portadaUrl, resultado.nombre)
                    else
                        Image(painter = painterResource(R.drawable.vynk_actividades),
                            contentDescription = "Ilustración de la competencia ${resultado.nombre}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(160.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = VynkOk, modifier = Modifier.size(18.dp))
                        Text("Resultado oficial validado por administración", color = VynkOk,
                            fontWeight = FontWeight.Bold)
                    }
                    resultado.posiciones.forEach { posicion ->
                        Surface(color = if (posicion.puesto == 1) VynkBlueSoft else VynkSurface2,
                            shape = RoundedCornerShape(10.dp)) {
                            Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${posicion.puesto}.º · ${posicion.nombre}", fontWeight = FontWeight.Bold,
                                    color = VynkNavy)
                                Text("${posicion.area.ifBlank { "Área por confirmar" }} · ${posicion.puntos} puntos",
                                    color = VynkMuted)
                            }
                        }
                    }
                    Text("Portada de la competencia; no es una fotografía personal del ganador.",
                        color = VynkSubtle, style = MaterialTheme.typography.labelSmall)
                    HorizontalDivider(color = VynkLine)
                    Text("Actividades similares", color = VynkNavy, fontWeight = FontWeight.Bold)
                    if (cargandoRelacionadas) CircularProgressIndicator(modifier = Modifier.size(21.dp))
                    if (!cargandoRelacionadas && similares.isEmpty())
                        Text("No hay actividades similares abiertas en este momento.", color = VynkMuted)
                    similares.forEach { actividad ->
                        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                            otraActividad = actividad
                            seleccionado = null
                        }) { Text("${actividad.nombre} →", maxLines = 2) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { seleccionado = null }) { Text("Cerrar") } }
        )
    }
    otraActividad?.let { actividad ->
        DialogoActividad(actividad, token, alCerrar = { otraActividad = null },
            onVerActividad = { otraActividad = it })
    }
}


/**
 * Cabecera de T&C ARENA: fondo de estadio, marca, título, las dos secciones (Clasificación y Torneos) y, en la
 * clasificación, la tarjeta del líder con su ventaja sobre el segundo.
 */
@Composable
private fun CabeceraArena(
    seccion: Int, onSeccion: (Int) -> Unit, onVolver: () -> Unit,
    areas: List<AreaPuntaje>, competencias: Int
) {
    Column(Modifier.fillMaxWidth().fondoArena().padding(start = 8.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al inicio", tint = Color.White)
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { MarcaArena() }
            Spacer(Modifier.width(48.dp))
        }
        Column(Modifier.padding(start = 8.dp, top = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AntetituloArena(if (seccion == 0) "Tabla general" else "Torneos deportivos")
            Text(if (seccion == 0) "Clasificación por departamento" else "Llaves y partidos",
                color = Color.White, fontWeight = FontWeight.Black, fontSize = 25.sp, lineHeight = 28.sp)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PestanaArena("Clasificación", seccion == 0) { onSeccion(0) }
                PestanaArena("Torneos", seccion == 1) { onSeccion(1) }
                if (seccion == 0 && competencias > 0) PildoraArena(if (competencias == 1) "1 resultado" else "$competencias resultados")
            }
            val lider = areas.firstOrNull()
            if (seccion == 0 && lider != null && lider.puntos > 0) TarjetaLider(lider, areas.getOrNull(1))
        }
    }
}

/** Pestaña sobre la cabecera oscura: blanca la elegida, contorno translúcido la otra. */
@Composable
private fun PestanaArena(texto: String, elegida: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(50),
        color = if (elegida) Color.White else Color.Transparent,
        border = if (elegida) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Text(texto, color = if (elegida) Color(0xFF0B2A5B) else ArenaTextoClaro, fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
    }
}

/** El líder: escudo grande, «LÍDER» en dorado, su nombre, la ventaja sobre el segundo y sus puntos. */
@Composable
private fun TarjetaLider(lider: AreaPuntaje, segundo: AreaPuntaje?) {
    val depto = Departamentos.deArea(lider.nombre)
    val forma = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp).clip(forma)
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.04f))))
            .border(1.dp, Color.White.copy(alpha = 0.14f), forma).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        EscudoArena(depto?.id, 60)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("LÍDER", color = ArenaOro, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 1.4.sp)
            Text(depto?.nombre ?: lider.nombre, color = Color.White, fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val ventaja = lider.puntos - (segundo?.puntos ?: 0L)
            val rival = segundo?.let { Departamentos.deArea(it.nombre)?.nombre ?: it.nombre }
            Text(when {
                rival == null -> "Primero en la tabla"
                ventaja == 0L -> "Empatado con $rival"
                else -> "+$ventaja sobre $rival"
            }, color = ArenaTextoClaro, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${lider.puntos}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 32.sp, lineHeight = 32.sp,
                style = CifrasTabulares)
            Text("PUNTOS", color = ArenaTextoClaro, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
        }
    }
}

/**
 * Tabla de posiciones: # · departamento · competencias jugadas · primeros puestos · puntos. Cada fila lleva una
 * barra fina con el color de su departamento; el líder, un fondo azul muy suave.
 */
@Composable
private fun TablaArena(areas: List<AreaPuntaje>) {
    val forma = RoundedCornerShape(18.dp)
    Column(Modifier.fillMaxWidth().clip(forma).background(VynkSurface).border(1.dp, VynkLine, forma)) {
        Row(Modifier.fillMaxWidth().background(VynkSurface2).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Cabecera("#", Modifier.width(24.dp), TextAlign.Start)
            Cabecera("DEPARTAMENTO", Modifier.weight(1f), TextAlign.Start)
            Cabecera("JUG", Modifier.width(34.dp))
            Cabecera("1.º", Modifier.width(34.dp))
            Cabecera("PTS", Modifier.width(42.dp), TextAlign.End)
        }
        if (areas.isEmpty()) Text("Todavía no hay puntos publicados.", color = VynkMuted,
            modifier = Modifier.padding(16.dp))
        areas.forEachIndexed { i, area ->
            val depto = Departamentos.deArea(area.nombre)
            val color = depto?.color?.fuerte ?: colorArea(area.nombre).fuerte
            if (i > 0) HorizontalDivider(color = VynkLine)
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min)
                    .background(if (i == 0 && area.puntos > 0) tonoSuave(VynkBlue, 0.06f, 0.12f) else Color.Transparent)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Puesto ${area.posicion}: ${depto?.nombre ?: area.nombre}, ${area.puntos} puntos"
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.width(3.dp).fillMaxHeight().padding(vertical = 10.dp)
                    .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp)).background(color))
                Row(Modifier.weight(1f).padding(start = 9.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("${area.posicion}", color = VynkNavy, fontWeight = FontWeight.ExtraBold, style = CifrasTabulares,
                        modifier = Modifier.width(24.dp))
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        EscudoArena(depto?.id, 28)
                        Text(depto?.nombre ?: area.nombre, color = VynkNavy, fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Celda("${area.desglose.size}", Modifier.width(34.dp))
                    Celda("${area.victorias}", Modifier.width(34.dp))
                    Text("${area.puntos}", color = VynkNavy, fontWeight = FontWeight.Black, fontSize = 16.sp,
                        style = CifrasTabulares, textAlign = TextAlign.End, modifier = Modifier.width(42.dp))
                }
            }
        }
    }
}

@Composable
private fun Cabecera(texto: String, modifier: Modifier, alineado: TextAlign = TextAlign.Center) {
    Text(texto, color = VynkSubtle, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 0.8.sp,
        textAlign = alineado, modifier = modifier)
}

@Composable
private fun Celda(texto: String, modifier: Modifier) {
    Text(texto, color = VynkMuted, fontWeight = FontWeight.SemiBold, style = CifrasTabulares,
        textAlign = TextAlign.Center, modifier = modifier)
}

/** Una competencia con resultado oficial: ícono, nombre, fecha y el escudo del campeón a la derecha. */
@Composable
private fun FilaCampeon(resultado: ResultadoOficial, onClick: () -> Unit) {
    val ganador = resultado.posiciones.firstOrNull { it.puesto == 1 }
    val depto = Departamentos.deArea(ganador?.area)
    Surface(onClick = onClick, color = VynkSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, VynkLine)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(tonoSuave(ArenaOro, 0.14f, 0.22f)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = ArenaOroTexto, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(resultado.nombre, color = VynkNavy, fontWeight = FontWeight.ExtraBold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                Text(listOfNotNull(TorneosReglas.fechaCorta(resultado.fecha).ifBlank { null },
                    ganador?.let { "Campeón: ${it.nombre}" }).joinToString(" · "),
                    color = VynkMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (depto != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EscudoArena(depto.id, 24)
                Text(depto.corto, color = VynkNavy, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
            } else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = VynkSubtle)
        }
    }
}
