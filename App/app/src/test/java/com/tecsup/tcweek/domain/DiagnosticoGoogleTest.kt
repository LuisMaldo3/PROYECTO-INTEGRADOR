package com.tecsup.tcweek.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** «Continuar con Google»: distinguir un celular sin cuenta de una app compilada en una PC no registrada. */
class DiagnosticoGoogleTest {
    private val registrada = "8aa7f80000000000000000000000000000000001"

    @Test fun formateaLaHuellaComoLaMuestraGoogleCloud() {
        assertEquals("00:0A:FF:7F", formatearHuella(byteArrayOf(0, 10, -1, 127)))
    }

    @Test fun leeLasHuellasRegistradasYDescartaLoQueNoLoEs() {
        assertEquals(setOf(registrada), huellasRegistradas(" $registrada ,xyz,,123"))
        assertTrue(huellasRegistradas("").isEmpty())
    }

    @Test fun siLaHuellaEstaRegistradaElProblemaEsQueNoHayCuenta() {
        val conDosPuntos = registrada.uppercase().chunked(2).joinToString(":")
        assertEquals(CausaSinCuentaGoogle.SIN_CUENTA, causaSinCuentaGoogle(conDosPuntos, setOf(registrada)))
        assertTrue(mensajeSinCuentaGoogle(CausaSinCuentaGoogle.SIN_CUENTA, conDosPuntos).contains("Agregar cuenta"))
    }

    @Test fun siLaHuellaNoEstaRegistradaLoDiceYMuestraLaHuella() {
        val otra = "11:22:33:44:55:66:77:88:99:00:AA:BB:CC:DD:EE:FF:11:22:33:44"
        assertEquals(CausaSinCuentaGoogle.APP_NO_REGISTRADA, causaSinCuentaGoogle(otra, setOf(registrada)))
        val mensaje = mensajeSinCuentaGoogle(CausaSinCuentaGoogle.APP_NO_REGISTRADA, otra)
        assertTrue(mensaje.contains("no reconoce esta instalación"))
        assertTrue(mensaje.contains(otra))
        assertFalse(mensaje.contains("Agregar cuenta"))
    }

    @Test fun sinDatosParaCompararDaUnMensajeQueCubreLosDosCasos() {
        assertEquals(CausaSinCuentaGoogle.DESCONOCIDA, causaSinCuentaGoogle(null, setOf(registrada)))
        assertEquals(CausaSinCuentaGoogle.DESCONOCIDA, causaSinCuentaGoogle("AA:BB", emptySet()))
    }

    @Test fun reconoceLosErroresDeConfiguracionDeGoogle() {
        assertTrue(esErrorDeConfiguracionGoogle("[10] Developer console is not set up correctly."))
        assertTrue(esErrorDeConfiguracionGoogle("[28433] Cannot find a matching credential."))
        assertFalse(esErrorDeConfiguracionGoogle("User cancelled"))
        assertFalse(esErrorDeConfiguracionGoogle(null))
    }
}
