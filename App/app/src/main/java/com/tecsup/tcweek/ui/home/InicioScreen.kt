package com.tecsup.tcweek.ui.home

import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import com.tecsup.tcweek.domain.IrAAvisos
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.catalog.TipoMensaje
import com.tecsup.tcweek.ui.catalog.TiraMensaje
import com.tecsup.tcweek.ui.catalog.nombreDia
import com.tecsup.tcweek.ui.components.relojMinutos
import com.tecsup.tcweek.ui.components.rememberCargaProgramada
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSubtle
import com.tecsup.tcweek.ui.theme.colorArea
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.ui.layout.layout
import com.tecsup.tcweek.domain.AvisoPendiente
import com.tecsup.tcweek.ui.components.Esqueleto
import com.tecsup.tcweek.ui.components.IconoDegradado
import com.tecsup.tcweek.ui.components.aparecer
import com.tecsup.tcweek.ui.components.presionable
import com.tecsup.tcweek.ui.components.sombraSuave
import com.tecsup.tcweek.ui.theme.VynkSky
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.R
import com.tecsup.tcweek.data.repository.AuthRepository
import com.tecsup.tcweek.data.remote.InicioApi
import com.tecsup.tcweek.data.repository.MemoriaPantallas
import com.tecsup.tcweek.data.remote.ResumenInicio
import com.tecsup.tcweek.data.remote.leerResumenInicio
import com.tecsup.tcweek.data.remote.proximasVigentes
import androidx.compose.ui.text.font.FontWeight
import com.tecsup.tcweek.ui.components.AccesoRapido
import com.tecsup.tcweek.ui.components.IndicadorAcceso
import com.tecsup.tcweek.ui.components.Pildora
import com.tecsup.tcweek.ui.components.Tarjeta
import com.tecsup.tcweek.ui.components.TextoSuave
import com.tecsup.tcweek.ui.components.TituloSeccion
import com.tecsup.tcweek.ui.theme.*
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val Peru = Locale.forLanguageTag("es-PE")

internal fun fechaAviso(iso: String): String = runCatching {
    DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Peru).format(Instant.parse(iso).atZone(ZoneId.of("America/Lima")))
}.getOrElse { iso.take(10) }

internal fun esReciente(iso: String): Boolean = runCatching {
    Instant.parse(iso).isAfter(Instant.now().minusSeconds(3 * 24 * 3600))
}.getOrDefault(false)

@Composable
fun InicioScreen(
    onCatalogo: () -> Unit = {},
    onRecomendaciones: () -> Unit = {},
    onAgenda: () -> Unit = {},
    onAsistente: () -> Unit = {},
    onResultados: () -> Unit = {},
    onProgramacion: () -> Unit = {},
    onVerUbicacion: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val sesion = remember(context) { AuthRepository(context).currentSession() }
    val token = sesion?.llave.orEmpty()
    val primerNombre = sesion?.nombre.orEmpty().trim().split(" ").firstOrNull().orEmpty()
    // US-81 T2/T3: todo el inicio en una llamada, con carga programada (se ve al instante con lo guardado, se
    // actualiza cada 2 minutos, al inscribirse o cancelar, y los avisos nuevos llegan solos).
    val carga = rememberCargaProgramada(
        clave = InicioApi.CLAVE,
        memoria = { MemoriaPantallas.inicio },
        recordar = { datos, marca -> MemoriaPantallas.inicio = datos to marca },
        desdeJson = { json, en -> leerResumenInicio(org.json.JSONObject(json), en) },
        vence = { datos, _ -> datos.vigenteHasta },
        cargar = { t -> InicioApi.cargar(t) }
    )
    val resumen = carga.datos
    val ahora = relojMinutos()

    val hoy = remember { LocalDate.now(java.time.ZoneId.of("America/Lima")) }
    val desplazamiento = rememberScrollState()
    var posicionAvisos by remember { mutableStateOf(0) }
    var origenY by remember { mutableStateOf(0f) }
    // La campana de la barra superior trae aquí y baja hasta los avisos.
    val pedidoAvisos by IrAAvisos.pedido.collectAsState()
    LaunchedEffect(pedidoAvisos, posicionAvisos) {
        if (pedidoAvisos && posicionAvisos > 0) {
            desplazamiento.animateScrollTo(posicionAvisos)
            IrAAvisos.consumir()
        }
    }
    Column(Modifier.fillMaxSize().background(VynkBackground).onGloballyPositioned { origenY = it.positionInRoot().y }
        .verticalScroll(desplazamiento)) {
        var idMiProxima by remember { mutableStateOf<String?>(null) }
        val paquete = MemoriaPantallas.recomendaciones?.first
        val accesos = listOf(
            AccesoDef("Agenda", "Mi agenda: tus inscripciones", Icons.Outlined.Event, ColorSeccion.AGENDA,
                indicadorAgenda(resumen), onAgenda),
            AccesoDef("Para ti", "Recomendadas con IA", Icons.Outlined.AutoAwesome, ColorSeccion.PARA_TI,
                indicadorRecomendaciones(paquete?.recomendaciones?.size ?: 0), onRecomendaciones),
            AccesoDef("Asistente", "Asistente con IA: pregunta lo que necesites", Icons.Outlined.Forum,
                ColorSeccion.ASISTENTE, null, onAsistente),
            AccesoDef("Resultados", "Clasificación: resultados y posiciones", Icons.Outlined.EmojiEvents,
                ColorSeccion.CLASIFICACION, null, onResultados),
            AccesoDef("Por día", "Programación completa", Icons.Outlined.CalendarMonth,
                ColorSeccion.PROGRAMACION, null, onProgramacion),
            AccesoDef("Actividades", "Catálogo del evento", Icons.Outlined.Explore, ColorSeccion.ACTIVIDADES, null, onCatalogo)
        )
        // Encabezado azul de marca con el saludo y el buscador; debajo, la barra de accesos de lado a lado.
        Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(VynkBrand, VynkBrandMid)))) {
            Portada(resumen?.nombre?.ifBlank { null } ?: primerNombre, resumen, hoy, onCatalogo)
        }
        BarraAccesos(accesos, Modifier.aparecer(2))

        Column(
            Modifier.padding(horizontal = 16.dp).padding(top = 22.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (carga.sinConexion) TiraMensaje("Sin conexión: te mostramos tu inicio de ${com.tecsup.tcweek.data.repository.haceCuanto(carga.actualizadoEn, ahora)}.",
                TipoMensaje.SIN_CONEXION)

            // Primero los avisos del campus…
            Box(Modifier.aparecer(3).onGloballyPositioned {
                posicionAvisos = (it.positionInRoot().y - origenY + desplazamiento.value).toInt().coerceAtLeast(1)
            }) {
                SeccionAvisos(resumen?.avisos)
            }

            // …y después las actividades: dónde tengo que estar (US-74) y lo que sigue.
            CabeceraSeccion("Tu próxima actividad", "Agenda", onAgenda)
            TarjetaMiProxima(
                token = token,
                onVerUbicacion = onVerUbicacion,
                onAbrir = { AvisoPendiente.abrir(it) },
                onExplorar = onCatalogo,
                modifier = Modifier.aparecer(3),
                onCargada = { idMiProxima = it }
            )

            // US-81 T4: mis próximas actividades (la primera ya está en «Mi próxima actividad»).
            Box(Modifier.aparecer(2)) {
                SeccionMisProximas(resumen?.let { proximasVigentes(it, ahora, omitir = idMiProxima) }, ahora,
                    onAbrir = { AvisoPendiente.abrir(it) }, onAgenda = onAgenda, onExplorar = onCatalogo)
            }

            // US-81-T07: actividades y competencias destacadas, siempre con portada.
            Box(Modifier.aparecer(4)) { SeccionDestacadas(resumen?.destacadas, onAbrir = { AvisoPendiente.abrir(it) }, onVerTodo = onCatalogo) }

            // US-72: lo que empieza pronto en el campus.
            Box(Modifier.aparecer(6)) { TarjetaProximamente(token, omitir = idMiProxima) }
        }
    }
}

/** Saludo según la hora de Lima: más formal que «Hola». */
private fun saludo(): String = when (java.time.LocalTime.now(ZoneId.of("America/Lima")).hour) {
    in 5..11 -> "Buenos días"
    in 12..18 -> "Buenas tardes"
    else -> "Buenas noches"
}

/**
 * Encabezado del Inicio sobre el azul de marca: fecha, saludo y el buscador (lleva al catálogo). Abajo deja aire
 * para que la tarjeta de accesos flote sobre el borde del azul.
 */
@Composable
private fun Portada(nombre: String, resumen: ResumenInicio?, hoy: LocalDate, onCatalogo: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(nombreDia(hoy.toString()), color = Color.White.copy(alpha = 0.68f), style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.aparecer(0))
        Text(if (nombre.isBlank()) saludo() else "${saludo()}, $nombre", color = Color.White,
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.aparecer(0))
        resumen?.mensaje?.ifBlank { null }?.let {
            Text(it, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Buscador(Modifier.fillMaxWidth().padding(top = 12.dp).aparecer(1), onCatalogo)
    }
}

/** Buscador sobre el azul: translúcido, abre el catálogo (donde está la búsqueda real). */
@Composable
private fun Buscador(modifier: Modifier, onClick: () -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    Row(
        modifier.height(46.dp).clip(forma).background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), forma)
            .presionable(onClick = onClick)
            .semantics { contentDescription = "Buscar actividades" }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(20.dp))
        Text("Buscar actividades, lugares o temas", color = Color.White.copy(alpha = 0.72f),
            style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Barra de accesos de lado a lado (sin márgenes): una sola fila que se desliza; línea fina arriba y abajo. */
@Composable
private fun BarraAccesos(accesos: List<AccesoDef>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().background(VynkSurface)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 14.dp)
        ) {
            accesos.forEach { a -> AccesoCircular(a) }
        }
        HorizontalDivider(color = VynkLine)
    }
}

@Composable
private fun AccesoCircular(a: AccesoDef) {
    val lectura = a.titulo + ". " + a.descripcion + (a.indicador?.let { ". " + it.texto } ?: "")
    Column(
        Modifier.width(72.dp).clip(RoundedCornerShape(14.dp)).presionable(onClick = a.accion).padding(vertical = 2.dp)
            .semantics(mergeDescendants = true) { contentDescription = lectura },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box {
            Box(Modifier.size(48.dp).clip(CircleShape).background(VynkBlueSoft), contentAlignment = Alignment.Center) {
                Icon(a.icono, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(22.dp))
            }
            a.indicador?.let { ind ->
                Text(
                    ind.texto.substringBefore(' '), color = VynkSurface, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-4).dp)
                        .clip(RoundedCornerShape(50)).background(VynkSurface).padding(2.dp)
                        .clip(RoundedCornerShape(50)).background(if (ind.alerta) VynkWarn else VynkBlue)
                        .padding(horizontal = 5.dp, vertical = 0.dp)
                )
            }
        }
        Text(a.titulo, color = VynkText, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Título de sección sobrio: mayúsculas pequeñas en gris y, a la derecha, «Ver …». */
@Composable
internal fun CabeceraSeccion(titulo: String, accion: String? = null, onAccion: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo.uppercase(), color = VynkSubtle, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
            modifier = Modifier.weight(1f))
        if (accion != null) Row(
            Modifier.clip(RoundedCornerShape(50)).presionable(onClick = onAccion).padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(accion, color = VynkBlue, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun MetaAviso(iso: String, claro: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (esReciente(iso)) Pildora("Nuevo", VynkSky, VynkSobreTinta)
        Text(fechaAviso(iso), style = MaterialTheme.typography.labelSmall, color = if (claro) VynkSobreMarca else VynkSubtle)
    }
}

/** Foto del aviso (se descarga una vez y queda en memoria): si no carga, no deja un hueco vacío. */
@Composable
internal fun FotoAviso(url: String, alto: androidx.compose.ui.unit.Dp = 150.dp, respaldo: @Composable () -> Unit = {}) {
    val estado = com.tecsup.tcweek.ui.components.rememberImagenRemota(url)
    if (estado is com.tecsup.tcweek.ui.components.EstadoImagen.Lista) Image(estado.imagen, contentDescription = null,
        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(alto))
    else respaldo()
}

/** Un acceso rápido del Inicio: a dónde lleva, cómo se ve y qué indicador muestra. */
private class AccesoDef(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
    val color: Color,
    val indicador: IndicadorAcceso?,
    val accion: () -> Unit
)

/** Indicador de «Mi agenda»: lo que falta confirmar manda; si no, lo de hoy; si no, el total de inscripciones. */
private fun indicadorAgenda(resumen: ResumenInicio?): IndicadorAcceso? = when {
    resumen == null -> null
    resumen.equiposPorConfirmar > 0 -> IndicadorAcceso("${resumen.equiposPorConfirmar}", alerta = true)
    resumen.hoy > 0 -> IndicadorAcceso("${resumen.hoy} hoy")
    resumen.inscritas > 0 -> IndicadorAcceso("${resumen.inscritas}")
    else -> null
}

/** Indicador de «Para ti»: cuántas recomendaciones hay ya cargadas (nada si todavía no se pidieron). */
private fun indicadorRecomendaciones(cantidad: Int): IndicadorAcceso? =
    if (cantidad <= 0) null else IndicadorAcceso("$cantidad")
