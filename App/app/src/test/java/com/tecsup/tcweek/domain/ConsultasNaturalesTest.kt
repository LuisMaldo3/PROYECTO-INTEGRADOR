package com.tecsup.tcweek.domain

import org.junit.Assert.*
import org.junit.Test
import com.tecsup.tcweek.domain.EjemplosConsultasNaturales
import com.tecsup.tcweek.domain.esConsultaDeActividades

class ConsultasNaturalesTest {
    @Test fun reconoceRespuestasTematicasConTarjetas() {
        assertTrue(esConsultaDeActividades("tema_horario"))
        assertTrue(esConsultaDeActividades("momento"))
        assertFalse(esConsultaDeActividades("ubicacion"))
    }

    @Test fun muestraEjemplosDeTemaYHorario() {
        assertTrue(EjemplosConsultasNaturales.preguntas.any { it.contains("deportes") && it.contains("3") })
        assertTrue(EjemplosConsultasNaturales.preguntas.all { it.length <= 600 })
    }
}
