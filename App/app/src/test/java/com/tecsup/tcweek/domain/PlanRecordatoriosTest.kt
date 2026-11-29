package com.tecsup.tcweek.domain

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanRecordatoriosTest {
    private val ahora = LocalDateTime.of(2026, 11, 25, 10, 0)

    private fun act(id: String, fecha: String, inicio: String, lugar: String = "Lab 4B") =
        ActividadParaRecordar(id, "Taller $id", fecha, inicio, lugar)

    @Test
    fun programaTreintaMinutosAntesYLaVispera() {
        val plan = planificarRecordatorios(listOf(act("a", "2026-11-26", "15:00")), ahora)
        assertEquals(listOf("a-vispera", "a-antes"), plan.map { it.clave })
        assertEquals(LocalDateTime.of(2026, 11, 25, 19, 0), plan[0].disparo)
        assertEquals(LocalDateTime.of(2026, 11, 26, 14, 30), plan[1].disparo)
        assertEquals("En 30 min: Taller a", plan[1].titulo)
        assertEquals("Empieza a las 15:00 · Lab 4B", plan[1].cuerpo)
    }

    @Test
    fun hoyNoTieneVisperaYLoPasadoSeIgnora() {
        val plan = planificarRecordatorios(listOf(act("hoy", "2026-11-25", "12:00"), act("ya", "2026-11-25", "09:00")), ahora)
        assertEquals(listOf("hoy-antes"), plan.map { it.clave })
    }

    @Test
    fun fechaInvalidaNoRompe() {
        assertTrue(planificarRecordatorios(listOf(act("x", "por confirmar", "??")), ahora).isEmpty())
    }

    @Test
    fun avisosPrimeraVezNoNotifica() {
        assertTrue(avisosNuevos(listOf("1", "2"), null).isEmpty())
        assertEquals(listOf("3"), avisosNuevos(listOf("3", "1"), setOf("1", "2")))
    }

    @Test
    fun pushDeAvisoDeCampus() {
        val a = leerAvisoCampus(mapOf("tipo" to "aviso_campus", "avisoId" to "a1", "titulo" to "Feria", "cuerpo" to "Viernes"))
        assertEquals("a1", a?.id)
        assertEquals("Viernes", a?.mensaje)
        assertTrue(leerAvisoCampus(mapOf("tipo" to "aviso_campus", "titulo" to "Sin id")) == null)
        assertTrue(leerAvisoCampus(mapOf("tipo" to "recordatorio_actividad", "avisoId" to "x", "titulo" to "t")) == null)
    }

    @Test
    fun unaHoraDeUnDigitoTambienSeRecuerda() {
        val plan = planificarRecordatorios(listOf(act("b", "2026-11-25", "9:00 ")), ahora.minusHours(3))
        assertEquals(listOf("b-antes"), plan.map { it.clave })
        assertEquals("Empieza a las 09:00 · Lab 4B", plan[0].cuerpo)
    }

    @Test
    fun laMismaActividadRepetidaSeAvisaUnaVez() {
        val plan = planificarRecordatorios(listOf(act("c", "2026-11-25", "12:00"), act("c", "2026-11-25", "12:00")), ahora)
        assertEquals(listOf("c-antes"), plan.map { it.clave })
    }

    @Test
    fun minutosFueraDeRangoNoProgramanAvisosRaros() {
        val plan = planificarRecordatorios(listOf(act("d", "2026-11-25", "12:00")), ahora, minutosAntes = 0)
        assertEquals("En 1 min: Taller d", plan.single().titulo)
        assertTrue(planificarRecordatorios(listOf(act("e", "2026-11-25", "25:00")), ahora).isEmpty())
    }
}