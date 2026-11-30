package com.tecsup.tcweek.ui.catalog

import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.tecsup.tcweek.domain.PreferenciaOrdenCatalogo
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

/*
 * Detalle de una actividad a pantalla completa: portada, datos clave, lugar, inscripción y actividades similares.
 * Se abre desde el catálogo, el inicio, la agenda y los avisos.
 */

@Composable
internal fun DialogoActividad(a: ActividadCatalogo, token: String, alCerrar: () -> Unit, onVerActividad: (ActividadCatalogo) -> Unit = {}, nota: String = "",
                               onVerUbicacion: ((ActividadCatalogo) -> Unit)? = null) {
    var consultando by remember(a.id) { mutableStateOf(true) }
    var similares by remember(a.id) { mutableStateOf<List<ActividadCatalogo>>(emptyList()) }
    var similaresError by remember(a.id) { mutableStateOf("") }
    var cargandoSimilares by remember(a.id) { mutableStateOf(true) }
    LaunchedEffect(a.id, token) {
        cargandoSimilares = true
        similaresError = ""
        try { similares = CatalogoApi.similares(token, a.id) }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { similaresError = mensajeAmigable(e, "No se pudieron consultar actividades similares.") }
        finally { cargandoSimilares = false }
    }
    var inscrito by remember(a.id) { mutableStateOf(false) }
    var capitan by remember(a.id) { mutableStateOf(false) }
    var procesando by remember(a.id) { mutableStateOf(false) }
    var error by remember(a.id) { mutableStateOf("") }
    var codigoPrivado by remember(a.id) { mutableStateOf("") }
    // US-79: «No puedo asistir» abre las alternativas; tras cambiarse se muestra el resultado aquí.
    var noPuedo by remember(a.id) { mutableStateOf(false) }
    var resultadoCambio by remember(a.id) { mutableStateOf("") }
    // Competencias por equipos: el equipo es el departamento del estudiante (lo decide su área de Tecsup).
    var departamento by remember(a.id) { mutableStateOf<String?>(null) }
    var departamentoNombre by remember(a.id) { mutableStateOf<String?>(null) }
    var companeros by remember(a.id) { mutableIntStateOf(0) }
    // Sin área registrada: elige uno de los cinco departamentos y entra a ese equipo al inscribirse.
    var eligeDepartamento by remember(a.id) { mutableStateOf(false) }
    var elegido by remember(a.id) { mutableStateOf<String?>(null) }
    var recargaEstado by remember(a.id) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val esEquipos = a.tipoActividad == "competencia" && a.modalidad == "equipos"
    val finalizada = a.estado == "finalizada"
    LaunchedEffect(a.id, token, recargaEstado) {
        consultando = true
        try {
            val datos = InscripcionApi.estado(token, a.id)
            inscrito = datos.optBoolean("inscrito", false)
            capitan = datos.optBoolean("capitan", false)
            // Inscrito: su equipo está en «detalle»; si no, el equipo al que entraría.
            val fuente = if (inscrito) datos.optJSONObject("detalle") else datos
            departamento = textoOpcional(fuente, "departamento")
            departamentoNombre = textoOpcional(fuente, "departamentoNombre")
            companeros = fuente?.optInt("companeros", 0) ?: 0
            eligeDepartamento = !inscrito && datos.optBoolean("eligeDepartamento", false)
        } catch (e: Exception) { error = mensajeAmigable(e) }
        finally { consultando = false }
    }
    val faltaElegir = esEquipos && !inscrito && eligeDepartamento && departamento == null
    val puedeAccionar = !finalizada && !consultando && !procesando && !(faltaElegir && elegido == null)
    fun accionPrincipal() {
        procesando = true; error = ""
        scope.launch {
            try {
                if (inscrito) InscripcionApi.cancelar(token, a.id)
                else InscripcionApi.inscribir(token, a.id, departamento = if (faltaElegir) elegido.orEmpty() else "")
                inscrito = !inscrito
                recargaEstado++ // vuelve a leer su equipo y sus compañeros
                CambiosAgenda.avisar() // la agenda y la programación se actualizan solas
            } catch (e: Exception) { error = mensajeAmigable(e) }
            finally { procesando = false }
        }
    }

    // Detalle a pantalla completa: portada grande, datos clave en fichas y la acción fija abajo.
    Dialog(onDismissRequest = alCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(VynkBackground)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                // Portada
                Box(Modifier.fillMaxWidth().height(260.dp)) {
                    if (a.portadaUrl.isBlank()) Image(painterResource(portadaTematica(a)),
                        contentDescription = "Ilustración de ${a.nombre}", contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize())
                    else ImagenPortadaCatalogo(a.portadaUrl, a.nombre, portadaTematica(a), alto = 260.dp)
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                        0f to Color(0x66071C3F), 0.35f to Color.Transparent, 1f to Color(0xE6071C3F))))
                    IconButton(
                        onClick = alCerrar,
                        modifier = Modifier.statusBarsPadding().padding(8.dp).align(Alignment.TopStart)
                            .clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.30f))
                    ) { Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = Color.White) }
                    Column(Modifier.align(Alignment.BottomStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (a.areaTecsup.isNotBlank()) Pildora(a.areaTecsup, colorArea(a.areaTecsup).fuerte, colorArea(a.areaTecsup).texto)
                            if (a.tipoActividad == "competencia") Pildora("Competencia", Color.White, VynkBrand)
                            if (inscrito) Pildora("Inscrito", VynkOk, Color.White)
                        }
                        Text(a.nombre, color = Color.White, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                }

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    // Abierta desde una alerta de cambio (horario o lugar): el valor anterior y el nuevo, resaltados.
                    if (nota.isNotBlank()) Text(nota, color = VynkNavy, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth().background(VynkWarnSoft, RoundedCornerShape(12.dp)).padding(12.dp))

                    // Datos clave en fichas 2 × 2
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FichaDato(Icons.Filled.CalendarMonth, "Fecha", nombreDia(a.fecha), Modifier.weight(1f))
                        FichaDato(Icons.Filled.Schedule, "Hora", rangoHoras(a.horaInicio, a.horaFin), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FichaDato(Icons.Filled.Groups, "Cupos",
                            a.cupos?.toString() ?: "Por confirmar", Modifier.weight(1f))
                        FichaDato(Icons.Filled.Person, "Encargado", a.organizador.ifBlank { "Tecsup" }, Modifier.weight(1f))
                    }

                    // Lugar
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(VynkSurface)
                            .border(1.dp, VynkLine, RoundedCornerShape(16.dp))
                            .then(if (onVerUbicacion != null) Modifier.presionable { onVerUbicacion(a) } else Modifier)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(VynkBlueSoft), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = VynkBlue)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(a.ubicacion.ifBlank { "Lugar por confirmar" }, color = VynkNavy, fontWeight = FontWeight.Bold)
                            if (a.ubicacionReferencia.isNotBlank()) Text(a.ubicacionReferencia, color = VynkMuted,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        if (onVerUbicacion != null) Text("Ver mapa", color = VynkBlue, style = MaterialTheme.typography.labelLarge)
                    }

                    if (a.descripcion.isNotBlank()) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Acerca de", color = VynkNavy, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(a.descripcion, color = VynkText, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
                    }
                    if (a.reglas.isNotBlank()) Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(VynkSurface2).padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Reglas", color = VynkNavy, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(a.reglas, color = VynkMuted, style = MaterialTheme.typography.bodySmall)
                    }

                    if (finalizada) Text("Esta competencia ya finalizó. No admite inscripciones nuevas.",
                        color = VynkBlue, fontWeight = FontWeight.Bold)
                    if (esEquipos && !finalizada && !consultando && faltaElegir) ElegirDepartamento(
                        elegido = elegido, habilitado = !procesando, onElegir = { elegido = it })
                    else if (esEquipos && !finalizada && !consultando) FichaEquipoDepartamento(
                        departamento, departamentoNombre,
                        when {
                            departamento == null && inscrito -> "Tu inscripción está confirmada; el organizador revisará tu departamento."
                            departamento == null -> "Elige tu departamento al inscribirte."
                            !inscrito -> "No tienes que elegir nada: ya sabemos tu departamento."
                            companeros == 0 -> "Eres el primer inscrito de tu departamento."
                            companeros == 1 -> "1 compañero inscrito en tu equipo."
                            else -> "$companeros compañeros inscritos en tu equipo."
                        }
                    )
                    if (inscrito && !finalizada && !consultando) BotonNoPuedoAsistir(onClick = { noPuedo = true })
                    if (resultadoCambio.isNotBlank()) Text(resultadoCambio, color = VynkOk, fontWeight = FontWeight.SemiBold)
                    if (error.isNotBlank()) Text(error, color = VynkError)

                    // Similares: carrusel compacto
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("También te puede interesar", color = VynkNavy, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold)
                        if (cargandoSimilares) Text("Buscando actividades relacionadas…", color = ColorGris)
                        if (similaresError.isNotBlank()) Text(similaresError, color = ColorGris)
                        if (!cargandoSimilares && similares.isEmpty() && similaresError.isBlank())
                            Text("Por ahora no hay otras actividades similares disponibles.", color = ColorGris)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            similares.forEach { otra -> MiniActividad(otra) { onVerActividad(otra) } }
                        }
                    }
                }
            }

            // Acción fija abajo
            Column(Modifier.fillMaxWidth().background(VynkSurface)) {
                HorizontalDivider(color = VynkLine)
                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(if (inscrito) "Ya estás inscrito" else estadoCupos(a.cupos).texto, color = VynkNavy,
                            fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(rangoHoras(a.horaInicio, a.horaFin), color = VynkMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        enabled = puedeAccionar, onClick = ::accionPrincipal,
                        modifier = Modifier.height(50.dp), shape = RoundedCornerShape(14.dp),
                        colors = if (inscrito) ButtonDefaults.buttonColors(containerColor = VynkErrorSoft, contentColor = VynkError)
                            else ButtonDefaults.buttonColors(containerColor = VynkAzulMarca, contentColor = Color.White)
                    ) {
                        Text(when {
                                procesando -> "Procesando…"
                                inscrito -> "Cancelar inscripción"
                                faltaElegir && elegido == null -> "Elige tu departamento"
                                faltaElegir -> "Unirme a ${com.tecsup.tcweek.ui.theme.Departamentos.porId(elegido)?.nombre ?: "mi equipo"}"
                                else -> com.tecsup.tcweek.ui.theme.Departamentos.porId(departamento)?.takeIf { esEquipos }?.let { "Unirme a ${it.nombre}" } ?: "Inscribirme"
                            },
                            style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
    if (noPuedo) HojaNoPuedoAsistir(a.id, a.nombre, token, onCerrar = { noPuedo = false }, onCambiado = { mensaje ->
        noPuedo = false
        resultadoCambio = mensaje
        // Si la cancelación falló, el estado real se vuelve a consultar al abrir de nuevo el detalle.
        if (mensaje.startsWith("Listo")) inscrito = false
    })
}


/** Texto de un campo JSON o null si falta, es null o está vacío. */
private fun textoOpcional(json: org.json.JSONObject?, campo: String): String? =
    if (json == null || json.isNull(campo)) null else json.optString(campo).ifBlank { null }

/**
 * Equipo del estudiante en una competencia por departamentos: franja con el color y el escudo del departamento,
 * y una línea de ayuda (compañeros inscritos, etc.). Sin departamento, una tarjeta neutra.
 */
@Composable
private fun FichaEquipoDepartamento(departamento: String?, nombre: String?, detalle: String) {
    val dep = com.tecsup.tcweek.ui.theme.Departamentos.porId(departamento)
    val forma = RoundedCornerShape(20.dp)
    Column(Modifier.fillMaxWidth().clip(forma).background(VynkSurface).border(1.dp, VynkLine, forma)) {
        if (dep != null) {
            val fuerte = dep.color.fuerte
            Row(
                Modifier.fillMaxWidth()
                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(
                        androidx.compose.ui.graphics.lerp(fuerte, Color.Black, 0.5f),
                        androidx.compose.ui.graphics.lerp(fuerte, Color.Black, 0.2f))))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(Modifier.size(62.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.95f)),
                    contentAlignment = Alignment.Center) {
                    Image(painterResource(dep.escudo), contentDescription = "Escudo de ${dep.nombre}",
                        contentScale = ContentScale.Fit, modifier = Modifier.size(46.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text("TU EQUIPO", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text(dep.area, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Compites por tu departamento", color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VynkOk, modifier = Modifier.size(17.dp))
                Text(detalle, color = VynkMuted, style = MaterialTheme.typography.bodySmall)
            }
        } else Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(Modifier.height(42.dp).width(36.dp).border(2.dp, VynkLine, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp,
                bottomStart = 18.dp, bottomEnd = 18.dp)), contentAlignment = Alignment.Center) {
                Text("?", color = VynkSubtle, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                Text("EQUIPO POR ASIGNAR", style = MaterialTheme.typography.labelSmall, color = VynkSubtle, fontWeight = FontWeight.Bold)
                Text(nombre ?: "Sin departamento todavía", style = MaterialTheme.typography.titleMedium,
                    color = VynkNavy, fontWeight = FontWeight.ExtraBold)
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = VynkMuted)
            }
        }
    }
}

/**
 * Selector de los cinco departamentos (escudo, nombre y área). Lo ve quien aún no tiene área registrada:
 * toca el suyo y, al inscribirse, entra a ese equipo sin esperar al organizador.
 */
@Composable
private fun ElegirDepartamento(elegido: String?, habilitado: Boolean, onElegir: (String) -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().clip(forma).background(VynkSurface).border(1.dp, VynkLine, forma).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("¿De qué departamento eres?", style = MaterialTheme.typography.titleMedium,
            color = VynkNavy, fontWeight = FontWeight.ExtraBold)
        Text("Te unirás a su equipo al inscribirte. Elige el de tu carrera.",
            style = MaterialTheme.typography.bodySmall, color = VynkMuted)
        com.tecsup.tcweek.ui.theme.Departamentos.todos.forEach { dep ->
            val activo = dep.id == elegido
            val filaForma = RoundedCornerShape(12.dp)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(filaForma)
                    .background(if (activo) VynkBlueSoft else Color.Transparent)
                    .border(if (activo) 2.dp else 1.dp, if (activo) VynkAzulMarca else VynkLine, filaForma)
                    .selectable(selected = activo, enabled = habilitado, role = Role.RadioButton) { onElegir(dep.id) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(painterResource(dep.escudo), contentDescription = null, contentScale = ContentScale.Fit,
                    modifier = Modifier.height(34.dp).width(30.dp))
                Column(Modifier.weight(1f)) {
                    Text(dep.nombre, style = MaterialTheme.typography.labelLarge, color = VynkNavy, fontWeight = FontWeight.Bold)
                    Text(dep.area, style = MaterialTheme.typography.bodySmall, color = VynkMuted,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                RadioButton(selected = activo, onClick = null, enabled = habilitado,
                    colors = RadioButtonDefaults.colors(selectedColor = VynkAzulMarca))
            }
        }
    }
}

/** Ficha de un dato clave del detalle: ícono, etiqueta pequeña y valor. */
@Composable
private fun FichaDato(icono: androidx.compose.ui.graphics.vector.ImageVector, etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(16.dp)).background(VynkSurface).border(1.dp, VynkLine, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icono, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(20.dp))
        Column {
            Text(etiqueta, color = VynkSubtle, style = MaterialTheme.typography.labelSmall)
            Text(valor, color = VynkNavy, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Actividad similar en miniatura (carrusel del detalle). */
@Composable
private fun MiniActividad(a: ActividadCatalogo, onClick: () -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Column(Modifier.width(170.dp).clip(forma).background(VynkSurface).border(1.dp, VynkLine, forma).presionable(onClick = onClick)) {
        if (a.portadaUrl.isNotBlank()) ImagenPortadaCatalogo(a.portadaUrl, a.nombre, portadaTematica(a), alto = 90.dp)
        else Image(painterResource(portadaTematica(a)), contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(90.dp))
        Column(Modifier.padding(10.dp)) {
            Text(a.nombre, color = VynkNavy, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
            Text(rangoHoras(a.horaInicio, a.horaFin), color = VynkMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}
