package com.tecsup.tcweek.ui.agenda

import com.tecsup.tcweek.data.remote.mensajeAmigable

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Schedule
import com.tecsup.tcweek.ui.components.presionable
import com.tecsup.tcweek.ui.components.CabeceraColor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.data.remote.BloqueHorario
import com.tecsup.tcweek.data.remote.DisponibilidadApi
import com.tecsup.tcweek.data.repository.SesionGuardada
import com.tecsup.tcweek.data.remote.SugerenciasLibres
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.VynkSobreMarca
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.theme.VynkLineStrong
import com.tecsup.tcweek.ui.theme.VynkOkSoft
import com.tecsup.tcweek.ui.theme.VynkSubtle

private val azulHueco get() = VynkBlue
private val marinoHueco get() = VynkNavy
private val diasHueco = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

@Composable
fun HorarioLibreScreen(onVolver: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val token = remember { SesionGuardada(context).leer()?.llave.orEmpty() }
    var bloques by remember { mutableStateOf<List<BloqueHorario>>(emptyList()) }
    var confirmado by remember { mutableStateOf(false) }
    var pendiente by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(true) }
    var operando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var avisos by remember { mutableStateOf<List<String>>(emptyList()) }
    var resultado by remember { mutableStateOf<SugerenciasLibres?>(null) }
    var recarga by remember { mutableIntStateOf(0) }

    LaunchedEffect(token) {
        try {
            if (token.isBlank()) throw IllegalStateException("Inicia sesión para usar tu horario.")
            val r = DisponibilidadApi.obtener(token)
            bloques = r.bloques
            confirmado = r.confirmado
        } catch (e: CancellationException) { throw e }
          catch (e: Exception) { error = mensajeAmigable(e) }
        finally { cargando = false }
    }
    LaunchedEffect(token, confirmado, pendiente, recarga) {
        if (confirmado && !pendiente && token.isNotBlank()) {
            try { resultado = DisponibilidadApi.sugerencias(token) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = mensajeAmigable(e) }
        }
    }
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            operando = true; error = ""; avisos = emptyList()
            try {
                val r = DisponibilidadApi.interpretar(context, token, uri)
                bloques = r.bloques; avisos = r.avisos; pendiente = true; resultado = null
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = mensajeAmigable(e) }
            finally { operando = false }
        }
    }
    fun cambiar(index: Int, bloque: BloqueHorario) {
        bloques = bloques.toMutableList().also { it[index] = bloque }
        pendiente = true
    }

    Column(Modifier.fillMaxSize().background(com.tecsup.tcweek.ui.theme.VynkBackground)) {
        CabeceraColor(
            titulo = "Mis horas libres",
            subtitulo = if (confirmado && !pendiente) "Horario confirmado" else "Sube tu horario y confírmalo",
            icono = Icons.Filled.Schedule,
            color = com.tecsup.tcweek.ui.theme.ColorSeccion.AGENDA,
            acciones = {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White) }
            },
            extra = { PasosHorario(paso = when { confirmado && !pendiente -> 3; bloques.isNotEmpty() -> 2; else -> 1 }) }
        )
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            item {
                // Zona para subir la foto: grande y clara, con lo que acepta debajo.
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VynkSurface)
                        .border(1.5.dp, VynkLineStrong, RoundedCornerShape(20.dp))
                        .presionable(enabled = !operando && !cargando) { selector.launch("image/*") }
                        .padding(vertical = 22.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(VynkBlueSoft), contentAlignment = Alignment.Center) {
                        if (operando) CircularProgressIndicator(Modifier.size(24.dp), color = azulHueco, strokeWidth = 2.dp)
                        else Icon(Icons.Filled.CloudUpload, null, tint = azulHueco, modifier = Modifier.size(28.dp))
                    }
                    Text(if (operando) "Leyendo tu horario…" else "Subir foto del horario", color = marinoHueco,
                        fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("JPG, PNG o WEBP · Máximo 5 MB · La foto no se guarda", color = VynkSubtle, style = MaterialTheme.typography.bodySmall)
                }
                if (cargando) CircularProgressIndicator(color = azulHueco)
                if (error.isNotBlank()) Text(error, color = VynkError)
                avisos.forEach {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = VynkWarn, modifier = Modifier.size(16.dp))
                        Text(it, color = VynkWarn)
                    }
                }
            }
            item {
                Text("Horario detectado", color = marinoHueco, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                Text(if (pendiente) "Corrige los bloques y confirma los cambios." else if (confirmado) "Horario confirmado" else "Todavía no has confirmado tu horario.", color = VynkMuted)
            }
            items(bloques.size) { i ->
                val b = bloques[i]
                Card(colors = CardDefaults.cardColors(containerColor = VynkSurface), border = BorderStroke(1.dp, VynkLine),
                    shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        var expanded by remember { mutableStateOf(false) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f)) {
                                OutlinedButton(onClick = { expanded = true }) { Text(diasHueco.getOrElse(b.dia - 1) { "Día" }) }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    diasHueco.forEachIndexed { idx, day -> DropdownMenuItem(text = { Text(day) }, onClick = {
                                        cambiar(i, b.copy(dia = idx + 1)); expanded = false
                                    }) }
                                }
                            }
                            OutlinedButton(onClick = { bloques = bloques.filterIndexed { index, _ -> index != i }; pendiente = true }) { Text("Eliminar") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(b.inicio, { cambiar(i, b.copy(inicio = it)) }, label = { Text("Inicio HH:mm") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(b.fin, { cambiar(i, b.copy(fin = it)) }, label = { Text("Fin HH:mm") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(b.nombre, { cambiar(i, b.copy(nombre = it.take(80))) }, label = { Text("Curso / ocupación") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                }
            }
            item {
                OutlinedButton(onClick = { bloques = bloques + BloqueHorario(1, "08:00", "09:00", "Clase"); pendiente = true }, modifier = Modifier.fillMaxWidth()) { Text("+ Añadir bloque que falta") }
                Button(onClick = {
                    scope.launch {
                        operando = true; error = ""
                        try {
                            val guardado = DisponibilidadApi.guardar(token, bloques)
                            bloques = guardado.bloques; confirmado = guardado.confirmado; pendiente = false; recarga++
                        } catch (e: CancellationException) { throw e }
                          catch (e: Exception) { error = mensajeAmigable(e) }
                        finally { operando = false }
                    }
                }, enabled = !operando && !cargando, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = azulHueco, contentColor = VynkSobreTinta)) { Text("Confirmar y guardar horario") }
                Text("Verifica los días y las horas. La IA puede interpretar mal la foto.", color = VynkMuted, style = MaterialTheme.typography.bodySmall)
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = azulHueco, modifier = Modifier.size(22.dp))
                    Text("Sugerencias en tus huecos", color = marinoHueco, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                }
                if (!confirmado || pendiente) Text("Confirma tu horario para recibir recomendaciones.")
                else {
                    OutlinedButton(onClick = { recarga++ }) { Text("Actualizar recomendaciones") }
                    Text(resultado?.aviso ?: "Buscando actividades compatibles…", color = VynkMuted)
                    Text(if (resultado?.origen == "ia") "Priorizadas con Gemini" else "Sugerencias por reglas, sin IA", color = azulHueco)
                }
            }
            if (confirmado && !pendiente && resultado != null) {
                if (resultado!!.actividades.isEmpty()) item { Text("Por ahora no hay actividades compatibles con tus huecos.") }
                items(resultado!!.actividades, key = { it.id }) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = VynkSurface), border = BorderStroke(1.dp, VynkLine),
                        shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                com.tecsup.tcweek.ui.components.Pildora("${item.fecha} · ${item.inicio} – ${item.fin}", VynkBlueSoft, azulHueco)
                                com.tecsup.tcweek.ui.components.Pildora("Libre ${item.huecoInicio}–${item.huecoFin}", VynkOkSoft, VynkOk)
                            }
                            Text(item.nombre, fontWeight = FontWeight.ExtraBold, color = marinoHueco, style = MaterialTheme.typography.titleSmall)
                            if (item.motivo.isNotBlank()) Text(item.motivo, color = VynkMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item { Text("Las sugerencias no realizan inscripciones automáticamente.", style = MaterialTheme.typography.bodySmall, color = VynkSubtle) }
        }
    }
}


/** Los tres pasos de «Mis horas libres» sobre la cabecera: el actual en blanco, los hechos con check. */
@Composable
private fun PasosHorario(paso: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf("Sube", "Revisa", "Descubre").forEachIndexed { i, nombre ->
            val n = i + 1
            val hecho = n < paso
            val actual = n == paso
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(if (actual) Color.White else Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (hecho) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                else Text("$n", color = if (actual) VynkBrand else Color.White, style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold)
                Text(nombre, color = if (actual) VynkBrand else Color.White, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
