package com.tecsup.tcweek.ui.agenda

import com.tecsup.tcweek.data.remote.mensajeAmigable

import com.tecsup.tcweek.ui.catalog.colorCategoria
import com.tecsup.tcweek.ui.components.presionable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.lazy.itemsIndexed
import com.tecsup.tcweek.recordatorios.RecordatoriosLocales
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Schedule
import com.tecsup.tcweek.ui.components.CabeceraColor
import com.tecsup.tcweek.ui.components.ChipCabecera
import com.tecsup.tcweek.ui.components.CifraCabecera
import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.catalog.ColorAzul
import com.tecsup.tcweek.ui.catalog.ColorBorde
import com.tecsup.tcweek.ui.catalog.ColorGris
import com.tecsup.tcweek.ui.catalog.ColorMarino
import com.tecsup.tcweek.ui.catalog.DatoConIcono
import com.tecsup.tcweek.ui.catalog.EncabezadoDia
import com.tecsup.tcweek.ui.catalog.EtiquetaCategoria
import com.tecsup.tcweek.ui.catalog.agruparPorDia
import com.tecsup.tcweek.ui.catalog.cantidad
import com.tecsup.tcweek.ui.catalog.estiloCategoria
import com.tecsup.tcweek.ui.catalog.fechaValida
import com.tecsup.tcweek.ui.catalog.nombreDia
import com.tecsup.tcweek.ui.components.EstadoVacio
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.data.remote.ActividadAgenda
import com.tecsup.tcweek.data.remote.AgendaApi
import com.tecsup.tcweek.domain.CambiosAgenda
import com.tecsup.tcweek.data.remote.AlternativasCruceApi
import com.tecsup.tcweek.data.remote.AvisoAlternativasCruce
import com.tecsup.tcweek.data.repository.SesionGuardada
import kotlinx.coroutines.CancellationException
import java.time.LocalDate
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkOkSoft
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSubtle
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.tonoSuave

enum class PestanaAgenda { PROXIMAS, PASADAS, TODAS }

/**
 * Lo que muestra cada pestaña de la agenda, siempre de la más antigua a la más reciente:
 * Próximas = desde hoy; Pasadas = antes de hoy; Todas = todo. Lógica pura para poder probarla.
 */
fun filtrarAgenda(items: List<ActividadAgenda>, filtro: PestanaAgenda, hoy: String): List<ActividadAgenda> =
    items.filter { fechaValida(it.fecha) != null }
        .filter {
            when (filtro) {
                PestanaAgenda.PROXIMAS -> it.fecha >= hoy
                PestanaAgenda.PASADAS -> it.fecha < hoy
                PestanaAgenda.TODAS -> true
            }
        }
        .sortedWith(compareBy({ it.fecha }, { it.inicio }))

/** «Hoy · domingo 29 de noviembre», «Mañana · …» o solo el día. */
fun tituloDia(fecha: String?, hoy: String): String {
    val dia = nombreDia(fecha)
    val manana = runCatching { LocalDate.parse(hoy).plusDays(1).toString() }.getOrNull()
    return when (fecha) {
        hoy -> "Hoy · $dia"
        manana -> "Mañana · $dia"
        else -> dia
    }
}

/** Códigos internos de categoría («vynk120-cat-1», ids de Mongo): no se muestran al estudiante. */
fun esCodigoInterno(texto: String): Boolean {
    val t = texto.trim()
    return t.isEmpty() || t == "null" || Regex("[0-9a-f]{24}").matches(t) || (Regex("[a-z0-9_-]+").matches(t) && t.any { it.isDigit() })
}

/** Agenda: las actividades en las que está inscrita la persona, agrupadas por día. */
@Composable
fun AgendaScreen(onVerSugerida: () -> Unit = {}, onVerHuecos: () -> Unit = {}) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<ActividadAgenda>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    // Por defecto lo que viene; las pasadas quedan en su propia pestaña. Siempre de la más antigua a la más reciente.
    var filtro by remember { mutableStateOf(PestanaAgenda.PROXIMAS) }
    var avisos by remember { mutableStateOf<List<AvisoAlternativasCruce>>(emptyList()) }
    var errorCruces by remember { mutableStateOf<String?>(null) }
    // Llegó una cancelación o un cambio de horario o de lugar: se vuelve a cargar la agenda.
    val cambiosAgenda by CambiosAgenda.version.collectAsState()

    LaunchedEffect(reload, cambiosAgenda) {
        loading = true
        error = null
        try {
            val token = SesionGuardada(context).leer()?.llave ?: throw IllegalStateException("Inicia sesión para consultar tu agenda.")
            items = AgendaApi.cargar(token)
            // Cada vez que cambia la agenda, los recordatorios del teléfono se ajustan solos.
            RecordatoriosLocales.sincronizarAgenda(context, items)
            // Un fallo en alternativas nunca impide consultar la agenda del estudiante.
            errorCruces = null
            avisos = emptyList()
            try {
                val cruces = AlternativasCruceApi.cruces(token)
                avisos = cruces.map { cruce ->
                    try {
                        AvisoAlternativasCruce(cruce, AlternativasCruceApi.alternativas(token, cruce.id))
                    } catch (e: CancellationException) { throw e }
                      catch (e: Exception) { AvisoAlternativasCruce(cruce, error = mensajeAmigable(e, "No se pudieron cargar alternativas.")) }
                }
            } catch (e: CancellationException) { throw e }
              catch (e: Exception) { errorCruces = "No se pudieron consultar los cruces: ${mensajeAmigable(e)}" }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = mensajeAmigable(e, "No se pudo cargar la agenda.")
        } finally {
            loading = false
        }
    }

    val hoy = LocalDate.now().toString()
    val visibles = filtrarAgenda(items, filtro, hoy)
    val grupos = agruparPorDia(visibles, { it.fecha }, { it.inicio })

    Column(modifier = Modifier.fillMaxSize().background(com.tecsup.tcweek.ui.theme.VynkBackground)) {
        CabeceraColor(
            titulo = "Mi agenda",
            subtitulo = if (loading) "Cargando…" else cantidad(items.size, "inscripción", "inscripciones"),
            icono = Icons.Filled.Event,
            color = ColorSeccion.AGENDA,
            extra = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipCabecera("Próximas", elegido = filtro == PestanaAgenda.PROXIMAS) { filtro = PestanaAgenda.PROXIMAS }
                    ChipCabecera("Pasadas", elegido = filtro == PestanaAgenda.PASADAS) { filtro = PestanaAgenda.PASADAS }
                    ChipCabecera("Todas", elegido = filtro == PestanaAgenda.TODAS) { filtro = PestanaAgenda.TODAS }
                }
            }
        )
        // Herramientas de la agenda: dos accesos compactos, en lugar de botones grandes en la cabecera.
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HerramientaAgenda("Agenda IA", "Arma tu semana", Icons.Filled.AutoAwesome, ColorSeccion.PARA_TI,
                Modifier.weight(1f), onVerSugerida)
            HerramientaAgenda("Horas libres", "Tus huecos libres", Icons.Filled.Schedule, ColorSeccion.AGENDA,
                Modifier.weight(1f), onVerHuecos)
        }
        Spacer(Modifier.height(8.dp))

        when {
            loading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ColorAzul)
            }

            error != null -> EstadoVacio(
                icono = Icons.Filled.ErrorOutline,
                titulo = "No pudimos cargar tu agenda",
                texto = error.orEmpty(),
                esError = true
            ) {
                OutlinedButton(onClick = { reload++ }) { Text("Reintentar") }
            }

            visibles.isEmpty() -> EstadoVacio(
                icono = Icons.Filled.Event,
                titulo = "Tu agenda está lista para empezar",
                texto = when (filtro) {
                    PestanaAgenda.PROXIMAS -> "No tienes actividades próximas. Revisa «Pasadas» o busca algo en «Para ti»."
                    PestanaAgenda.PASADAS -> "Todavía no tienes actividades pasadas."
                    PestanaAgenda.TODAS -> "Cuando te inscribas en una actividad, aparecerá aquí."
                }
            )

            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                if (avisos.isNotEmpty() || errorCruces != null) item(key = "avisos-cruces") {
                    AvisoCrucesPanel(avisos, errorCruces)
                }
                grupos.forEach { grupo ->
                    item(key = "dia-${grupo.fecha}") {
                        EncabezadoDia(tituloDia(grupo.fecha, hoy), cantidad(grupo.items.size, "actividad", "actividades"))
                    }
                    itemsIndexed(grupo.items, key = { _, it -> it.id.ifBlank { it.nombre + it.fecha + it.inicio } }) { i, actividad ->
                        TarjetaAgenda(actividad, primera = i == 0, ultima = i == grupo.items.lastIndex, pasada = actividad.fecha < hoy)
                    }
                }
            }
        }
    }
}

/** Acceso compacto a una herramienta de la agenda: ícono tonal, nombre y una línea. */
@Composable
private fun HerramientaAgenda(titulo: String, detalle: String, icono: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Row(
        modifier.clip(forma).background(VynkSurface).border(1.dp, VynkLine, forma).presionable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(tonoSuave(color)), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge, color = VynkNavy, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detalle, style = MaterialTheme.typography.labelSmall, color = VynkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Una inscripción en forma de línea de tiempo: hora a la izquierda, un punto del color de la categoría sobre una
 * línea vertical que une las actividades del día, y la tarjeta con nombre, lugar y estado.
 */
@Composable
private fun TarjetaAgenda(a: ActividadAgenda, primera: Boolean = true, ultima: Boolean = true, pasada: Boolean = false) {
    val cancelada = a.estado == "cancelada"
    // Nunca se muestra un código interno («vynk120-cat-1»): sin nombre queda «Actividad».
    val categoria = estiloCategoria(nombre = a.categoria.takeUnless { esCodigoInterno(it) })
    val ubicacion = a.ubicacion.takeIf { it.isNotBlank() && it != "null" && it != "Por confirmar" } ?: "Ubicación por confirmar"
    val linea = VynkLine

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).alpha(if (cancelada) 0.6f else if (pasada) 0.72f else 1f)) {
        // Hora
        Column(Modifier.width(54.dp).padding(top = 14.dp), horizontalAlignment = Alignment.End) {
            Text(a.inicio.take(5).ifBlank { "--:--" }, style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold, color = ColorMarino)
            if (a.fin.isNotBlank()) Text(a.fin.take(5), style = MaterialTheme.typography.labelSmall, color = ColorGris)
        }
        // Línea de tiempo
        Box(Modifier.width(28.dp).fillMaxHeight().drawBehind {
            val x = size.width / 2
            val yPunto = 22.dp.toPx()
            if (!primera) drawLine(linea, Offset(x, 0f), Offset(x, yPunto), 2.dp.toPx())
            if (!ultima) drawLine(linea, Offset(x, yPunto), Offset(x, size.height), 2.dp.toPx())
        }) {
            Box(Modifier.align(Alignment.TopCenter).padding(top = 16.dp).size(12.dp).clip(RoundedCornerShape(50))
                .background(VynkSurface).border(3.dp, if (cancelada) VynkSubtle else colorCategoria(categoria), RoundedCornerShape(50)))
        }
        // Tarjeta
        Column(
            Modifier.weight(1f).padding(bottom = 10.dp).clip(RoundedCornerShape(16.dp)).background(VynkSurface)
                .border(1.dp, VynkLine, RoundedCornerShape(16.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { EtiquetaCategoria(categoria) }
                Text(
                    if (cancelada) "Cancelada" else if (pasada) "Finalizada" else "Inscrito",
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(if (cancelada || pasada) VynkSurface2 else VynkOkSoft)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (cancelada || pasada) VynkMuted else VynkOk
                )
            }
            Text(
                a.nombre,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = ColorMarino,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
                textDecoration = if (cancelada) TextDecoration.LineThrough else TextDecoration.None
            )
            DatoConIcono(Icons.Filled.Place, ubicacion)
        }
    }
}
