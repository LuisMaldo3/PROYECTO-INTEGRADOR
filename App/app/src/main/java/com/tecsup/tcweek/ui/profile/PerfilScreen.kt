package com.tecsup.tcweek.ui.profile

import com.tecsup.tcweek.ui.theme.TemaApp
import com.tecsup.tcweek.ui.theme.VynkSobreTinta

import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.offset
import com.tecsup.tcweek.recordatorios.RecordatoriosLocales
import android.content.Context
import com.tecsup.tcweek.ui.navigation.ROL_USUARIO
import com.tecsup.tcweek.ui.navigation.etiquetaRol
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import com.tecsup.tcweek.ui.components.Pildora
import com.tecsup.tcweek.ui.components.Tarjeta
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkLineStrong
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSky
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.Icon
import com.tecsup.tcweek.ui.components.CabeceraSeccion
import com.tecsup.tcweek.ui.components.DegradadoVynk
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.tecsup.tcweek.data.repository.AuthRepository
import com.tecsup.tcweek.data.repository.DatosDeEntrada
import com.tecsup.tcweek.recordatorios.RegistroDispositivo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkSobreMarca
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkAzulMarca
import com.tecsup.tcweek.ui.theme.VynkCelesteMarca
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkSubtle

private val TextoOscuro get() = VynkNavy
private val GrisTexto get() = VynkMuted

/** Perfil: datos de la persona y, abajo, la opción «Cerrar sesión». */
@Composable
fun PerfilScreen(user: DatosDeEntrada, rol: String, onLogout: () -> Unit, onIntereses: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }

    val iniciales = user.nombre.ifBlank { user.correo }.trim().split(" ").filter { it.isNotBlank() }
        .take(2).joinToString("") { it.first().uppercase() }

    Column(Modifier.fillMaxSize().background(VynkBackground).verticalScroll(rememberScrollState())) {
        // Identidad en una tarjeta sobria (igual que en la web): iniciales, nombre, correo y, solo si importa, el rol.
        val forma = RoundedCornerShape(18.dp)
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)
                .clip(forma).background(VynkSurface).border(1.dp, VynkLine, forma).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(Modifier.size(56.dp).clip(CircleShape).background(if (TemaApp.oscuro) VynkBlue else VynkBrand), contentAlignment = Alignment.Center) {
                Text(iniciales, color = if (TemaApp.oscuro) VynkSobreTinta else Color.White, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(user.nombre.ifBlank { "Mi cuenta" }, style = MaterialTheme.typography.titleMedium, color = VynkNavy,
                    fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(user.correo, style = MaterialTheme.typography.bodySmall, color = VynkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Cuenta institucional de Tecsup", style = MaterialTheme.typography.labelSmall, color = VynkSubtle)
                // Solo se destacan los roles con permisos especiales (organizador, administrador); un estudiante no lleva etiqueta.
                if (rol != ROL_USUARIO) Pildora(etiquetaRol(rol), VynkBlueSoft, VynkBlue, Modifier.padding(top = 4.dp))
            }
        }

        Column(Modifier.fillMaxWidth().padding(16.dp).padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            SeccionPerfil("Mis intereses", Icons.Filled.Favorite) { ResumenIntereses(onElegir = onIntereses) }
            SeccionPerfil("Notificaciones", Icons.Filled.Notifications) { NotificacionesRecomendaciones(token = user.llave) }
            SeccionPerfil("Recordatorios en este teléfono", Icons.Filled.Alarm) { RecordatoriosPerfil() }
            SeccionPerfil("Apariencia", Icons.Filled.Palette) { com.tecsup.tcweek.ui.navigation.SelectorApariencia(conNota = true) }

            OutlinedButton(
                enabled = !closing,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, VynkLine),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VynkError, containerColor = VynkSurface),
                onClick = {
                    closing = true
                    scope.launch {
                        cerrarSesionCompleta(context)
                        onLogout()
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (closing) "Cerrando…" else "Cerrar sesión", style = MaterialTheme.typography.labelLarge)
            }
            Text("VYNK · TC Week Tecsup", style = MaterialTheme.typography.labelSmall, color = VynkSubtle,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
        }
    }
}

/** Grupo de ajustes con un título corto en mayúsculas (estilo de ajustes de Android). */
@Composable
private fun SeccionPerfil(titulo: String, icono: ImageVector? = null, contenido: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 4.dp)
        ) {
            if (icono != null) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = VynkBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                titulo.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = VynkSubtle,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }
        contenido()
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = GrisTexto
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoOscuro,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
        )
    }
}

/**
 * Cierra la sesión en este celular: deja de recibir recordatorios de la cuenta, borra la sesión guardada y olvida la
 * cuenta de Google elegida. Lo usan el Perfil y el menú lateral.
 */
suspend fun cerrarSesionCompleta(context: Context) {
    // 0) Dejar de recibir recordatorios de esta cuenta en este celular. Necesita la llave de la sesión, por eso va
    //    antes de borrarla; si falla no impide cerrar la sesión.
    AuthRepository(context).currentSession()?.let { RegistroDispositivo(context).olvidar(it.llave) }

    // 1) Borrar los datos de la sesión del celular: siempre, pase lo que pase después.
    //    También los recordatorios locales de esta cuenta.
    RecordatoriosLocales.cancelarTodo(context)
    AuthRepository(context).logout()

    // 2) Olvidar la cuenta de Google elegida. Si esto falla, la sesión de VYNK ya quedó cerrada.
    try {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("PerfilScreen", "No se pudo limpiar la cuenta de Google", e)
    }
}
