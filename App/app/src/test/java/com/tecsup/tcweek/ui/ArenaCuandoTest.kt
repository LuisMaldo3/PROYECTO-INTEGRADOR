package com.tecsup.tcweek.ui

import com.tecsup.tcweek.ui.results.cuandoSeJuega
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

/** T&C ARENA: el «VS» del marcador dice cuándo se juega el partido. */
class ArenaCuandoTest {
    private val hoy = LocalDate.parse("2026-11-28")

    @Test fun hoyMananaYEnVariosDias() {
        assertEquals("Hoy", cuandoSeJuega("2026-11-28", hoy))
        assertEquals("Mañana", cuandoSeJuega("2026-11-29", hoy))
        assertEquals("en 2 días", cuandoSeJuega("2026-11-30", hoy))
    }

    @Test fun pasadoLejanoOInvalidoNoMuestraNada() {
        assertEquals("", cuandoSeJuega("2026-11-20", hoy))
        assertEquals("", cuandoSeJuega("2027-02-01", hoy))
        assertEquals("", cuandoSeJuega("", hoy))
    }
}
