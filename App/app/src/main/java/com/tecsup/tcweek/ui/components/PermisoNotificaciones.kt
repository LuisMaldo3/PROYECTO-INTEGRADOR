package com.tecsup.tcweek.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.tecsup.tcweek.recordatorios.NotificadorAvisos
import com.tecsup.tcweek.ui.theme.TemaApp
import com.tecsup.tcweek.ui.theme.VynkAzulMarca
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkOkSoft
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkText

/** Si el estudiante elige «Ahora no», se vuelve a ofrecer recién después de estos días. */
private const val DIAS_ENTRE_RECORDATORIOS = 3L
private const val PREFS = "permiso_notificaciones"
private const val CLAVE_OMITIDO = "omitido_en"
private const val CLAVE_PEDIDO = "pedido"

/**
 * Hoja que explica para qué sirven las notificaciones antes de pedir el permiso de Android (en lugar de pedirlo de
 * golpe al abrir la app). Si el estudiante ya lo negó dos veces, Android no deja volver a preguntar: entonces el
 * botón abre los ajustes de notificaciones de la app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermisoNotificaciones(habilitado: Boolean) {
    val contexto = LocalContext.current
    val prefs = remember { contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var permitido by remember { mutableStateOf(NotificadorAvisos.puedeNotificar(contexto)) }
    var visible by remember { mutableStateOf(false) }

    // Al volver de los ajustes del teléfono se revisa otra vez.
    val ciclo = LocalLifecycleOwner.current
    LaunchedEffect(ciclo) {
        ciclo.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            permitido = NotificadorAvisos.puedeNotificar(contexto)
            if (permitido) visible = false
        }
    }
    LaunchedEffect(habilitado, permitido) {
        val omitido = prefs.getLong(CLAVE_OMITIDO, 0L)
        val espera = DIAS_ENTRE_RECORDATORIOS * 24 * 60 * 60 * 1000
        visible = habilitado && !permitido && System.currentTimeMillis() - omitido > espera
    }

    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        permitido = concedido && NotificadorAvisos.puedeNotificar(contexto)
        if (concedido) NotificadorAvisos.crearCanal(contexto)
        visible = false
    }
    val yaPedido = prefs.getBoolean(CLAVE_PEDIDO, false)

    if (!visible) return
    val hoja = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cerrarPorAhora = {
        prefs.edit().putLong(CLAVE_OMITIDO, System.currentTimeMillis()).apply()
        visible = false
    }
    ModalBottomSheet(
        onDismissRequest = cerrarPorAhora,
        sheetState = hoja,
        containerColor = VynkSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(VynkBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(30.dp))
            }
            Text("Activa las notificaciones", color = VynkNavy, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
            Text(
                "Así no te pierdes nada del T&C Week, aunque tengas la app cerrada.",
                color = VynkMuted, style = MaterialTheme.typography.bodyMedium
            )
            Column(Modifier.padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Beneficio("Avisos de Tecsup al instante")
                Beneficio("Recordatorio 30 minutos antes de tus actividades")
                Beneficio("Cambios de horario, de lugar o cancelaciones")
            }
            Button(
                onClick = {
                    val puedePreguntar = Build.VERSION.SDK_INT >= 33 &&
                        (!yaPedido || (contexto as? android.app.Activity)
                            ?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true)
                    if (puedePreguntar) {
                        prefs.edit().putBoolean(CLAVE_PEDIDO, true).apply()
                        pedir.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        // Ya lo negó (o es Android 12 o anterior con las notificaciones apagadas): se abren los ajustes.
                        val ajustes = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        runCatching { contexto.startActivity(ajustes) }
                        visible = false
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (TemaApp.oscuro) Color(0xFF3B82F6) else VynkAzulMarca, contentColor = Color.White
                )
            ) {
                Text(
                    if (yaPedido && Build.VERSION.SDK_INT >= 33) "Abrir ajustes de notificaciones" else "Activar notificaciones",
                    fontWeight = FontWeight.Bold, fontSize = 15.sp
                )
            }
            TextButton(onClick = cerrarPorAhora, modifier = Modifier.fillMaxWidth()) {
                Text("Ahora no", color = VynkMuted, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun Beneficio(texto: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(VynkOkSoft), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = VynkOk, modifier = Modifier.size(14.dp))
        }
        Text(texto, color = VynkText, style = MaterialTheme.typography.bodyMedium)
    }
}
