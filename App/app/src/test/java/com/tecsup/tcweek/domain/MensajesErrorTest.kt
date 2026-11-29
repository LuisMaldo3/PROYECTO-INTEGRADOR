package com.tecsup.tcweek.domain

import com.tecsup.tcweek.data.remote.SIN_CONEXION
import com.tecsup.tcweek.data.remote.mensajeAmigable
import com.tecsup.tcweek.data.remote.mensajeHttp
import com.tecsup.tcweek.data.remote.motivoHttp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MensajesErrorTest {
    @Test fun ningunMensajeMuestraCodigosHttp() {
        for (c in listOf(0, 400, 401, 403, 404, 409, 429, 500, 502, 503, 418)) assertFalse(motivoHttp(c).contains("HTTP"))
        assertEquals("No se pudo cargar la agenda. El recurso solicitado no existe o fue eliminado.", mensajeHttp("No se pudo cargar la agenda", 404))
    }

    @Test fun losErroresDeRedSalenClaros() {
        assertEquals(SIN_CONEXION, mensajeAmigable(java.net.ConnectException("failed to connect to /192.168.1.5 (port 8081)")))
        assertTrue(mensajeAmigable(java.net.SocketTimeoutException("timeout")).startsWith("El servidor tardó"))
        assertTrue(mensajeAmigable(java.net.UnknownHostException("x")).startsWith("Sin conexión a internet"))
    }

    @Test fun losMensajesDelServidorSeConservan() {
        assertEquals("No hay cupos disponibles.", mensajeAmigable(IllegalStateException("No hay cupos disponibles.")))
        assertEquals("Respaldo", mensajeAmigable(IllegalStateException(), "Respaldo"))
    }
}
