package com.tecsup.tcweek.domain

import com.tecsup.tcweek.data.remote.ActividadAgenda
import com.tecsup.tcweek.ui.agenda.PestanaAgenda
import com.tecsup.tcweek.ui.agenda.esCodigoInterno
import com.tecsup.tcweek.ui.agenda.filtrarAgenda
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Agenda: Próximas / Pasadas / Todas, siempre de la más antigua a la más reciente. */
class AgendaFiltroTest {
    private fun a(id: String, fecha: String, hora: String) = ActividadAgenda(id, id, fecha, hora, "", "", "", "inscrita")
    private val lista = listOf(a("c", "2026-11-30", "10:00"), a("a", "2026-11-10", "09:00"),
        a("b", "2026-11-29", "08:00"), a("d", "2026-11-29", "07:00"), a("x", "mal", "01:00"))

    @Test fun proximasDesdeHoyEnOrden() =
        assertEquals(listOf("d", "b", "c"), filtrarAgenda(lista, PestanaAgenda.PROXIMAS, "2026-11-29").map { it.id })

    @Test fun pasadasAntesDeHoy() =
        assertEquals(listOf("a"), filtrarAgenda(lista, PestanaAgenda.PASADAS, "2026-11-29").map { it.id })

    @Test fun todasDeLaMasAntiguaALaMasReciente() =
        assertEquals(listOf("a", "d", "b", "c"), filtrarAgenda(lista, PestanaAgenda.TODAS, "2026-11-29").map { it.id })

    @Test fun losCodigosDeCategoriaNoSeMuestran() {
        assertTrue(esCodigoInterno("vynk120-cat-1"))
        assertTrue(esCodigoInterno("6ae365f208c3612651a7a678"))
        assertFalse(esCodigoInterno("Deportes"))
        assertFalse(esCodigoInterno("Música y canto"))
    }
}
