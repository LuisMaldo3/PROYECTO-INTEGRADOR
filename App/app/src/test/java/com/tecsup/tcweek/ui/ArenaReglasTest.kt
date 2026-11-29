package com.tecsup.tcweek.ui

import com.tecsup.tcweek.data.remote.PartidoTorneo
import com.tecsup.tcweek.data.remote.Torneo
import com.tecsup.tcweek.data.remote.TorneosApi
import com.tecsup.tcweek.ui.catalog.TorneosReglas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArenaReglasTest {
    private fun partido(
        id: String, estado: String = "pendiente", a: String? = "td", b: String? = "quimica", ganador: String? = null,
        fecha: String = "", hora: String = "", tercerPuesto: Boolean = false, provisional: Boolean = false
    ) = PartidoTorneo(id, 1, 1, "Final", a, b, estado, false, fecha, hora, "", ganador, provisional, null, tercerPuesto)

    private fun torneo(vararg ps: PartidoTorneo, campeon: String? = null, sub: String? = null) =
        Torneo("t1", "arena", "Fútbol", "marcador", "en_curso", listOf("td", "quimica"), campeon, sub, ps.toList())

    @Test
    fun `podio con el ganador del partido por el tercer puesto`() {
        val t = torneo(partido("f", "finalizado", ganador = "td"), partido("t", "finalizado", "mecanica", "electricidad", "electricidad", tercerPuesto = true),
            campeon = "td", sub = "quimica")
        assertEquals(listOf("td", "quimica", "electricidad"), TorneosReglas.podio(t))
        assertEquals(listOf(null, null, null), TorneosReglas.podio(torneo(partido("f"))))
    }

    @Test
    fun `estado corto de cada llave`() {
        assertEquals("Final del partido", TorneosReglas.estadoCorto(partido("1", "finalizado", ganador = "td")))
        assertEquals("Por validar", TorneosReglas.estadoCorto(partido("1", "finalizado", ganador = "td", provisional = true)))
        assertEquals("En juego", TorneosReglas.estadoCorto(partido("1", "en_curso")))
        assertEquals("Jue 26 nov · 16:00", TorneosReglas.estadoCorto(partido("1", "programado", fecha = "2026-11-26", hora = "16:00")))
        assertEquals("Esperando rivales", TorneosReglas.estadoCorto(partido("1", b = null)))
        assertEquals("", TorneosReglas.fechaCorta("2026-02-30"))
    }

    @Test
    fun `proximo partido y porcentaje de avance`() {
        val t = torneo(partido("1", "finalizado", fecha = "2026-11-24", hora = "10:00", ganador = "td"),
            partido("2", "programado", fecha = "2026-11-28", hora = "09:00"), partido("3", "programado", fecha = "2026-11-27", hora = "18:00"))
        assertEquals("3", TorneosReglas.proximo(t, "2026-11-26")?.id)
        assertNull(TorneosReglas.proximo(t, "2026-12-01"))
        assertEquals(33, TorneosReglas.porcentaje(t))
    }

    @Test
    fun `lee el tercer puesto y la validacion de la final`() {
        val json = """{"torneos":[{"id":"t","tipo":"arena","deporte":"Vóley","campeonValidado":false,
            "partidos":[{"id":"p","ronda":2,"nombreRonda":"Final","tercerPuesto":true,"estado":"pendiente"}]}]}"""
        val t = TorneosApi.leer(json).first()
        assertFalse(t.campeonValidado)
        assertTrue(t.partidos.first().tercerPuesto)
    }
}
