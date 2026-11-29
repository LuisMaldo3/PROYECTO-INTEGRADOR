package com.tecsup.tcweek.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.recordatorios.RecordatoriosLocales
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.VynkBlue

/**
 * Ajustes de los recordatorios que programa el propio teléfono: encendidos o no, cuánto antes avisar y si avisar
 * también la víspera. Cada cambio reprograma los recordatorios al momento.
 */
@Composable
fun RecordatoriosPerfil() {
    val context = LocalContext.current
    var activos by remember { mutableStateOf(RecordatoriosLocales.activos(context)) }
    var minutos by remember { mutableIntStateOf(RecordatoriosLocales.minutosAntes(context)) }
    var vispera by remember { mutableStateOf(RecordatoriosLocales.conVispera(context)) }

    fun guardar() = RecordatoriosLocales.ajustar(context, activos, minutos, vispera)

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(VynkSurface)
            .border(1.dp, VynkLine, RoundedCornerShape(18.dp)).padding(vertical = 4.dp)
    ) {
        FilaInterruptor("Recordar mis actividades", "Funciona sin internet", activos) { activos = it; guardar() }
        if (activos) {
            HorizontalDivider(color = VynkLine, modifier = Modifier.padding(horizontal = 16.dp))
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Avisarme antes de empezar", style = MaterialTheme.typography.bodyMedium, color = VynkNavy)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(VynkSurface2).padding(4.dp).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RecordatoriosLocales.OPCIONES_MINUTOS.forEach { m ->
                        val elegido = minutos == m
                        Text(
                            if (m == 60) "1 hora" else "$m min",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (elegido) VynkSobreTinta else VynkMuted,
                            fontWeight = if (elegido) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                                .background(if (elegido) VynkNavy else VynkSurface2)
                                .selectable(selected = elegido, role = Role.RadioButton) { minutos = m; guardar() }
                                .padding(vertical = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            HorizontalDivider(color = VynkLine, modifier = Modifier.padding(horizontal = 16.dp))
            FilaInterruptor("Aviso la noche anterior", "A las 19:00, el día antes", vispera) { vispera = it; guardar() }
        }
    }
}

@Composable
private fun FilaInterruptor(titulo: String, detalle: String, valor: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(64.dp).toggleable(value = valor, role = Role.Switch, onValueChange = onCambio)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyMedium, color = VynkNavy, fontWeight = FontWeight.SemiBold)
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = VynkMuted)
        }
        Switch(checked = valor, onCheckedChange = null, colors = SwitchDefaults.colors(checkedTrackColor = com.tecsup.tcweek.ui.theme.VynkBlue))
    }
}
