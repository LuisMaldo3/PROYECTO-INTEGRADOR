package com.tecsup.tcweek.domain

import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Lo mínimo de una actividad inscrita para recordarla (sin depender de la capa de datos). */
data class ActividadParaRecordar(
    val id: String,
    val nombre: String,
    val fecha: String,      // "2026-11-26"
    val inicio: String,     // "15:00" o "15:00:00"
    val ubicacion: String
)

/** Un recordatorio que el teléfono mostrará por su cuenta, sin servidor. */
data class RecordatorioPlaneado(
    val clave: String,
    val actividadId: String,
    val titulo: String,
    val cuerpo: String,
    val disparo: LocalDateTime
)

/** Hora del aviso de la víspera («Mañana tienes…»). */
val HORA_VISPERA: LocalTime = LocalTime.of(19, 0)

/** Como máximo se programan estos recordatorios a la vez (los más próximos). */
const val MAX_RECORDATORIOS = 40

/**
 * Decide qué recordatorios locales programar:
 *  - [minutosAntes] minutos antes de empezar: «En 30 min: Taller de robótica».
 *  - La víspera a las 19:00, si [conVispera] y la actividad es otro día: «Mañana: Taller de robótica».
 * Solo los que aún no pasaron. Las fechas u horas que no se entienden se ignoran (no se inventa nada).
 */
fun planificarRecordatorios(
    actividades: List<ActividadParaRecordar>,
    ahora: LocalDateTime,
    minutosAntes: Int = 30,
    conVispera: Boolean = true
): List<RecordatorioPlaneado> {
    val plan = mutableListOf<RecordatorioPlaneado>()
    // Un valor fuera de rango (0, negativo o más de un día) no debe programar avisos absurdos.
    val minutos = minutosAntes.coerceIn(1, 24 * 60)
    // Si la agenda trae la misma actividad dos veces (por ejemplo, inscripción y equipo), se avisa una sola vez.
    for (a in actividades.distinctBy { it.id }) {
        val inicio = inicioDe(a) ?: continue
        if (!inicio.isAfter(ahora)) continue
        val lugar = a.ubicacion.takeIf { it.isNotBlank() && !it.equals("null", true) }
        val hora = inicio.toLocalTime().toString()

        val previo = inicio.minusMinutes(minutos.toLong())
        if (previo.isAfter(ahora)) plan += RecordatorioPlaneado(
            clave = "${a.id}-antes",
            actividadId = a.id,
            titulo = "En ${textoAnticipacion(minutos)}: ${a.nombre}",
            cuerpo = listOfNotNull("Empieza a las $hora", lugar).joinToString(" · "),
            disparo = previo
        )

        val vispera = inicio.toLocalDate().minusDays(1).atTime(HORA_VISPERA)
        if (conVispera && vispera.isAfter(ahora)) plan += RecordatorioPlaneado(
            clave = "${a.id}-vispera",
            actividadId = a.id,
            titulo = "Mañana: ${a.nombre}",
            cuerpo = listOfNotNull("A las $hora", lugar).joinToString(" · "),
            disparo = vispera
        )
    }
    return plan.sortedBy { it.disparo }.take(MAX_RECORDATORIOS)
}

/** Acepta "15:00", "15:00:00" y también "9:00" (antes una hora de un dígito dejaba la actividad sin recordatorio). */
private val HORA = Regex("^\\s*(\\d{1,2}):(\\d{2})")

private fun inicioDe(a: ActividadParaRecordar): LocalDateTime? = try {
    val partes = HORA.find(a.inicio)?.groupValues ?: return null
    LocalDate.parse(a.fecha.trim().take(10)).atTime(LocalTime.of(partes[1].toInt(), partes[2].toInt()))
} catch (_: DateTimeException) {
    // Fecha u hora imposible ("por confirmar", "25:00"): sin recordatorio, sin inventar nada.
    null
}

/** 30 → «30 min», 60 → «1 hora», 120 → «2 horas» (nombre propio: «textoMinutos» ya existe en el paquete). */
private fun textoAnticipacion(m: Int): String = when {
    m % 60 == 0 && m >= 60 -> if (m == 60) "1 hora" else "${m / 60} horas"
    else -> "$m min"
}

/** Avisos del campus que aún no se notificaron. La primera vez solo se marcan como vistos (no se inunda el teléfono). */
fun avisosNuevos(idsActuales: List<String>, vistos: Set<String>?, maximo: Int = 3): List<String> =
    if (vistos == null) emptyList() else idsActuales.filter { it.isNotBlank() && it !in vistos }.take(maximo)