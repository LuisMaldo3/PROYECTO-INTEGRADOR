package com.tecsup.tcweek.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Notificación de actividad nueva y la imagen que se muestra al desplegar. */
class ActividadNuevaPushTest {
    private val servidor = "https://vynk.onrender.com/"

    @Test fun laImagenSeArmaConElServidor() {
        assertEquals("https://vynk.onrender.com/api/portadas/archivo/65f0a1b2c3d4e5f6a7b8c9d0",
            urlImagenPush("65f0a1b2c3d4e5f6a7b8c9d0", servidor))
        assertEquals("https://img.ejemplo.com/a.jpg", urlImagenPush("https://img.ejemplo.com/a.jpg", servidor))
        assertEquals("", urlImagenPush("http://inseguro", servidor))
        assertEquals("", urlImagenPush(null, servidor))
    }

    @Test fun leeLaActividadNueva() {
        val n = leerActividadNueva(mapOf("tipo" to "actividad_nueva", "actividadId" to "a1", "titulo" to "Final de fútbol 7",
            "cuerpo" to "dom 29 nov · 16:00 · Cancha B", "categoria" to "Deportes", "imagen" to ""), servidor)!!
        assertEquals("a1", n.id)
        assertEquals("Deportes", n.categoria)
        assertNull(leerActividadNueva(mapOf("tipo" to "aviso_campus", "avisoId" to "x"), servidor))
    }
}
