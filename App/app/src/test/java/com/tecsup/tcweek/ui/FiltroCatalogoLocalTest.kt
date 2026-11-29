package com.tecsup.tcweek.ui

import com.tecsup.tcweek.data.remote.ActividadCatalogo
import com.tecsup.tcweek.ui.catalog.TipoCatalogo
import com.tecsup.tcweek.ui.catalog.diaYMes
import com.tecsup.tcweek.ui.catalog.filtrarCatalogo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FiltroCatalogoLocalTest {
    private fun actividad(id: String, nombre: String, tipo: String = "actividad", descripcion: String = "") = ActividadCatalogo(
        id = id, nombre = nombre, descripcion = descripcion, fecha = "2026-10-19", horaInicio = "10:00", horaFin = "11:00",
        cupos = 10, maximo = 20, organizador = "Tecsup", tipoActividad = tipo
    )

    private val lista = listOf(
        actividad("1", "Torneo de Fútbol", tipo = "competencia"),
        actividad("2", "Charla de robótica", descripcion = "Electrónica aplicada"),
        actividad("3", "Taller de Química")
    )

    @Test
    fun `sin busqueda ni tipo devuelve todo`() {
        assertEquals(listOf("1", "2", "3"), filtrarCatalogo(lista, "", TipoCatalogo.TODAS).map { it.id })
    }

    @Test
    fun `la busqueda ignora tildes y mayusculas y mira la descripcion`() {
        assertEquals(listOf("1"), filtrarCatalogo(lista, "futbol", TipoCatalogo.TODAS).map { it.id })
        assertEquals(listOf("2"), filtrarCatalogo(lista, "ELECTRONICA", TipoCatalogo.TODAS).map { it.id })
    }

    @Test
    fun `el tipo separa competencias de otras actividades`() {
        assertEquals(listOf("1"), filtrarCatalogo(lista, "", TipoCatalogo.COMPETENCIAS).map { it.id })
        assertEquals(listOf("2", "3"), filtrarCatalogo(lista, "", TipoCatalogo.ACTIVIDADES).map { it.id })
        assertEquals(TipoCatalogo.TODAS, TipoCatalogo.de("otro"))
    }

    @Test
    fun `fecha corta de la tarjeta`() {
        assertEquals("19" to "OCT", diaYMes("2026-10-19"))
        assertNull(diaYMes("sin fecha"))
    }
}
