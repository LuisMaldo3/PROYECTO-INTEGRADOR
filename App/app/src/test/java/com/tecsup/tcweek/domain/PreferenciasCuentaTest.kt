package com.tecsup.tcweek.domain

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** US-84: conservar las preferencias sin que la copia del celular reemplace lo que dice el servidor. */
class PreferenciasCuentaTest {
    private val servidorOscuro = PreferenciasCuenta(TemaCuenta.OSCURO, porFecha = true, recomendaciones = false, guardadas = true)

    // ---------- T02: lo que entrega el servidor ----------

    @Test fun leeLasPreferenciasDelServidor() {
        val p = leerPreferenciasCuenta(JSONObject("""{"tema":"oscuro","ordenCatalogo":"fecha","recomendaciones":false,"actualizadoEn":"2026-11-27T15:00:00Z"}"""))!!
        assertEquals(TemaCuenta.OSCURO, p.tema)
        assertTrue(p.porFecha)
        assertFalse(p.recomendaciones)
        assertTrue(p.guardadas)
    }

    @Test fun sinFechaDeGuardadoSonLasPorDefectoYUnTemaRaroEsClaro() {
        val p = leerPreferenciasCuenta(JSONObject("""{"tema":"morado","ordenCatalogo":"intereses","actualizadoEn":null}"""))!!
        assertEquals(TemaCuenta.CLARO, p.tema)
        assertFalse(p.porFecha)
        assertTrue(p.recomendaciones)
        assertFalse(p.guardadas)
    }

    @Test fun unServidorAntiguoSinPreferenciasNoDevuelveNada() {
        assertNull(leerPreferenciasCuenta(null))
        assertNull(leerPreferenciasCuenta(JSONObject("""{"token":"x"}""")))
    }

    @Test fun elCuerpoSoloLlevaLoQueHayQueSubir() {
        assertEquals("""{"tema":"sistema"}""", cuerpoPreferencias(TemaCuenta.SISTEMA, null).toString())
        assertEquals("""{"ordenCatalogo":"fecha"}""", cuerpoPreferencias(null, true).toString())
        assertEquals("intereses", cuerpoPreferencias(null, false).getString("ordenCatalogo"))
    }

    // ---------- T04 / T06: reconciliar la copia local con el servidor ----------

    @Test fun elServidorMandaSobreLaCopiaLocal() {
        val plan = reconciliar(CopiaLocal(TemaCuenta.CLARO, porFecha = false), servidorOscuro)
        assertEquals(TemaCuenta.OSCURO, plan.tema)
        assertTrue(plan.porFecha)
        assertFalse(plan.hayQueSubir)
    }

    @Test fun unCambioHechoSinConexionSeConservaYSeSube() {
        val plan = reconciliar(CopiaLocal(TemaCuenta.SISTEMA, porFecha = false, temaPendiente = true), servidorOscuro)
        assertEquals(TemaCuenta.SISTEMA, plan.tema)
        assertTrue(plan.subirTema)
        // El orden no estaba pendiente: se adopta el del servidor y no se sube.
        assertTrue(plan.porFecha)
        assertFalse(plan.subirOrden)
    }

    @Test fun sinRespuestaDelServidorSeSigueConLaCopiaYSeReintentaLoPendiente() {
        val plan = reconciliar(CopiaLocal(TemaCuenta.OSCURO, porFecha = true, ordenPendiente = true), null)
        assertEquals(TemaCuenta.OSCURO, plan.tema)
        assertTrue(plan.porFecha)
        assertFalse(plan.subirTema)
        assertTrue(plan.subirOrden)
    }

    @Test fun unaCuentaSinPreferenciasTomaLasDelCelularYLasSube() {
        val nueva = PreferenciasCuenta(TemaCuenta.CLARO, porFecha = false, recomendaciones = true, guardadas = false)
        val plan = reconciliar(CopiaLocal(TemaCuenta.OSCURO, porFecha = true), nueva)
        assertEquals(TemaCuenta.OSCURO, plan.tema)
        assertTrue(plan.porFecha)
        assertTrue(plan.subirTema && plan.subirOrden)
    }

    // ---------- T06: estado visual del catálogo ----------

    private val opciones = OpcionesFiltro(categorias = listOf(OpcionFiltro("deportes", "Deportes", 4), OpcionFiltro("musica", "Música", 2)))

    @Test fun conservaLosFiltrosQueElServidorTodaviaOfrece() {
        val guardado = EstadoCatalogo(franja = "tarde", categoria = "deportes", area = "Mecánica", tipo = "competencias")
        assertEquals(guardado, depurarEstadoCatalogo(guardado, opciones))
    }

    @Test fun descartaUnaCategoriaQueYaNoExisteYUnaFranjaInvalida() {
        val guardado = EstadoCatalogo(franja = "madrugada", categoria = "robotica", area = "Mecánica", tipo = "competencias")
        val limpio = depurarEstadoCatalogo(guardado, opciones)
        assertEquals("", limpio.franja)
        assertEquals("", limpio.categoria)
        assertEquals("Mecánica", limpio.area)
        assertEquals("competencias", limpio.tipo)
    }
}
