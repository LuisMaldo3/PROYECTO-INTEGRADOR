package com.tecsup.tcweek.ui.assistant

import com.tecsup.tcweek.data.remote.mensajeAmigable

import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.components.oscurecer
import com.tecsup.tcweek.ui.home.ActividadDeAviso
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.domain.ActividadMomentoAsistente
import com.tecsup.tcweek.data.remote.AsistenteApi
import com.tecsup.tcweek.domain.ConversacionChat
import com.tecsup.tcweek.domain.EjemplosConsultasNaturales
import com.tecsup.tcweek.data.repository.HistorialAsistente
import com.tecsup.tcweek.domain.LARGO_MAXIMO_PREGUNTA
import com.tecsup.tcweek.data.remote.MensajeAsistente
import com.tecsup.tcweek.domain.RequisitosAsistente
import com.tecsup.tcweek.domain.ResultadoEnvio
import com.tecsup.tcweek.data.repository.SesionGuardada
import com.tecsup.tcweek.domain.UbicacionAsistente
import com.tecsup.tcweek.domain.esConsultaDeActividades
import com.tecsup.tcweek.domain.mensajesTrasRespuesta
import com.tecsup.tcweek.domain.puedeIniciarNuevaConversacion
import com.tecsup.tcweek.domain.validarPregunta
import com.tecsup.tcweek.domain.textoVisible
import com.tecsup.tcweek.ui.components.DegradadoVynk
import com.tecsup.tcweek.ui.components.Esqueleto
import com.tecsup.tcweek.ui.components.FondoVivo
import com.tecsup.tcweek.ui.components.PuntoVivo
import com.tecsup.tcweek.ui.components.PuntosEscribiendo
import com.tecsup.tcweek.ui.components.aparecer
import com.tecsup.tcweek.ui.components.presionable
import com.tecsup.tcweek.ui.components.sombraSuave
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkErrorSoft
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkLineStrong
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkSky
import com.tecsup.tcweek.ui.theme.VynkSubtle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.tecsup.tcweek.domain.PREGUNTA_AHORA
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.VynkWarnSoft
import com.tecsup.tcweek.ui.theme.VynkOkSoft
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkSobreMarca
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkAzulMarca
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkCelesteMarca
import com.tecsup.tcweek.ui.theme.VynkSurface2

private val AzulChat get() = VynkBlue
private val MarinoChat get() = VynkNavy

/**
 * US-75: el asistente virtual en el celular. Historial sincronizado con la web, preguntas sugeridas según el
 * estudiante, indicador de «escribiendo», reintento de un mensaje que no salió y burbujas que entran con movimiento.
 */
@Composable
fun AsistenteScreen() {
    val context = LocalContext.current
    val sesion = remember { SesionGuardada(context).leer() }
    val correo = sesion?.correo.orEmpty()
    val token = sesion?.llave.orEmpty()
    val historial = remember(correo) { HistorialAsistente(context, correo) }
    val conversacion = remember { ConversacionChat() }
    val mensajes = remember(correo) { mutableStateListOf<MensajeAsistente>().apply { addAll(historial.cargar()) } }
    var sugerencias by remember { mutableStateOf(EjemplosConsultasNaturales.preguntas) }
    var borrador by rememberSaveable { mutableStateOf("") }
    var escribiendo by remember { mutableStateOf(false) }
    var sincronizando by remember { mutableStateOf(true) }
    var reiniciando by remember { mutableStateOf(false) }
    var enLinea by remember { mutableStateOf<Boolean?>(null) }
    // Pregunta que no se pudo enviar: se muestra con «Reintentar».
    var fallida by remember { mutableStateOf<Pair<String, String>?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var detalleId by remember { mutableStateOf<String?>(null) }
    val lista = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val ocupado = escribiendo || sincronizando || reiniciando

    fun enviar(texto: String) {
        if (ocupado) return
        validarPregunta(texto)?.let { aviso = it; return }
        if (token.isBlank()) { aviso = "Inicia sesión para consultar el asistente."; return }
        val pregunta = texto.trim()
        fallida = null
        aviso = null
        borrador = ""
        mensajes.add(MensajeAsistente("usuario", pregunta))
        escribiendo = true
        scope.launch {
            when (val r = conversacion.enviar(token, pregunta)) {
                is ResultadoEnvio.Respondida -> {
                    val sinPregunta = mensajes.dropLast(1)
                    val nuevos = mensajesTrasRespuesta(sinPregunta, pregunta, r)
                    mensajes.clear(); mensajes.addAll(nuevos)
                    historial.guardar(mensajes)
                    enLinea = true
                }
                is ResultadoEnvio.Fallida -> {
                    mensajes.removeAt(mensajes.lastIndex) // la pregunta vuelve como «no enviada»
                    if (r.reintentable) fallida = pregunta to r.mensaje else { aviso = r.mensaje; borrador = pregunta }
                }
            }
            escribiendo = false
        }
    }

    LaunchedEffect(correo) {
        sincronizando = true
        if (token.isNotBlank()) {
            try {
                val remotos = AsistenteApi.consultarConversacion(token)
                mensajes.clear(); mensajes.addAll(remotos)
                historial.guardar(remotos)
                enLinea = true
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { enLinea = false }
            sugerencias = AsistenteApi.sugerencias(token)
        } else enLinea = false
        sincronizando = false
    }

    fun nuevaConversacion() {
        if (token.isBlank() || ocupado) return
        reiniciando = true
        scope.launch {
            try {
                AsistenteApi.nuevaConversacion(token)
                mensajes.clear(); historial.borrar()
                borrador = ""; fallida = null; aviso = null
                sugerencias = AsistenteApi.sugerencias(token)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { aviso = mensajeAmigable(e, "No fue posible iniciar una nueva conversación.") }
            finally { reiniciando = false }
        }
    }

    // Al llegar una respuesta se ve la pregunta arriba y el comienzo de la respuesta debajo (se lee desde el
    // principio); mientras escribe o si un mensaje falló, se baja hasta el final.
    LaunchedEffect(mensajes.size, escribiendo, fallida) {
        withFrameNanos { } // esperar a que la lista tenga los elementos nuevos
        val total = lista.layoutInfo.totalItemsCount
        if (total == 0) return@LaunchedEffect
        val ultimaPregunta = mensajes.indexOfLast { it.rol == "usuario" }
        if (!escribiendo && fallida == null && ultimaPregunta >= 0 && mensajes.last().rol == "asistente")
            lista.animateScrollToItem(ultimaPregunta)
        else lista.animateScrollToItem(total - 1, scrollOffset = 100_000)
    }

    Column(Modifier.fillMaxSize().background(VynkBackground).imePadding()) {
        CabeceraChat(
            estado = when {
                sincronizando -> "Sincronizando…"
                reiniciando -> "Nueva conversación…"
                escribiendo -> "Escribiendo…"
                enLinea == false -> "Sin conexión con el servidor"
                else -> "En línea"
            },
            enLinea = enLinea != false,
            puedeReiniciar = puedeIniciarNuevaConversacion(mensajes.size, escribiendo, sincronizando, reiniciando),
            onNueva = { nuevaConversacion() }
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = lista,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (mensajes.isEmpty() && !sincronizando) item(key = "bienvenida") { Bienvenida(sugerencias, !ocupado) { enviar(it) } }
            if (mensajes.isEmpty() && sincronizando) item(key = "cargando") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Esqueleto(Modifier.fillMaxWidth(0.7f).height(56.dp), RoundedCornerShape(18.dp))
                    Esqueleto(Modifier.fillMaxWidth(0.5f).height(40.dp).align(Alignment.End), RoundedCornerShape(18.dp))
                }
            }
            itemsIndexed(mensajes, key = { i, m -> "$i-${m.rol}-${m.contenido.hashCode()}" }) { _, mensaje ->
                Box(Modifier.aparecer(desplazamiento = 14.dp)) { BurbujaAsistente(mensaje, onAbrir = { detalleId = it }) }
            }
            if (escribiendo) item(key = "escribiendo") { Box(Modifier.aparecer()) { BurbujaEscribiendo() } }
            fallida?.let { (pregunta, motivo) ->
                item(key = "fallida") {
                    Box(Modifier.aparecer()) {
                        BurbujaFallida(pregunta, motivo, onReintentar = { fallida = null; enviar(pregunta) },
                            onDescartar = { fallida = null; borrador = pregunta })
                    }
                }
            }
            if (mensajes.isNotEmpty() && !ocupado && fallida == null) item(key = "sugerencias") {
                // No se vuelve a sugerir lo que ya preguntó.
                val hechas = mensajes.filter { it.rol == "usuario" }.map { it.contenido.trim() }.toSet()
                val pendientes = sugerencias.filter { it.trim() !in hechas }.take(2)
                if (pendientes.isNotEmpty()) FilaSugerencias(pendientes) { enviar(it) }
            }
        }
        aviso?.let {
            Text(it, color = VynkError, style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().background(VynkErrorSoft).padding(horizontal = 16.dp, vertical = 8.dp))
        }
        // US-78 T2: siempre a mano, sin escribir nada.
        BotonQueHayAhora(habilitado = !ocupado, onClick = { enviar(PREGUNTA_AHORA) })
        BarraEscribir(
            texto = borrador,
            onCambiar = { if (it.length <= LARGO_MAXIMO_PREGUNTA) { borrador = it; aviso = null } },
            habilitado = !sincronizando && !reiniciando,
            puedeEnviar = !ocupado && borrador.isNotBlank(),
            onEnviar = { enviar(borrador) }
        )
    }
    detalleId?.let { id -> if (token.isNotBlank()) ActividadDeAviso(id, token, alCerrar = { detalleId = null }) }
}

/** US-78 T2: atajo «¿Qué hay ahora?» encima de la barra para escribir: chip discreto, siempre a mano. */
@Composable
private fun BotonQueHayAhora(habilitado: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(VynkBackground).padding(start = 16.dp, end = 16.dp, top = 8.dp)) {
        Row(
            Modifier.clip(RoundedCornerShape(50)).background(VynkSurface)
                .border(1.dp, VynkLine, RoundedCornerShape(50))
                .presionable(enabled = habilitado, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .semantics { contentDescription = "Qué hay ahora: buscar actividades de este momento" },
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (habilitado) PuntoVivo(VynkOk) else Box(Modifier.size(7.dp).background(VynkSubtle, CircleShape))
            Text(PREGUNTA_AHORA, color = if (habilitado) VynkNavy else VynkSubtle, fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun CabeceraChat(estado: String, enLinea: Boolean, puedeReiniciar: Boolean, onNueva: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(VynkSurface)) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Avatar()
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Asistente VYNK", color = VynkNavy, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(if (enLinea) VynkOk else VynkSubtle))
                    AnimatedContent(estado, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "estado") { e ->
                        Text(e, color = VynkMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
            IconButton(onClick = onNueva, enabled = puedeReiniciar) {
                Icon(Icons.Filled.AddComment, contentDescription = "Nueva conversación",
                    tint = if (puedeReiniciar) VynkNavy else VynkSubtle)
            }
        }
        HorizontalDivider(color = VynkLine)
    }
}

/** Primera vez: saludo corto y hasta 4 preguntas sugeridas para empezar sin escribir. */
@Composable
private fun Bienvenida(sugerencias: List<String>, habilitado: Boolean, onElegir: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.aparecer(0).size(56.dp).clip(RoundedCornerShape(18.dp)).background(DegradadoVynk),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = VynkCelesteMarca, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text("¿En qué te ayudo?", color = VynkNavy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.aparecer(0))
        Text("Horarios, lugares, cupos y requisitos de las actividades.", color = VynkMuted,
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.aparecer(1))
        Spacer(Modifier.height(14.dp))
        sugerencias.take(4).forEachIndexed { i, s ->
            Row(
                Modifier.fillMaxWidth().aparecer(i + 2).clip(RoundedCornerShape(14.dp)).background(VynkSurface)
                    .border(1.dp, VynkLine, RoundedCornerShape(14.dp))
                    .presionable(enabled = habilitado) { onElegir(s) }.padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(s, color = MarinoChat, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f),
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = VynkSubtle, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** Después de cada respuesta: sugerencias en chips para seguir la conversación con un toque. */
@Composable
private fun FilaSugerencias(sugerencias: List<String>, onElegir: (String) -> Unit) {
    LazyRow(contentPadding = PaddingValues(start = 38.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(sugerencias) { s ->
            Text(s, color = VynkNavy, style = MaterialTheme.typography.labelMedium, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 240.dp).clip(RoundedCornerShape(50)).background(VynkSurface)
                    .border(1.dp, VynkLine, RoundedCornerShape(50))
                    .presionable { onElegir(s) }.padding(horizontal = 14.dp, vertical = 9.dp))
        }
    }
}

@Composable
private fun Avatar() {
    Box(Modifier.size(28.dp).clip(RoundedCornerShape(9.dp)).background(DegradadoVynk), contentAlignment = Alignment.Center) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = VynkCelesteMarca, modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun BurbujaEscribiendo() {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Avatar()
        Box(Modifier.clip(RoundedCornerShape(50)).background(VynkSurface2).padding(horizontal = 14.dp, vertical = 10.dp)) {
            PuntosEscribiendo()
        }
    }
}

@Composable
private fun BurbujaFallida(pregunta: String, motivo: String, onReintentar: () -> Unit, onDescartar: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(pregunta, color = VynkSobreTinta, style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(0.8f).wrapContentWidth(Alignment.End)
                .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp)).background(VynkNavy.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = VynkError, modifier = Modifier.size(15.dp))
            Text(" No se envió", color = VynkError, style = MaterialTheme.typography.labelMedium)
            TextButton(onClick = onReintentar) { Text("Reintentar") }
            TextButton(onClick = onDescartar) { Text("Editar") }
        }
        Text(motivo, color = VynkMuted, style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.fillMaxWidth(0.8f).wrapContentWidth(Alignment.End))
    }
}

/** Barra para escribir: píldora blanca y botón de enviar que se enciende cuando hay texto. */
@Composable
private fun BarraEscribir(texto: String, onCambiar: (String) -> Unit, habilitado: Boolean, puedeEnviar: Boolean, onEnviar: () -> Unit) {
    val colorBoton by animateColorAsState(if (puedeEnviar) VynkNavy else VynkLine, tween(220), label = "boton")
    val escala by animateFloatAsState(if (puedeEnviar) 1f else 0.9f, spring(Spring.DampingRatioMediumBouncy), label = "escala")
    Row(
        Modifier.fillMaxWidth().background(VynkBackground).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).background(VynkSurface)
                .border(1.dp, VynkLine, RoundedCornerShape(24.dp)).padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            if (texto.isEmpty()) Text("Escribe tu pregunta…", color = VynkSubtle, style = MaterialTheme.typography.bodyMedium)
            BasicTextField(
                value = texto, onValueChange = onCambiar, enabled = habilitado,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MarinoChat), maxLines = 4,
                cursorBrush = SolidColor(AzulChat),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (puedeEnviar) onEnviar() }),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Escribe tu pregunta" }
            )
        }
        Box(
            Modifier.size(50.dp).graphicsLayer { scaleX = escala; scaleY = escala }.clip(CircleShape).background(colorBoton)
                .presionable(enabled = puedeEnviar, onClick = onEnviar),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar pregunta", tint = if (puedeEnviar) VynkSobreTinta else VynkSubtle, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun BurbujaAsistente(mensaje: MensajeAsistente, onAbrir: (String) -> Unit = {}) {
    val esUsuario = mensaje.rol == "usuario"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (esUsuario) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom) {
        if (!esUsuario) { Box(Modifier.align(Alignment.Top)) { Avatar() }; Spacer(Modifier.width(10.dp)) }
        Column(Modifier.fillMaxWidth(if (esUsuario) 0.82f else 1f), horizontalAlignment = if (esUsuario) Alignment.End else Alignment.Start) {
            val forma = if (esUsuario) RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp) else RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)
            if (esUsuario) Box(
                Modifier.clip(forma).background(VynkNavy).padding(horizontal = 16.dp, vertical = 11.dp)
            ) {
                Text(mensaje.contenido, color = VynkSobreTinta, style = MaterialTheme.typography.bodyMedium)
            } else Text(
                textoVisible(mensaje), color = MarinoChat, style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp, modifier = Modifier.padding(top = 4.dp)
            )
            if (!esUsuario && mensaje.ubicaciones.isNotEmpty()) {
                Column(Modifier.fillMaxWidth().padding(top = 9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    mensaje.ubicaciones.take(MAX_TARJETAS).forEach { lugar -> TarjetaUbicacionAsistente(lugar) }
                    MasResultados(mensaje.ubicaciones.size)
                }
            }
            if (!esUsuario && esConsultaDeActividades(mensaje.tipoConsulta) && mensaje.actividades.isNotEmpty()) {
                Column(Modifier.fillMaxWidth().padding(top = 9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    mensaje.actividades.take(MAX_TARJETAS).forEachIndexed { i, actividad ->
                        if (mensaje.tipoConsulta == "ahora") TarjetaAhora(actividad, Modifier.aparecer(i), onAbrir)
                        else TarjetaActividadMomento(actividad)
                    }
                    MasResultados(mensaje.actividades.size)
                }
            }
            if (!esUsuario && mensaje.tipoConsulta == "requisitos" && mensaje.requisitos.isNotEmpty()) {
                Column(Modifier.fillMaxWidth().padding(top = 9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    mensaje.requisitos.take(MAX_TARJETAS).forEach { requisito -> TarjetaRequisitosAsistente(requisito) }
                    MasResultados(mensaje.requisitos.size)
                }
            }
            if (!esUsuario && mensaje.origen.isNotBlank()) {
                Row(Modifier.padding(top = 6.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = VynkOk, modifier = Modifier.size(13.dp))
                    Text(" Según el cronograma oficial", color = VynkMuted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** Cuántas tarjetas se muestran por respuesta: lo justo para no saturar el chat. */
private const val MAX_TARJETAS = 3

@Composable
private fun MasResultados(total: Int) {
    if (total > MAX_TARJETAS) Text("y ${total - MAX_TARJETAS} más — pregunta con más detalle para afinar",
        color = VynkMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 4.dp))
}

/** La tarjeta muestra únicamente datos procedentes de la actividad publicada. */
@Composable
private fun TarjetaUbicacionAsistente(lugar: UbicacionAsistente) {
    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = VynkSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = VynkBlueSoft, shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Filled.Place, contentDescription = null, tint = AzulChat,
                    modifier = Modifier.padding(8.dp).size(21.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(lugar.nombre.ifBlank { "Actividad publicada" }, color = MarinoChat,
                    fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(if (lugar.confirmada) "Ubicación registrada" else "Ubicación por confirmar",
                    color = if (lugar.confirmada) VynkOk else VynkWarn,
                    style = MaterialTheme.typography.labelSmall)
                Text(lugar.lugar, color = AzulChat, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium)
                lugar.detalles().forEach { detalle ->
                    Text(detalle, color = VynkMuted, style = MaterialTheme.typography.bodySmall)
                }
                if (lugar.fecha.isNotBlank()) Text(
                    lugar.fecha + if (lugar.horaInicio.isNotBlank()) " · ${lugar.horaInicio}" else "",
                    color = VynkMuted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}


/** Actividad verificada para el momento consultado; no realiza inscripciones. */
@Composable
private fun TarjetaActividadMomento(actividad: ActividadMomentoAsistente) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = VynkSurface)
    ) {
        Row(Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = VynkBlueSoft, shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = AzulChat,
                    modifier = Modifier.padding(8.dp).size(21.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(actividad.nombre, color = MarinoChat, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium)
                Text(actividad.horario(), color = VynkMuted, style = MaterialTheme.typography.bodySmall)
                if (actividad.organizador.isNotBlank()) Text(
                    "Organiza: ${actividad.organizador}", color = VynkMuted,
                    style = MaterialTheme.typography.bodySmall)
                Text(actividad.etiquetaCupos(), color = VynkOk,
                    fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}


/**
 * US-78 T3: actividad de este momento. Verde si está en curso, azul si empieza pronto; dice si ya estás inscrito o
 * si se cruza con algo tuyo. Al tocarla se abre el detalle (con inscripción).
 */
@Composable
private fun TarjetaAhora(a: ActividadMomentoAsistente, modifier: Modifier = Modifier, onAbrir: (String) -> Unit) {
    val color = if (a.enCurso) VynkOk else AzulChat
    val forma = RoundedCornerShape(18.dp)
    Row(
        modifier.fillMaxWidth().height(IntrinsicSize.Min).sombraSuave(forma, 5.dp).clip(forma).background(VynkSurface)
            .presionable(enabled = a.id.isNotBlank()) { onAbrir(a.id) }
            .semantics { contentDescription = "${a.nombre}. ${a.etiquetaAhora()}" }
    ) {
        Box(Modifier.width(5.dp).fillMaxHeight().background(color))
        Column(Modifier.weight(1f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (a.enCurso) PuntoVivo(VynkOk) else Icon(Icons.Filled.Schedule, null, tint = color, modifier = Modifier.size(14.dp))
                Text(a.etiquetaAhora(), color = color, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
            }
            Text(a.nombre, color = MarinoChat, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Filled.Schedule, null, tint = VynkMuted, modifier = Modifier.size(14.dp))
                Text("${a.horaInicio} – ${a.horaFin}", color = VynkMuted, style = MaterialTheme.typography.bodySmall)
                if (a.ubicacion.isNotBlank()) {
                    Icon(Icons.Filled.Place, null, tint = VynkMuted, modifier = Modifier.size(14.dp).padding(start = 2.dp))
                    Text(a.ubicacion, color = VynkMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                }
            }
            when {
                a.inscrito -> Etiqueta("Ya estás inscrito", VynkOk, VynkOkSoft)
                a.cruzaCon.isNotBlank() -> Etiqueta("Se cruza con «${a.cruzaCon}»", VynkWarn, VynkWarnSoft)
                a.cuposDisponibles != null && a.cuposDisponibles <= 5 -> Etiqueta(
                    if (a.cuposDisponibles == 1) "Queda 1 cupo" else "Quedan ${a.cuposDisponibles} cupos", VynkWarn, VynkWarnSoft)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = VynkLineStrong,
            modifier = Modifier.align(Alignment.CenterVertically).padding(end = 8.dp))
    }
}

@Composable
private fun Etiqueta(texto: String, color: Color, fondo: Color) {
    Text(texto, color = color, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(fondo).padding(horizontal = 10.dp, vertical = 4.dp))
}

/** Tarjeta de requisitos sin suponer condiciones no registradas por administración. */
@Composable
private fun TarjetaRequisitosAsistente(datos: RequisitosAsistente) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = VynkSurface)
    ) {
        Row(Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = VynkBlueSoft, shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AzulChat,
                    modifier = Modifier.padding(8.dp).size(21.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(datos.nombre, color = MarinoChat, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium)
                Text(datos.estado(), color = if (datos.tieneInformacion()) VynkOk else VynkWarn,
                    style = MaterialTheme.typography.labelSmall)
                if (datos.tieneInformacion()) datos.items.take(12).forEach { item ->
                    Text("• $item", color = VynkMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
