package com.tecsup.tcweek.ui.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tecsup.tcweek.data.remote.EquipoTorneo
import com.tecsup.tcweek.data.remote.PartidoTorneo
import com.tecsup.tcweek.data.remote.Torneo
import com.tecsup.tcweek.ui.catalog.TorneosReglas
import com.tecsup.tcweek.ui.catalog.nombreDia
import com.tecsup.tcweek.ui.components.Tarjeta
import com.tecsup.tcweek.ui.components.TextoSuave
import com.tecsup.tcweek.ui.components.sombraSuave
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkLineStrong
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkSubtle
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.tonoSuave
import java.time.LocalDate
import java.time.ZoneId

/*
 * T&C ARENA en el celular, con estilo de app deportiva: una tarjeta del torneo con su avance, el podio cuando hay
 * campeón y cada enfrentamiento como un marcador (escudo · 58 : 41 · escudo). Las llaves bajan en vertical, ronda por
 * ronda, así nada se corta en una pantalla angosta. Solo lectura: los torneos se administran desde el panel.
 */

private val MODOS = mapOf("sets" to "Por sets", "marcador" to "Por marcador", "ganador" to "Solo ganador")
private val MEDALLAS = listOf("Campeón", "Subcampeón", "Tercer puesto")

/** Cómo se dibuja la cabecera de un marcador. */
private enum class TipoMarcador { NORMAL, FINAL, TERCERO }

/** T&C ARENA (tipo «arena») o Karadúo (tipo «karaduo») para estudiantes. */
@Composable
fun TorneosVista(tipo: String, vm: TorneosViewModel = viewModel()) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val lista = TorneosReglas.deTipo(estado.torneos, tipo)
    val torneo = lista.firstOrNull { it.id == estado.elegidoId } ?: lista.firstOrNull()
    val hoy = remember { LocalDate.now(ZoneId.of("America/Lima")) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            estado.cargando && estado.torneos.isEmpty() -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VynkBlue)
            }
            estado.error != null && estado.torneos.isEmpty() -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(estado.error.orEmpty(), color = VynkError, style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { vm.cargar() }) { Text("Reintentar") }
            }
            torneo == null -> Tarjeta {
                TextoSuave(if (tipo == "karaduo") "Todavía no se publicó el torneo de Karadúo." else "Todavía no hay torneos deportivos publicados.",
                    Modifier.padding(16.dp))
            }
            else -> {
                if (lista.size > 1) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    lista.forEach { t -> ChipDeporte(t.deporte, t.id == torneo.id) { vm.elegir(t.id) } }
                }
                TarjetaTorneo(torneo)
                PodioTorneo(torneo)
                SelectorVista(estado.vistaCalendario, vm::verCalendario)
                if (estado.vistaCalendario) PartidosPorDia(torneo, hoy) else LlavesVerticales(torneo, hoy)
            }
        }
    }
}

@Composable
private fun ChipDeporte(texto: String, elegido: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(50), color = if (elegido) VynkNavy else VynkSurface,
        border = if (elegido) null else BorderStroke(1.dp, VynkLine)) {
        Text(texto, color = if (elegido) VynkSobreTinta else VynkNavy, fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
    }
}

/** Tarjeta del torneo sobre fondo de estadio: deporte, modalidad, avance, «En vivo» y los escudos participantes. */
@Composable
private fun TarjetaTorneo(t: Torneo) {
    val (jugados, total) = TorneosReglas.avance(t)
    val enVivo = t.partidos.any { it.estado == "en_curso" }
    val forma = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().sombraSuave(forma, 8.dp).clip(forma).fondoArena().padding(16.dp)
            .semantics(mergeDescendants = true) { contentDescription = "${t.deporte}: $jugados de $total partidos jugados" },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AntetituloArena(listOfNotNull(t.deporte, MODOS[t.modoResultado]).joinToString(" · "))
        Text(t.deporte, color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp, lineHeight = 26.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("$jugados de $total partidos", color = ArenaTextoClaro, style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.15f))) {
                Box(Modifier.fillMaxWidth(TorneosReglas.porcentaje(t) / 100f).height(5.dp).clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(ArenaCeleste, Color(0xFF5AD1FF)))))
            }
            if (enVivo) PildoraArena("En vivo", vivo = true)
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            t.participantes.forEach { id ->
                Box(Modifier.clip(RoundedCornerShape(9.dp)).background(Color.White.copy(alpha = 0.10f)).padding(3.dp)) {
                    EscudoArena(TorneosReglas.equipo(t, id)?.departamento, 26)
                }
            }
        }
    }
}

/** Podio del torneo: 1.º, 2.º y 3.º con medalla y escudo. No aparece hasta que hay campeón. */
@Composable
private fun PodioTorneo(t: Torneo) {
    val puestos = TorneosReglas.podio(t)
    if (puestos[0] == null) return
    val forma = RoundedCornerShape(18.dp)
    Column(
        Modifier.fillMaxWidth().clip(forma)
            .background(Brush.verticalGradient(listOf(tonoSuave(ArenaOro, 0.14f, 0.20f), VynkSurface)))
            .border(1.5.dp, ArenaOro.copy(alpha = 0.6f), forma).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = ArenaOroTexto, modifier = Modifier.size(18.dp))
            TituloArena("Podio", ArenaOroTexto)
            Spacer(Modifier.weight(1f))
            if (!t.campeonValidado) Text("Final por validar", color = VynkWarn, style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold)
        }
        puestos.forEachIndexed { i, id ->
            val e = TorneosReglas.equipo(t, id) ?: return@forEachIndexed
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "${MEDALLAS[i]}: ${e.nombre}" }) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(listOf(ArenaOro, ArenaPlata, ArenaBronce)[i]),
                    contentAlignment = Alignment.Center) {
                    Text("${i + 1}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp,
                        color = if (i == 0) Color(0xFF4A3200) else Color.White)
                }
                EscudoArena(e.departamento, if (i == 0) 34 else 28)
                Column(Modifier.weight(1f)) {
                    Text(e.nombre, color = VynkNavy, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = if (i == 0) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall)
                    Text(MEDALLAS[i], style = MaterialTheme.typography.labelSmall, color = VynkMuted)
                }
            }
        }
    }
}

/** «Llaves» y «Partidos» como control segmentado claro. */
@Composable
private fun SelectorVista(calendario: Boolean, onCambiar: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(VynkSurface2).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        listOf("Llaves", "Partidos").forEachIndexed { i, titulo ->
            val elegido = (i == 1) == calendario
            Surface(onClick = { onCambiar(i == 1) }, shape = RoundedCornerShape(9.dp),
                color = if (elegido) VynkSurface else Color.Transparent,
                shadowElevation = if (elegido) 1.dp else 0.dp, modifier = Modifier.weight(1f)) {
                Text(titulo, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge,
                    color = if (elegido) VynkNavy else VynkMuted, modifier = Modifier.padding(vertical = 9.dp))
            }
        }
    }
}

/** Llaves de arriba hacia abajo: cada ronda con su título y sus marcadores; la final en dorado y luego el 3.er puesto. */
@Composable
private fun LlavesVerticales(t: Torneo, hoy: LocalDate) {
    val rondas = TorneosReglas.agruparRondas(t.partidos.filter { !it.tercerPuesto })
    val tercero = t.partidos.firstOrNull { it.tercerPuesto }
    if (rondas.isEmpty()) {
        Tarjeta { TextoSuave("Las llaves aparecerán cuando la organización arme el torneo.", Modifier.padding(16.dp)) }
        return
    }
    rondas.forEachIndexed { i, ronda ->
        val esFinal = i == rondas.lastIndex && rondas.size > 1
        if (i > 0) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.width(2.dp).height(14.dp).background(VynkLineStrong))
        }
        if (!esFinal) Row(Modifier.fillMaxWidth().padding(start = 2.dp, top = 4.dp), verticalAlignment = Alignment.Bottom) {
            TituloArena(ronda.nombre, VynkNavy, Modifier.weight(1f))
            Text(if (ronda.partidos.size == 1) "1 partido" else "${ronda.partidos.size} partidos",
                color = VynkBlue, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        ronda.partidos.forEach { MarcadorPartido(it, t, hoy, if (esFinal) TipoMarcador.FINAL else TipoMarcador.NORMAL) }
    }
    if (tercero != null) MarcadorPartido(tercero, t, hoy, TipoMarcador.TERCERO)
}

/** «Partidos»: todos los enfrentamientos con horario, agrupados por día, con el mismo marcador. */
@Composable
private fun PartidosPorDia(t: Torneo, hoy: LocalDate) {
    val dias = TorneosReglas.porDia(TorneosReglas.calendario(t))
    if (dias.isEmpty()) {
        Tarjeta { TextoSuave("Todavía no hay horarios publicados. Cuando la organización programe los enfrentamientos, aparecerán aquí.", Modifier.padding(16.dp)) }
        return
    }
    val ultimaRonda = t.partidos.filter { !it.tercerPuesto }.maxOfOrNull { it.ronda }
    dias.forEach { (fecha, partidos) ->
        TituloArena(nombreDia(fecha), VynkNavy, Modifier.padding(start = 2.dp, top = 6.dp))
        partidos.forEach { p ->
            MarcadorPartido(p, t, hoy, when {
                p.tercerPuesto -> TipoMarcador.TERCERO
                p.ronda == ultimaRonda && (ultimaRonda ?: 0) > 1 -> TipoMarcador.FINAL
                else -> TipoMarcador.NORMAL
            })
        }
    }
}

/**
 * Un enfrentamiento como marcador deportivo: arriba la fecha (o «Gran final» / «Tercer puesto») y el estado
 * («Finalizado», «En vivo», «Por validar»…); abajo escudo · marcador · escudo. El que perdió queda atenuado.
 * Sin marcador todavía, al centro va «VS» con cuándo se juega.
 */
@Composable
private fun MarcadorPartido(p: PartidoTorneo, t: Torneo, hoy: LocalDate, tipo: TipoMarcador) {
    val forma = RoundedCornerShape(18.dp)
    val borde = when (tipo) {
        TipoMarcador.FINAL -> BorderStroke(1.5.dp, ArenaOro)
        TipoMarcador.TERCERO -> BorderStroke(1.dp, ArenaBronce.copy(alpha = 0.6f))
        TipoMarcador.NORMAL -> BorderStroke(1.dp, VynkLine)
    }
    val fondo = if (tipo == TipoMarcador.FINAL) Brush.verticalGradient(listOf(tonoSuave(ArenaOro, 0.10f, 0.16f), VynkSurface))
        else Brush.verticalGradient(listOf(VynkSurface, VynkSurface))
    val ea = TorneosReglas.equipo(t, p.a)
    val eb = TorneosReglas.equipo(t, p.b)
    val pa = TorneosReglas.puntajeDeLado(p, 'a')
    val pb = TorneosReglas.puntajeDeLado(p, 'b')
    val ganaA = p.ganador != null && p.ganador == p.a
    val ganaB = p.ganador != null && p.ganador == p.b
    Column(
        Modifier.fillMaxWidth()
            .then(if (tipo == TipoMarcador.FINAL) Modifier.sombraSuave(forma, 8.dp) else Modifier)
            .clip(forma).background(fondo).border(borde, forma).padding(12.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "${ea?.nombre ?: "Por definir"} ${pa ?: ""} contra ${eb?.nombre ?: "Por definir"} ${pb ?: ""}. " +
                    TorneosReglas.estadoCorto(p)
            },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (tipo) {
                TipoMarcador.FINAL -> {
                    Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = ArenaOroTexto, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    EtiquetaMarcador("Gran final", ArenaOroTexto, Modifier.weight(1f))
                }
                TipoMarcador.TERCERO -> EtiquetaMarcador("Tercer puesto", ArenaBronce, Modifier.weight(1f))
                TipoMarcador.NORMAL -> EtiquetaMarcador(lugarYHora(p), VynkSubtle, Modifier.weight(1f))
            }
            EstadoMarcador(p, if (tipo == TipoMarcador.NORMAL) null else lugarYHora(p))
        }
        if (p.descanso) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EscudoArena(TorneosReglas.equipo(t, p.a ?: p.b)?.departamento, 32)
                Column {
                    Text(TorneosReglas.equipo(t, p.a ?: p.b)?.nombre ?: "Por definir", color = VynkNavy, fontWeight = FontWeight.ExtraBold)
                    Text("Pasa directo a la siguiente ronda", color = VynkMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else Row(verticalAlignment = Alignment.CenterVertically) {
            LadoMarcador(ea, pierde = p.ganador != null && !ganaA, gana = ganaA, modifier = Modifier.weight(1f))
            CentroMarcador(p, pa, pb, ganaA, ganaB, hoy)
            LadoMarcador(eb, pierde = p.ganador != null && !ganaB, gana = ganaB, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun EtiquetaMarcador(texto: String, color: Color, modifier: Modifier = Modifier) {
    Text(texto.uppercase(), color = color, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, letterSpacing = 0.6.sp,
        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = modifier)
}

/** «SÁB 28 NOV · 10:00 · CANCHA 1» (lo que haya publicado). */
private fun lugarYHora(p: PartidoTorneo): String =
    listOf(TorneosReglas.fechaCorta(p.fecha), p.hora, p.lugar).filter { it.isNotBlank() }.joinToString(" · ")
        .ifBlank { "Horario por confirmar" }

/** Estado a la derecha de la cabecera; en la final y el 3.er puesto, si aún no se juega, va la fecha. */
@Composable
private fun EstadoMarcador(p: PartidoTorneo, fechaSiPendiente: String?) {
    when {
        p.estado == "en_curso" -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            PuntoVivoArena(); EtiquetaMarcador("En vivo", ArenaVivo)
        }
        p.estado == "finalizado" && p.provisional -> EtiquetaMarcador("Por validar", VynkWarn)
        p.estado == "finalizado" -> EtiquetaMarcador("Finalizado", VynkOk)
        p.estado == "suspendido" -> EtiquetaMarcador("Suspendido", VynkWarn)
        p.estado == "cancelado" -> EtiquetaMarcador("Cancelado", VynkError)
        fechaSiPendiente != null -> EtiquetaMarcador(fechaSiPendiente, VynkSubtle)
        else -> EtiquetaMarcador(if (p.a != null && p.b != null) "Por jugar" else "Esperando rivales", VynkSubtle)
    }
}

/** Un lado del marcador: escudo y nombre centrados; atenuado si perdió, «Por definir» si aún no hay rival. */
@Composable
private fun LadoMarcador(e: EquipoTorneo?, pierde: Boolean, gana: Boolean, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        EscudoArena(e?.departamento, 40, atenuado = pierde)
        Text(e?.nombre ?: "Por definir", textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge, fontStyle = if (e == null) FontStyle.Italic else FontStyle.Normal,
            fontWeight = if (gana) FontWeight.Black else FontWeight.Bold,
            color = if (e == null || pierde) VynkSubtle else VynkNavy)
    }
}

/** Centro del marcador: «58 : 41» con el perdedor en gris; sin puntaje, «VS» y cuándo se juega. */
@Composable
private fun CentroMarcador(p: PartidoTorneo, pa: Int?, pb: Int?, ganaA: Boolean, ganaB: Boolean, hoy: LocalDate) {
    if (pa != null && pb != null) {
        Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("$pa", fontSize = 30.sp, fontWeight = FontWeight.Black, style = CifrasTabulares,
                color = if (ganaB) VynkSubtle.copy(alpha = 0.7f) else VynkNavy)
            Text(" : ", fontSize = 22.sp, fontWeight = FontWeight.Black, color = VynkLineStrong)
            Text("$pb", fontSize = 30.sp, fontWeight = FontWeight.Black, style = CifrasTabulares,
                color = if (ganaA) VynkSubtle.copy(alpha = 0.7f) else VynkNavy)
        }
    } else {
        Column(Modifier.padding(horizontal = 6.dp).clip(RoundedCornerShape(10.dp)).background(VynkSurface2)
            .padding(horizontal = 12.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (p.estado == "finalizado") "FINAL" else "VS", color = VynkMuted, fontWeight = FontWeight.Black, fontSize = 13.sp)
            val cuando = cuandoSeJuega(p.fecha, hoy)
            if (cuando.isNotBlank() && p.estado != "finalizado") Text(cuando, color = VynkBlue, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** «Hoy», «Mañana», «en 3 días» o vacío (fecha pasada, inválida o lejana). Lógica pura para poder probarla. */
fun cuandoSeJuega(fecha: String, hoy: LocalDate): String {
    val dia = runCatching { LocalDate.parse(fecha) }.getOrNull() ?: return ""
    val dias = java.time.temporal.ChronoUnit.DAYS.between(hoy, dia)
    return when {
        dias == 0L -> "Hoy"
        dias == 1L -> "Mañana"
        dias in 2..14 -> "en $dias días"
        else -> ""
    }
}
