package com.tecsup.tcweek.ui.agenda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.data.remote.AvisoAlternativasCruce
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.VynkWarnSoft
import com.tecsup.tcweek.domain.resumenAlternativas

private val marino get() = VynkNavy
private val gris get() = VynkMuted

/** Los conflictos se mantienen visibles. Las alternativas no generan inscripciones. */
@Composable
fun AvisoCrucesPanel(avisos: List<AvisoAlternativasCruce>, error: String? = null) {
    if (avisos.isEmpty() && error == null) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (error != null) {
            Surface(color = VynkWarnSoft, shape = RoundedCornerShape(12.dp)) {
                Text(error, color = VynkWarn, modifier = Modifier.padding(14.dp))
            }
        }
        avisos.forEach { aviso ->
            Card(modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VynkWarnSoft),
                border = BorderStroke(1.dp, VynkWarn.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = VynkWarn)
                        Text("Cruce de horario", fontWeight = FontWeight.ExtraBold, color = VynkWarn)
                    }
                    Text("${aviso.cruce.actividadA} y ${aviso.cruce.actividadB}",
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = marino)
                    Text("${aviso.cruce.fecha} · ${aviso.cruce.desde}–${aviso.cruce.hasta} · ${aviso.cruce.minutos} min de cruce",
                        color = gris, style = MaterialTheme.typography.bodySmall)
                    Surface(color = VynkBlueSoft, shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                Icon(Icons.Filled.EventAvailable, null, tint = VynkBlue)
                                Text(resumenAlternativas(aviso.alternativas.size, aviso.error), color = marino, fontWeight = FontWeight.ExtraBold)
                            }
                            when {
                                aviso.error != null -> Text(aviso.error, color = VynkError, style = MaterialTheme.typography.bodySmall)
                                aviso.alternativas.isEmpty() -> Text("Por ahora no hay opciones compatibles con cupos.", color = gris, style = MaterialTheme.typography.bodySmall)
                                else -> aviso.alternativas.forEach { alternativa ->
                                    Surface(color = VynkSurface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, VynkLine)) {
                                        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(alternativa.nombre, fontWeight = FontWeight.Bold, color = marino)
                                            Text("${alternativa.fecha} · ${alternativa.inicio}–${alternativa.fin}", color = VynkBlue, style = MaterialTheme.typography.bodySmall)
                                            if (alternativa.ubicacion.isNotBlank() && alternativa.ubicacion != "null") {
                                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Filled.Place, null, tint = gris)
                                                    Text(alternativa.ubicacion, color = gris, style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Text("Son sugerencias; inscríbete desde el catálogo si deseas participar.", color = gris, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
