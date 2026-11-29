package com.tecsup.tcweek.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import com.tecsup.tcweek.domain.etiquetaOrigenAgenda

class AgendaSugeridaReglasTest {
    @Test fun identificaAgendaDeGemini() = assertEquals("✦ Priorizada con Gemini", etiquetaOrigenAgenda("ia"))
    @Test fun noConfundeRespaldoConIa() = assertEquals("Propuesta sin IA, por reglas", etiquetaOrigenAgenda("reglas"))
    @Test fun sinActividadesNoAfirmaQueUsoIa() = assertEquals("No hay sugerencias disponibles", etiquetaOrigenAgenda("sin_actividades"))
}
