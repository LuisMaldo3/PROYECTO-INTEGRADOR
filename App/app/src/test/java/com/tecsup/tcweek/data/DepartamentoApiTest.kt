package com.tecsup.tcweek.data

import com.tecsup.tcweek.data.remote.leerEstadoDepartamento
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DepartamentoApiTest {
    private val opciones = """[{"id":"td","nombre":"TD","area":"Tecnología Digital"},{"id":"mecanica","nombre":"Mecánica","area":"Mecánica"}]"""

    @Test fun sinDepartamentoEsRequerido() {
        val e = leerEstadoDepartamento(JSONObject("""{"requerido":true,"departamento":null,"opciones":$opciones}"""))
        assertTrue(e.requerido)
        assertNull(e.departamento)
        assertEquals(listOf("td", "mecanica"), e.opciones.map { it.id })
    }

    @Test fun conDepartamentoNoSePide() {
        val e = leerEstadoDepartamento(JSONObject("""{"requerido":false,"departamento":{"id":"td","nombre":"TD","area":"Tecnología Digital"},"opciones":$opciones}"""))
        assertFalse(e.requerido)
        assertEquals("Tecnología Digital", e.departamento?.area)
    }

    @Test fun respuestaVaciaNoRompe() {
        val e = leerEstadoDepartamento(JSONObject("{}"))
        assertFalse(e.requerido); assertNull(e.departamento); assertTrue(e.opciones.isEmpty())
    }
}
