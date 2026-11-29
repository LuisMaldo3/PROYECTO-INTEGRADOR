package com.tecsup.tcweek.ui.catalog

import com.tecsup.tcweek.data.remote.EquipoTorneo
import com.tecsup.tcweek.data.remote.PartidoTorneo
import com.tecsup.tcweek.data.remote.Torneo
import com.tecsup.tcweek.ui.theme.Departamentos

/** T&C ARENA y Karadúo · lógica de pantalla sin Compose (se prueba con JUnit). */
data class RondaTorneo(val ronda: Int, val nombre: String, val partidos: List<PartidoTorneo>)

object TorneosReglas {
    fun agruparRondas(partidos: List<PartidoTorneo>): List<RondaTorneo> =
        partidos.groupBy { it.ronda }.toSortedMap().map { (ronda, ps) ->
            RondaTorneo(ronda, ps.first().nombreRonda, ps.sortedBy { it.posicion })
        }

    /** Número junto a cada departamento (marcador o sets); null si el torneo solo registra ganador. */
    fun puntajeDeLado(p: PartidoTorneo, lado: Char): Int? {
        val r = p.resultado ?: return null
        return when (r.modo) {
            "sets" -> if (lado == 'a') r.setsA else r.setsB
            "marcador" -> if (lado == 'a') r.a else r.b
            else -> null
        }
    }

    /** «Ganó TD», «Ganó TD en el desempate»; vacío si todavía no hay ganador. */
    fun fraseGanador(p: PartidoTorneo, nombreDe: (String) -> String = { Departamentos.nombre(it) }): String {
        if (p.descanso || p.ganador == null) return ""
        val nombre = nombreDe(p.ganador)
        return if (p.resultado?.ganadorPenales != null) "Ganó $nombre en el desempate" else "Ganó $nombre"
    }

    /** Enfrentamientos con rivales y horario, por fecha y hora. */
    fun calendario(t: Torneo): List<PartidoTorneo> = t.partidos
        .filter { !it.descanso && it.a != null && it.b != null && it.fecha.isNotBlank() && it.hora.isNotBlank() && it.estado != "cancelado" }
        .sortedWith(compareBy({ it.fecha }, { it.hora }))

    fun porDia(partidos: List<PartidoTorneo>): List<Pair<String, List<PartidoTorneo>>> =
        partidos.groupBy { it.fecha }.toSortedMap().map { (fecha, ps) -> fecha to ps }

    /** Jugados sobre los que realmente se juegan (los descansos no cuentan). */
    fun avance(t: Torneo): Pair<Int, Int> {
        val jugables = t.partidos.filter { !it.descanso }
        return jugables.count { it.estado == "finalizado" } to jugables.size
    }

    fun deTipo(torneos: List<Torneo>, tipo: String): List<Torneo> =
        torneos.filter { it.tipo == tipo }.sortedBy { it.deporte.lowercase() }

    /** Porcentaje de enfrentamientos jugados (0 a 100) para la barra de avance. */
    fun porcentaje(t: Torneo): Int {
        val (jugados, total) = avance(t)
        return if (total > 0) Math.round(jugados * 100f / total) else 0
    }

    /** Podio: campeón, subcampeón y quien ganó el partido por el 3.er puesto (null donde todavía no hay). */
    fun podio(t: Torneo): List<String?> {
        val tercero = t.partidos.firstOrNull { it.tercerPuesto && it.estado == "finalizado" && it.ganador != null }?.ganador
        return listOf(t.campeon, t.subcampeon, tercero)
    }

    /** Próximo enfrentamiento por jugar desde [hoy] (fecha ISO «2026-11-26»). */
    fun proximo(t: Torneo, hoy: String): PartidoTorneo? =
        calendario(t).firstOrNull { it.estado != "finalizado" && it.fecha >= hoy }

    private val DIAS_CORTOS = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    private val MESES_CORTOS = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

    /** «2026-11-26» → «Jue 26 nov» (cabe en una llave); vacío si la fecha no es válida. */
    fun fechaCorta(iso: String?): String {
        val f = fechaValida(iso) ?: return ""
        return "${DIAS_CORTOS[f.dayOfWeek.value - 1]} ${f.dayOfMonth} ${MESES_CORTOS[f.monthValue - 1]}"
    }

    /** Línea de estado de una llave: «Final del partido», «En juego», «Jue 26 nov · 16:00», «Esperando rivales»… */
    fun estadoCorto(p: PartidoTorneo): String = when {
        p.descanso -> "Pase directo"
        p.estado == "finalizado" -> if (p.provisional) "Por validar" else "Final del partido"
        p.estado == "en_curso" -> "En juego"
        p.estado == "suspendido" -> "Suspendido"
        p.estado == "cancelado" -> "Cancelado"
        p.fecha.isNotBlank() && p.hora.isNotBlank() -> "${fechaCorta(p.fecha)} · ${p.hora}"
        p.a != null && p.b != null -> "Horario por confirmar"
        else -> "Esperando rivales"
    }

    /** Nombre, área y departamento de un participante. Si no está entre los equipos, se trata como un departamento. */
    fun equipo(t: Torneo, id: String?): EquipoTorneo? {
        if (id == null) return null
        t.equipos[id]?.let { return it }
        val d = Departamentos.porId(id) ?: return EquipoTorneo(id, id, "", null)
        return EquipoTorneo(id, d.nombre, d.area, id)
    }
}
