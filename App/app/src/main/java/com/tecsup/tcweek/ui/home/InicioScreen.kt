package com.tecsup.tcweek.ui.home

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

private fun fechaAviso(iso: String): String = runCatching {
    DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Peru).format(Instant.parse(iso).atZone(ZoneId.of("America/Lima")))
}.getOrElse { iso.take(10) }

private fun esReciente(iso: String): Boolean = runCatching {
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
    Column(Modifier.fillMaxSize().background(VynkBackground).verticalScroll(rememberScrollState())) {
        Portada(resumen?.nombre?.ifBlank { null } ?: primerNombre, resumen, hoy, onCatalogo, onProgramacion)
        var idMiProxima by remember { mutableStateOf<String?>(null) }

        // US-74: dónde tengo que estar: lo primero después del saludo.
        TarjetaMiProxima(
            token = token,
            onVerUbicacion = onVerUbicacion,
            onAbrir = { AvisoPendiente.abrir(it) },
            onExplorar = onCatalogo,
            modifier = Modifier.padding(horizontal = 16.dp).padding(top = 18.dp).aparecer(1),
            onCargada = { idMiProxima = it }
        )

        Column(
            Modifier.padding(horizontal = 16.dp).padding(top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (carga.sinConexion) TiraMensaje("Sin conexión: te mostramos tu inicio de ${com.tecsup.tcweek.data.repository.haceCuanto(carga.actualizadoEn, ahora)}.",
                TipoMensaje.SIN_CONEXION)

            // US-81-T06: avisos del campus arriba, para que se vean apenas se entra (antes quedaban al final).
            Box(Modifier.aparecer(2)) { SeccionAvisos(resumen?.avisos) }

            // US-81 T4: mis próximas actividades (la primera ya está en «Mi próxima actividad»).
            Box(Modifier.aparecer(2)) {
                SeccionMisProximas(resumen?.let { proximasVigentes(it, ahora, omitir = idMiProxima) }, ahora,
                    onAbrir = { AvisoPendiente.abrir(it) }, onAgenda = onAgenda, onExplorar = onCatalogo)
            }

            Column(Modifier.aparecer(3), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TituloSeccion("Accesos rápidos")
                // US-82: cada acceso lleva su indicador (lo de hoy, lo que falta confirmar, lo sugerido).
                val paquete = MemoriaPantallas.recomendaciones?.first
                val accesos = listOf(
                    AccesoDef("Agenda", "Mi agenda: tus inscripciones", Icons.Default.Event, ColorSeccion.AGENDA,
                        indicadorAgenda(resumen), onAgenda),
                    AccesoDef("Para ti", "Recomendadas con IA", Icons.Default.AutoAwesome, ColorSeccion.PARA_TI,
                        indicadorRecomendaciones(paquete?.recomendaciones?.size ?: 0), onRecomendaciones),
                    AccesoDef("Asistente", "Asistente con IA: pregunta lo que necesites", Icons.Default.QuestionAnswer,
                        ColorSeccion.ASISTENTE, IndicadorAcceso("IA"), onAsistente),
                    AccesoDef("Actividades", "Catálogo del evento", Icons.Default.Search, ColorSeccion.ACTIVIDADES, null, onCatalogo),
                    AccesoDef("Resultados", "Clasificación: resultados y posiciones", Icons.Default.EmojiEvents,
                        ColorSeccion.CLASIFICACION, null, onResultados),
                    AccesoDef("Por día", "Programación completa", Icons.Default.CalendarMonth,
                        ColorSeccion.PROGRAMACION, null, onProgramacion)
                )
                accesos.chunked(3).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        fila.forEach { a ->
                            AccesoRapido(a.titulo, a.descripcion, a.icono, a.color, Modifier.weight(1f), a.indicador, a.accion)
                        }
                    }
                }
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
 * Encabezado del Inicio, sobrio e institucional (sin fondos animados ni bloques de color): fecha, saludo, una línea
 * de contexto, el buscador (lleva al catálogo) y, si el estudiante ya tiene inscripciones, sus cifras en tarjetas.
 * Se lee igual en claro y en oscuro porque usa la superficie del tema.
 */
@Composable
private fun Portada(nombre: String, resumen: ResumenInicio?, hoy: LocalDate, onCatalogo: () -> Unit, onProgramacion: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(Modifier.aparecer(0), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(nombreDia(hoy.toString()), color = VynkMuted, style = MaterialTheme.typography.labelLarge)
            Text(if (nombre.isBlank()) saludo() else "${saludo()}, $nombre", color = VynkNavy,
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(resumen?.mensaje?.ifBlank { null } ?: "Esto es lo que pasa hoy en el campus.",
                color = VynkMuted, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.aparecer(1)) {
            Buscador(Modifier.weight(1f), onCatalogo)
            BotonCuadrado(Icons.Default.CalendarMonth, "Programación por día", onProgramacion)
        }
        // US-81: resumen en cifras, cada una en su tarjeta.
        if (resumen != null && resumen.inscritas > 0) FilaCifras(resumen, Modifier.aparecer(2))
    }
}

/** Buscador de la portada: se ve como un campo, pero abre el catálogo (donde está la búsqueda real). */
@Composable
private fun Buscador(modifier: Modifier, onClick: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier.height(48.dp).clip(forma).background(VynkSurface)
            .border(1.dp, VynkLine, forma)
            .presionable(onClick = onClick)
            .semantics { contentDescription = "Buscar actividades" }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = VynkSubtle, modifier = Modifier.size(20.dp))
        Text("Buscar actividades", color = VynkSubtle, style = MaterialTheme.typography.bodyMedium,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun BotonCuadrado(icono: ImageVector, descripcion: String, onClick: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    Box(
        Modifier.size(48.dp).clip(forma).background(VynkSurface).border(1.dp, VynkLine, forma).presionable(onClick = onClick)
            .semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = VynkNavy, modifier = Modifier.size(22.dp))
    }
}

/** Cifras del estudiante en tarjetas iguales: hoy, esta semana, inscritas y, si hay, equipos por confirmar. */
@Composable
private fun FilaCifras(resumen: ResumenInicio, modifier: Modifier = Modifier) {
    val cifras = buildList {
        add(Triple(resumen.hoy, "Hoy", false))
        add(Triple(resumen.semana, "Esta semana", false))
        add(Triple(resumen.inscritas, if (resumen.inscritas == 1) "Inscrita" else "Inscritas", false))
        if (resumen.equiposPorConfirmar > 0) add(Triple(resumen.equiposPorConfirmar, "Por confirmar", true))
    }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        cifras.forEach { (valor, texto, alerta) -> Cifra(valor, texto, alerta, Modifier.weight(1f)) }
    }
}

@Composable
private fun Cifra(valor: Int, texto: String, alerta: Boolean = false, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(14.dp)
    Column(
        modifier.clip(forma).background(if (alerta) VynkWarnSoft else VynkSurface)
            .border(1.dp, if (alerta) VynkWarn.copy(alpha = 0.35f) else VynkLine, forma)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {}
    ) {
        Text("$valor", color = if (alerta) VynkWarn else VynkNavy, style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(texto, color = VynkMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
