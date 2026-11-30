package com.tecsup.tcweek.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.tcweek.R
import com.tecsup.tcweek.data.remote.Departamento
import com.tecsup.tcweek.data.remote.DepartamentoApi
import com.tecsup.tcweek.data.remote.ErrorDepartamento
import com.tecsup.tcweek.data.remote.mensajeAmigable
import com.tecsup.tcweek.ui.theme.Departamentos
import com.tecsup.tcweek.ui.theme.TemaApp
import com.tecsup.tcweek.ui.theme.VynkAzulMarca
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkBrandMid
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSurface
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Escudo de cada departamento (mismos ids que el servidor). */
fun escudoDe(id: String): Int = when (id) {
    "td" -> R.drawable.escudo_td
    "quimica" -> R.drawable.escudo_quimica
    "mecanica" -> R.drawable.escudo_mecanica
    "electricidad" -> R.drawable.escudo_electricidad
    else -> R.drawable.escudo_dpg
}

/** Nombre corto (TD, Química…) y color de identidad del departamento. */
private fun corto(d: Departamento): String = Departamentos.porId(d.id)?.nombre ?: d.nombre
private fun colorDe(id: String) = Departamentos.porId(id)?.color

private val AzulBoton: Color get() = if (TemaApp.oscuro) Color(0xFF3B82F6) else VynkAzulMarca

/**
 * Paso 1 del primer ingreso (obligatorio, antes de los intereses que sí se pueden saltar): el estudiante elige su
 * departamento. Con él se inscribe solo en su equipo en las competencias y suma puntos para él.
 * Se elige una sola vez; para cambiarlo debe pedirlo al administrador.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElegirDepartamentoScreen(token: String, opciones: List<Departamento>, pasos: Int = 2, onListo: () -> Unit) {
    BackHandler(enabled = true) { /* obligatorio: no se puede volver atrás ni saltar */ }
    var elegido by remember { mutableStateOf<Departamento?>(null) }
    var confirmar by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val alcance = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(VynkBackground)) {
        // Encabezado con la marca
        Column(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(VynkBrand, VynkBrandMid, Color(0xFF1557D0))))
                .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (pasos > 1) Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(pasos) { i ->
                    Box(Modifier.weight(1f).height(4.dp).clip(CircleShape)
                        .background(if (i == 0) Color.White else Color.White.copy(alpha = 0.28f)))
                }
            }
            Text(if (pasos > 1) "PASO 1 DE $pasos · OBLIGATORIO" else "PASO OBLIGATORIO", color = Color(0xFF9CC2FF), fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text("¿De qué departamento eres?", color = Color.White, fontSize = 25.sp, lineHeight = 29.sp,
                fontWeight = FontWeight.ExtraBold)
            Text("Te inscribes solo en su equipo y tus puntos suman para él en T&C Arena.",
                color = Color.White.copy(alpha = 0.82f), style = MaterialTheme.typography.bodyMedium)
        }

        // Hoja con las tarjetas (sube sobre el encabezado)
        Column(
            Modifier.weight(1f).fillMaxWidth().offset(y = (-26).dp)
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)).background(VynkBackground)
                .verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            opciones.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    fila.forEach { d ->
                        TarjetaDepartamento(d, elegido?.id == d.id, ancha = fila.size == 1, Modifier.weight(1f)) {
                            elegido = d; error = null
                        }
                    }
                }
            }
            Row(Modifier.padding(top = 4.dp, start = 2.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = VynkMuted, modifier = Modifier.size(16.dp))
                Text("Se elige una sola vez. Solo el administrador lo cambia.", color = VynkMuted,
                    style = MaterialTheme.typography.bodySmall)
            }
            error?.let { Text(it, color = VynkError, style = MaterialTheme.typography.bodySmall) }
        }

        Box(Modifier.fillMaxWidth().background(VynkBackground)
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp)) {
            Button(
                onClick = { confirmar = true },
                enabled = elegido != null && !guardando,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulBoton, contentColor = Color.White)
            ) {
                if (guardando) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                else Text(elegido?.let { "Continuar como ${corto(it)}" } ?: "Elige tu departamento",
                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }

    val d = elegido
    if (confirmar && d != null) {
        val hoja = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = { confirmar = false }, sheetState = hoja, containerColor = VynkSurface) {
            HojaConfirmar(d, onCambiar = { confirmar = false }, onConfirmar = {
                confirmar = false
                guardando = true
                alcance.launch {
                    try {
                        DepartamentoApi.elegir(token, d.id)
                        onListo()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: ErrorDepartamento) {
                        // 409: ya tenía uno registrado (por ejemplo, desde la web): se sigue.
                        if (e.estado == 409) onListo() else error = e.message
                    } catch (e: Exception) {
                        error = mensajeAmigable(e)
                    } finally {
                        guardando = false
                    }
                }
            })
        }
    }
}

@Composable
private fun TarjetaDepartamento(d: Departamento, seleccionado: Boolean, ancha: Boolean, modifier: Modifier, onElegir: () -> Unit) {
    val color = colorDe(d.id)
    val fuerte = color?.fuerte ?: VynkBlue
    val forma = RoundedCornerShape(18.dp)
    val fondo by animateColorAsState(if (seleccionado) (color?.suave ?: VynkBlueSoft) else VynkSurface, label = "fondo")
    Box(
        modifier.clip(forma).background(fondo)
            .border(if (seleccionado) 2.dp else 1.dp, if (seleccionado) fuerte else VynkLine, forma)
            .selectable(selected = seleccionado, onClick = onElegir, role = Role.RadioButton)
    ) {
        if (ancha) Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(painterResource(escudoDe(d.id)), contentDescription = null, modifier = Modifier.size(48.dp))
            Column {
                Text(corto(d), color = VynkNavy, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(d.area, color = VynkMuted, style = MaterialTheme.typography.bodySmall)
            }
        } else Column(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(painterResource(escudoDe(d.id)), contentDescription = null, modifier = Modifier.size(60.dp))
            Spacer(Modifier.height(8.dp))
            Text(corto(d), color = VynkNavy, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            Text(d.area, color = VynkMuted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
                minLines = 2, maxLines = 2)
        }
        if (seleccionado) Box(
            Modifier.align(Alignment.TopEnd).padding(8.dp).size(22.dp).clip(CircleShape).background(fuerte),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Check, contentDescription = "Elegido", tint = Color.White, modifier = Modifier.size(15.dp)) }
    }
}

@Composable
private fun HojaConfirmar(d: Departamento, onCambiar: () -> Unit, onConfirmar: () -> Unit) {
    val color = colorDe(d.id)
    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 22.dp, end = 22.dp, bottom = 18.dp)) {
        Box(
            Modifier.align(Alignment.CenterHorizontally).size(100.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(color?.suave ?: VynkBlueSoft, (color?.suave ?: VynkBlueSoft).copy(alpha = 0f)))),
            contentAlignment = Alignment.Center
        ) { Image(painterResource(escudoDe(d.id)), contentDescription = null, modifier = Modifier.size(68.dp)) }
        Text("Te unes a ${d.area}", color = VynkNavy, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
        Text("Revisa que sea tu departamento.", color = VynkMuted, style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 12.dp))
        PuntoHoja(Icons.Outlined.Groups, "Inscripción automática", "Entras directo al equipo de ${corto(d)} en cada competencia.")
        PuntoHoja(Icons.Outlined.EmojiEvents, "Tus puntos suman para ${corto(d)}", "En la tabla de T&C Arena.")
        PuntoHoja(Icons.Outlined.Lock, "No podrás cambiarlo tú", "Si te equivocas, pídelo al administrador.")
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onCambiar, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                Text("Cambiar", color = VynkNavy, fontWeight = FontWeight.Bold)
            }
            Button(onClick = onConfirmar, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulBoton, contentColor = Color.White)) {
                Text("Confirmar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PuntoHoja(icono: ImageVector, titulo: String, detalle: String) {
    HorizontalDivider(color = VynkLine)
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(VynkBlueSoft), contentAlignment = Alignment.Center) {
            Icon(icono, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(19.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(titulo, color = VynkNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text(detalle, color = VynkMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}
