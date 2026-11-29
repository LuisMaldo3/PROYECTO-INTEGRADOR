package com.tecsup.tcweek.ui.programacion

import com.tecsup.tcweek.data.remote.mensajeAmigable

import com.tecsup.tcweek.ui.theme.VynkSky
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CalendarMonth
import com.tecsup.tcweek.ui.components.CabeceraColor
import com.tecsup.tcweek.ui.components.ChipCabecera
import com.tecsup.tcweek.ui.components.CifraCabecera
import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.catalog.DialogoActividad
import com.tecsup.tcweek.ui.catalog.ImagenPortadaCatalogo
import com.tecsup.tcweek.ui.catalog.cantidad
import com.tecsup.tcweek.ui.catalog.color
import com.tecsup.tcweek.ui.catalog.estadoCupos
import com.tecsup.tcweek.ui.catalog.nombreDia
import com.tecsup.tcweek.ui.catalog.portadaTematica
import com.tecsup.tcweek.ui.catalog.rangoHoras
import com.tecsup.tcweek.ui.components.EstadoVacio
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.data.remote.ActividadCatalogo
import com.tecsup.tcweek.data.remote.ActividadProgramada
import com.tecsup.tcweek.data.repository.AuthRepository
import com.tecsup.tcweek.domain.CambiosAgenda
import com.tecsup.tcweek.data.remote.EstadoDia
import com.tecsup.tcweek.data.remote.ProgramacionApi
import com.tecsup.tcweek.data.remote.ProgramacionDia
import com.tecsup.tcweek.domain.UbicacionActividad
import com.tecsup.tcweek.data.remote.diaAnterior
import com.tecsup.tcweek.data.remote.diaSiguiente
import com.tecsup.tcweek.data.remote.etiquetaDia
import com.tecsup.tcweek.ui.components.Pildora
import com.tecsup.tcweek.ui.components.EsqueletoTarjetas
import com.tecsup.tcweek.ui.components.aparecer
import com.tecsup.tcweek.ui.components.presionable
import com.tecsup.tcweek.ui.components.sombraSuave
import androidx.compose.foundation.lazy.itemsIndexed
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkErrorSoft
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkOkSoft
import com.tecsup.tcweek.ui.theme.VynkSubtle
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.VynkWarnSoft
import kotlinx.coroutines.CancellationException
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.VynkSurface

/**
 * US-70: programación completa de un día. Arriba se elige el día (los que tienen actividades); abajo, las
 * actividades por hora, con portada, lugar, si está en curso o terminó y si el estudiante ya está inscrito.
 * Tocar una abre su detalle, desde donde se puede inscribir; tocar el lugar abre la pantalla de ubicación.
 */
@Composable
fun ProgramacionScreen(onVolver: () -> Unit, onVerUbicacion: (ActividadCatalogo) -> Unit) {
    val context = LocalContext.current
    val token = remember { AuthRepository(context).currentSession()?.llave.orEmpty() }
    // null = que el servidor elija el día (hoy o el próximo con actividades).
    var fecha by rememberSaveable { mutableStateOf<String?>(null) }
    var datos by remember { mutableStateOf<ProgramacionDia?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableIntStateOf(0) }
    var seleccionada by remember { mutableStateOf<ActividadCatalogo?>(null) }
    val cambiosAgenda by CambiosAgenda.version.collectAsState()

    // Cambiar de día cancela la carga anterior (LaunchedEffect se reinicia): nunca se muestra un día viejo.
    LaunchedEffect(fecha, recarga, cambiosAgenda) {
        cargando = true
        error = null
        try {
            val nuevo = ProgramacionApi.cargar(token, fecha)
            datos = nuevo
            if (fecha == null) fecha = nuevo.fecha
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = mensajeAmigable(e, "No se pudo cargar la programación.")
        } finally {
            cargando = false
        }
    }

    val actual = datos
    Column(Modifier.fillMaxSize().background(VynkBackground)) {
        CabeceraColor(
            titulo = "Programación",
            subtitulo = if (actual != null && fecha != null) nombreDia(fecha) else "Cargando…",
            icono = Icons.Filled.CalendarMonth,
            color = ColorSeccion.PROGRAMACION,
            acciones = {
                IconButton(onClick = onVolver) {
                    Icon(Icons.Filled.Close, contentDescription = "Volver", tint = Color.White)
                }
                IconButton(onClick = { recarga++ }, enabled = !cargando) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Actualizar", tint = Color.White)
                }
            }
        )
        Spacer(Modifier.height(8.dp))

        if (actual != null && actual.dias.isNotEmpty()) SelectorDias(actual, fecha.orEmpty()) { fecha = it }

        when {
            cargando && actual == null -> EsqueletoTarjetas(3)

            error != null -> EstadoVacio(
                icono = Icons.Filled.ErrorOutline, titulo = "No pudimos cargar la programación",
                texto = error.orEmpty(), esError = true
            ) { OutlinedButton(onClick = { recarga++ }) { Text("Reintentar") } }

            actual != null && actual.actividades.isEmpty() -> EstadoVacio(
                icono = Icons.Filled.EventBusy, titulo = "No hay actividades este día",
                texto = if (actual.dias.isEmpty()) "Todavía no se publicó la programación."
                else "Elige otro día de la lista para ver su programación."
            )

            actual != null -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        cantidad(actual.actividades.size, "actividad", "actividades") +
                            (if (cargando) " · actualizando…" else ""),
                        style = MaterialTheme.typography.labelMedium, color = VynkMuted
                    )
                }
                itemsIndexed(actual.actividades, key = { _, it -> it.actividad.id }) { i, item ->
                    TarjetaProgramada(
                        item,
                        onAbrir = { if (item.sePuedeAbrir) seleccionada = item.actividad },
                        onUbicacion = { onVerUbicacion(item.actividad) },
                        modifier = Modifier.aparecer(i)
                    )
                }
            }
        }
    }

    seleccionada?.let { a ->
        // Detalle con inscripción individual (US-70 T07). Al cerrar se recarga: el estado «Inscrito» puede cambiar.
        DialogoActividad(a, token, alCerrar = { seleccionada = null; recarga++ },
            onVerActividad = { seleccionada = it }, onVerUbicacion = { seleccionada = null; onVerUbicacion(it) })
    }
}

/**
 * Días con actividades como un calendario horizontal: día de la semana, número grande y cuántas actividades
 * tiene. El elegido va relleno en marino; hoy lleva un punto celeste.
 */
@Composable
private fun SelectorDias(datos: ProgramacionDia, fecha: String, onElegir: (String) -> Unit) {
    val estado = rememberLazyListState()
    val indice = datos.dias.indexOfFirst { it.fecha == fecha }
    LaunchedEffect(indice) { if (indice >= 0) estado.animateScrollToItem(maxOf(0, indice - 1)) }
    LazyRow(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp), state = estado,
        contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(datos.dias, key = { it.fecha }) { dia ->
            val elegido = dia.fecha == fecha
            val esHoy = dia.fecha == datos.hoy
            val fechaLocal = runCatching { java.time.LocalDate.parse(dia.fecha.take(10)) }.getOrNull()
            val semana = fechaLocal?.dayOfWeek?.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.forLanguageTag("es-PE"))
                ?.replace(".", "")?.uppercase() ?: etiquetaDia(dia.fecha, datos.hoy)
            val forma = RoundedCornerShape(18.dp)
            Column(
                Modifier.width(62.dp).clip(forma)
                    .background(if (elegido) VynkNavy else VynkSurface)
                    .border(1.dp, if (elegido) VynkNavy else VynkLine, forma)
                    .presionable { onElegir(dia.fecha) }
                    .semantics { contentDescription = "${nombreDia(dia.fecha)}, ${dia.total} actividades" }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(semana, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                    color = if (elegido) VynkSobreTinta.copy(alpha = 0.75f) else VynkSubtle)
                Text(fechaLocal?.dayOfMonth?.toString() ?: "–", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold, color = if (elegido) VynkSobreTinta else VynkNavy)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (esHoy) Box(Modifier.size(5.dp).clip(RoundedCornerShape(50)).background(VynkSky))
                    Text("${dia.total}", style = MaterialTheme.typography.labelSmall,
                        color = if (elegido) VynkSobreTinta.copy(alpha = 0.75f) else VynkMuted)
                }
            }
        }
    }
}

@Composable
private fun TarjetaProgramada(item: ActividadProgramada, onAbrir: () -> Unit, onUbicacion: () -> Unit, modifier: Modifier = Modifier) {
    val a = item.actividad
    val apagada = item.estadoDia == EstadoDia.CANCELADA || item.estadoDia == EstadoDia.FINALIZADA
    Card(
        colors = CardDefaults.cardColors(containerColor = if (apagada) VynkSurface2 else VynkSurface),
        shape = RoundedCornerShape(20.dp),
        border = if (item.estadoDia == EstadoDia.EN_CURSO) BorderStroke(1.5.dp, VynkOk) else BorderStroke(1.dp, VynkLine),
        modifier = modifier.fillMaxWidth().sombraSuave(RoundedCornerShape(20.dp), if (apagada) 0.dp else 3.dp)
            .presionable(enabled = item.sePuedeAbrir, onClick = onAbrir)
            .semantics { contentDescription = "${a.nombre}, ${rangoHoras(a.horaInicio, a.horaFin)}, ${a.ubicacion}" }
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // US-70 T06: portada (o su ilustración de respaldo por área si no hay o no carga).
            Box(Modifier.size(width = 92.dp, height = 92.dp).clip(RoundedCornerShape(12.dp))) {
                if (a.portadaUrl.isNotBlank()) ImagenPortadaCatalogo(a.portadaUrl, a.nombre, portadaTematica(a), alto = 92.dp)
                else Image(painterResource(portadaTematica(a)), contentDescription = null,
                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(15.dp))
                    Text(rangoHoras(a.horaInicio, a.horaFin), style = MaterialTheme.typography.labelLarge, color = VynkNavy)
                    Spacer(Modifier.weight(1f))
                    EtiquetaEstado(item)
                }
                Text(a.nombre, style = MaterialTheme.typography.titleSmall, color = if (apagada) VynkMuted else VynkNavy,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                // US-71 T02: el lugar en cada tarjeta; tocarlo abre la pantalla de ubicación.
                Row(
                    Modifier.clickable(onClick = onUbicacion).padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Place, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(15.dp))
                    Column {
                        Text(a.ubicacion.ifBlank { UbicacionActividad.POR_CONFIRMAR }, style = MaterialTheme.typography.bodySmall,
                            color = VynkBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (a.ubicacionReferencia.isNotBlank()) Text(a.ubicacionReferencia,
                            style = MaterialTheme.typography.labelSmall, color = VynkSubtle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (item.estadoDia == EstadoDia.PROXIMA && !item.inscrito) {
                    val cupos = estadoCupos(a.cupos)
                    Text(cupos.texto, style = MaterialTheme.typography.labelSmall, color = cupos.tono.color())
                }
            }
        }
    }
}

@Composable
private fun EtiquetaEstado(item: ActividadProgramada) {
    when {
        item.estadoDia == EstadoDia.CANCELADA -> Pildora("Cancelada", VynkErrorSoft, VynkError)
        item.estadoDia == EstadoDia.FINALIZADA -> Pildora("Finalizada", VynkSurface2, VynkMuted)
        item.estadoDia == EstadoDia.EN_CURSO -> Pildora("En curso", VynkOkSoft, VynkOk)
        item.inscrito -> Pildora("Inscrito", VynkBlueSoft, VynkBlue)
        item.actividad.tipoActividad == "competencia" -> Pildora("Competencia", VynkWarnSoft, VynkWarn)
    }
}
