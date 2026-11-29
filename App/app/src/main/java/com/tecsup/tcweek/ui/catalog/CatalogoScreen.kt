package com.tecsup.tcweek.ui.catalog

import com.tecsup.tcweek.data.remote.mensajeAmigable

import com.tecsup.tcweek.ui.components.EstadoImagen
import com.tecsup.tcweek.ui.components.Esqueleto
import com.tecsup.tcweek.ui.components.rememberImagenRemota
import androidx.compose.material.icons.filled.EmojiEvents

import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Search
import com.tecsup.tcweek.ui.components.CabeceraColor
import com.tecsup.tcweek.ui.components.ChipCabecera
import com.tecsup.tcweek.ui.components.CifraCabecera
import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.agenda.BotonNoPuedoAsistir
import com.tecsup.tcweek.ui.agenda.HojaNoPuedoAsistir
import com.tecsup.tcweek.ui.components.EstadoVacio
import android.content.Intent
import android.net.Uri
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.tecsup.tcweek.R
import com.tecsup.tcweek.data.remote.InscripcionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.data.remote.ActividadCatalogo
import com.tecsup.tcweek.data.repository.AuthRepository
import com.tecsup.tcweek.data.remote.CatalogoApi
import com.tecsup.tcweek.ui.components.EsqueletoTarjetas
import com.tecsup.tcweek.ui.components.aparecer
import com.tecsup.tcweek.ui.components.presionable
import com.tecsup.tcweek.ui.components.sombraSuave
import androidx.compose.ui.graphics.Brush
import com.tecsup.tcweek.domain.FiltrosCatalogo
import com.tecsup.tcweek.domain.Franja
import com.tecsup.tcweek.domain.OpcionesFiltro
import androidx.compose.runtime.saveable.rememberSaveable
import com.tecsup.tcweek.domain.CambiosAgenda
import com.tecsup.tcweek.domain.RespaldoPortada
import com.tecsup.tcweek.domain.portadaRemotaSegura
import com.tecsup.tcweek.domain.respaldoPortada
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.CancellationException
import androidx.compose.material.icons.filled.Place
import com.tecsup.tcweek.ui.components.EtiquetaArea
import com.tecsup.tcweek.ui.components.Pildora
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSubtle
import com.tecsup.tcweek.ui.theme.colorArea
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.AutoAwesome
import com.tecsup.tcweek.ui.theme.VynkSky
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.data.repository.PreferenciasApp
import com.tecsup.tcweek.data.repository.PreferenciasLocales
import com.tecsup.tcweek.domain.EstadoCatalogo
import com.tecsup.tcweek.domain.depurarEstadoCatalogo
import com.tecsup.tcweek.domain.ResultadoCatalogo
import com.tecsup.tcweek.domain.seccionesCatalogo
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.VynkWarnSoft
import com.tecsup.tcweek.ui.theme.VynkAzulMarca
import com.tecsup.tcweek.ui.theme.VynkCelesteMarca
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkErrorSoft
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.VynkText

/** Catálogo: las actividades publicadas, agrupadas por día. */
@Composable
fun CatalogoScreen(onProgramacion: () -> Unit = {}, onVerUbicacion: (ActividadCatalogo) -> Unit = {}) {
    val context = LocalContext.current
    val repository = remember(context) { AuthRepository(context) }
    val token = remember { repository.currentSession()?.llave.orEmpty() }
    var actividades by remember { mutableStateOf<List<ActividadCatalogo>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableIntStateOf(0) }
    var seleccionada by remember { mutableStateOf<ActividadCatalogo?>(null) }
    // US-73 + US-84 T06: los filtros elegidos se recuerdan en el celular entre aperturas (estado visual).
    // Lo que el servidor ya no ofrece (una categoría eliminada) se descarta al recibir sus opciones.
    val locales = remember(context) { PreferenciasLocales(context) }
    val guardado = remember(locales) { locales.estadoCatalogo() }
    var franjaId by rememberSaveable { mutableStateOf(guardado.franja) }
    var categoriaId by rememberSaveable { mutableStateOf(guardado.categoria) }
    var areaId by rememberSaveable { mutableStateOf(guardado.area) }
    // US-80 T2 + US-84: «Para ti primero» o «Por fecha» es preferencia de la cuenta (vale en todos sus celulares).
    val porFecha = PreferenciasApp.porFecha
    // Igual que la web: búsqueda por texto y tipo (competencias u otras), aplicados en el teléfono.
    // El texto buscado no se guarda: es de esta visita.
    var busqueda by rememberSaveable { mutableStateOf("") }
    var tipoId by rememberSaveable { mutableStateOf(TipoCatalogo.de(guardado.tipo).id) }
    LaunchedEffect(franjaId, categoriaId, areaId, tipoId) {
        locales.guardarEstadoCatalogo(EstadoCatalogo(franjaId, categoriaId, areaId, tipoId))
    }
    val filtros = FiltrosCatalogo(Franja.de(franjaId), categoriaId, areaId, porFecha)
    var opciones by remember { mutableStateOf(OpcionesFiltro()) }
    var resultado by remember { mutableStateOf(ResultadoCatalogo(emptyList(), OpcionesFiltro())) }

    // US-73 T03: cada cambio de filtro pide al servidor la lista filtrada; el pedido anterior se cancela solo.
    LaunchedEffect(token, recarga, filtros) {
        cargando = true
        error = null
        try {
            val nuevo = CatalogoApi.buscar(token, filtros)
            resultado = nuevo
            actividades = nuevo.actividades
            opciones = nuevo.opciones
            // US-84 T06: el servidor manda. Si un filtro recordado ya no existe, se quita (y se vuelve a pedir).
            val actual = EstadoCatalogo(franjaId, categoriaId, areaId, tipoId)
            val depurado = depurarEstadoCatalogo(actual, nuevo.opciones)
            if (depurado != actual) {
                franjaId = depurado.franja
                categoriaId = depurado.categoria
                areaId = depurado.area
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = mensajeAmigable(e, "No se pudo cargar el catálogo.")
        } finally {
            cargando = false
        }
    }

    val visibles = remember(actividades, busqueda, tipoId) { filtrarCatalogo(actividades, busqueda, TipoCatalogo.de(tipoId)) }
    val filtrosLocales = (if (busqueda.isNotBlank()) 1 else 0) + (if (tipoId != TipoCatalogo.TODAS.id) 1 else 0)
    val hayFiltros = filtros.activos + filtrosLocales > 0
    val secciones = remember(resultado, visibles) { seccionesCatalogo(resultado.copy(actividades = visibles)) }
    val grupos = remember(secciones) { agruparPorDia(secciones.resto, { it.fecha }, { it.horaInicio }) }

    Column(modifier = Modifier.fillMaxSize().background(com.tecsup.tcweek.ui.theme.VynkBackground)) {
        CabeceraColor(
            titulo = "Actividades",
            subtitulo = when {
                cargando -> "Cargando…"
                hayFiltros -> cantidad(visibles.size, "resultado", "resultados")
                else -> cantidad(visibles.size, "disponible", "disponibles")
            },
            icono = Icons.Filled.Search,
            color = ColorSeccion.ACTIVIDADES,
            acciones = {
                IconButton(onClick = onProgramacion) {
                    Icon(Icons.Filled.Event, contentDescription = "Programación por día", tint = Color.White)
                }
                IconButton(onClick = { recarga++ }, enabled = !cargando) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Actualizar", tint = Color.White)
                }
            }
        )
        BarraFiltros(
            filtros = filtros,
            opciones = opciones,
            busqueda = busqueda,
            onBusqueda = { busqueda = it },
            tipo = TipoCatalogo.de(tipoId),
            onTipo = { tipoId = it.id },
            // Solo tiene sentido elegir el orden si hay intereses guardados.
            mostrarOrden = resultado.intereses.isNotEmpty() || porFecha,
            onOrden = { valor -> PreferenciasApp.cambiarOrden(valor) },
            onCambiar = { nuevo ->
                franjaId = nuevo.franja?.id.orEmpty()
                categoriaId = nuevo.categoria
                areaId = nuevo.area
            }
        )

        when {
            cargando -> EsqueletoTarjetas(3)

            error != null -> EstadoVacio(
                icono = Icons.Filled.ErrorOutline,
                titulo = "No pudimos cargar las actividades",
                texto = error.orEmpty(),
                esError = true
            ) {
                OutlinedButton(onClick = { recarga++ }) { Text("Reintentar") }
            }

            visibles.isEmpty() && hayFiltros -> EstadoVacio(
                icono = Icons.Filled.Search,
                titulo = "Sin resultados",
                texto = "Prueba con otra palabra o quita los filtros."
            ) {
                OutlinedButton(onClick = {
                    franjaId = ""; categoriaId = ""; areaId = ""; busqueda = ""; tipoId = TipoCatalogo.TODAS.id
                }) { Text("Quitar filtros") }
            }

            actividades.isEmpty() -> EstadoVacio(
                icono = Icons.Filled.Event,
                titulo = "Todavía no hay actividades",
                texto = "Las actividades publicadas aparecerán aquí."
            )

            // Rejilla de 2 columnas en el teléfono (3 o más en tablet): se ve más actividad sin hacer scroll.
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // US-80 T3: primero lo que te interesa.
                if (secciones.paraTi.isNotEmpty()) {
                    item(key = "para-ti", span = { GridItemSpan(maxLineSpan) }) {
                        EncabezadoParaTi(secciones.paraTi.size, resultado.intereses)
                    }
                    itemsIndexed(secciones.paraTi, key = { _, a -> "pt-" + a.id }) { i, actividad ->
                        Box(Modifier.aparecer(i % 6)) { TarjetaActividad(actividad) { seleccionada = actividad } }
                    }
                    if (secciones.resto.isNotEmpty()) item(key = "mas", span = { GridItemSpan(maxLineSpan) }) {
                        Text("Más actividades", style = MaterialTheme.typography.titleMedium, color = VynkNavy,
                            fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 10.dp))
                    }
                }
                grupos.forEach { grupo ->
                    item(key = "dia-${grupo.fecha}", span = { GridItemSpan(maxLineSpan) }) {
                        EncabezadoDia(nombreDia(grupo.fecha), cantidad(grupo.items.size, "actividad", "actividades"))
                    }
                    itemsIndexed(grupo.items, key = { _, a -> a.id }) { i, actividad ->
                        Box(Modifier.aparecer(i % 6)) { TarjetaActividad(actividad) { seleccionada = actividad } }
                    }
                }
            }
        }
        if (seleccionada != null) {
            DialogoActividad(seleccionada!!, token, alCerrar = { seleccionada = null; recarga++ }, onVerActividad = { seleccionada = it },
                onVerUbicacion = { seleccionada = null; onVerUbicacion(it) })
        }
    }
}

/** US-80 T3: marca «Para ti» sobre la portada. */
@Composable
fun InsigniaParaTi(modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(VynkCelesteMarca, VynkAzulMarca)))
            .padding(horizontal = 10.dp, vertical = 5.dp).semantics { contentDescription = "Para ti" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
        Text("Para ti", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EncabezadoParaTi(total: Int, intereses: List<String>) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(VynkCelesteMarca, VynkAzulMarca))),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text("Para ti · " + cantidad(total, "actividad", "actividades"), style = MaterialTheme.typography.titleMedium, color = VynkNavy)
            if (intereses.isNotEmpty()) Text("Según tus intereses: " + intereses.take(4).joinToString(", "),
                style = MaterialTheme.typography.bodySmall, color = VynkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Tarjeta de la rejilla (misma información que la tarjeta de la web): portada con la fecha y la hora, área con su
 * color, nombre en 2 líneas, lugar y cupos. Todas miden lo mismo para que la rejilla quede pareja. Competencia y
 * «Para ti» van como íconos sobre la foto (menos texto). El detalle completo se abre al tocarla.
 */
@Composable
private fun TarjetaActividad(a: ActividadCatalogo, onClick: () -> Unit) {
    val cupos = estadoCupos(a.cupos)
    val area = colorArea(a.areaTecsup)
    val forma = RoundedCornerShape(16.dp)
    val categoria = estiloCategoria(id = a.categoriaId)
    val fecha = diaYMes(a.fecha)

    Column(
        Modifier.fillMaxWidth().sombraSuave(forma, 3.dp).clip(forma).background(VynkSurface)
            .border(1.dp, VynkLine, forma).presionable(onClick = onClick)
    ) {
        Box(Modifier.fillMaxWidth().height(112.dp)) {
            if (a.portadaUrl.isNotBlank()) ImagenPortadaCatalogo(a.portadaUrl, a.nombre, portadaTematica(a), alto = 112.dp)
            else Image(painter = painterResource(id = portadaTematica(a)), contentDescription = null,
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(112.dp))
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.5f to Color.Transparent, 1f to Color(0xCC071C3F))))
            // Fecha como en la web: día grande y mes corto.
            if (fecha != null) Column(
                Modifier.align(Alignment.TopStart).padding(8.dp).clip(RoundedCornerShape(10.dp)).background(Color.White)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(fecha.first, color = VynkBrand, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold,
                    lineHeight = 18.sp)
                Text(fecha.second, color = VynkBrand, style = MaterialTheme.typography.labelSmall, lineHeight = 12.sp)
            }
            Row(Modifier.align(Alignment.TopEnd).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (a.tipoActividad == "competencia") InsigniaIcono(Icons.Filled.EmojiEvents, "Competencia", VynkBrand)
                if (a.paraTi) InsigniaIcono(Icons.Filled.AutoAwesome, "Para ti", VynkAzulMarca)
            }
            Row(
                Modifier.align(Alignment.BottomStart).padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                Text(rangoHoras(a.horaInicio, a.horaFin), color = Color.White, style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 9.dp, bottom = 11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            // Área tal como llega del servidor; si no tiene, la categoría.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(if (a.areaTecsup.isNotBlank()) area.fuerte else VynkBlue))
                Text(a.areaTecsup.ifBlank { categoria.nombre.ifBlank { "General" } }, style = MaterialTheme.typography.labelSmall,
                    color = VynkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(a.nombre, style = MaterialTheme.typography.titleSmall, color = VynkNavy, fontWeight = FontWeight.Bold,
                minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.Place, contentDescription = null, tint = VynkSubtle, modifier = Modifier.size(13.dp))
                Text(a.ubicacion.ifBlank { "Lugar por confirmar" }, style = MaterialTheme.typography.bodySmall, color = VynkMuted,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(cupos.texto, style = MaterialTheme.typography.labelSmall, color = cupos.tono.color(), fontWeight = FontWeight.Bold,
                maxLines = 1)
        }
    }
}

/** Ícono redondo sobre la portada (competencia, «Para ti»): se entiende sin texto y lo lee el lector de pantalla. */
@Composable
private fun InsigniaIcono(icono: androidx.compose.ui.graphics.vector.ImageVector, descripcion: String, fondo: Color) {
    Box(
        Modifier.size(26.dp).clip(RoundedCornerShape(50)).background(fondo).border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(50))
            .semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center
    ) { Icon(icono, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp)) }
}
