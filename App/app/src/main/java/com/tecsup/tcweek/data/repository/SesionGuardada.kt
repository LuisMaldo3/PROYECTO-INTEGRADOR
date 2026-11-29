package com.tecsup.tcweek.data.repository

import android.content.Context

data class DatosDeEntrada(
    val llave: String,
    val nombre: String,
    val correo: String,
    val rol: String,
    /** US-84 T02: preferencias de la cuenta que llegan con el inicio de sesión (no se guardan con la sesión). */
    val preferencias: com.tecsup.tcweek.domain.PreferenciasCuenta? = null
)

class SesionGuardada(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(NOMBRE, Context.MODE_PRIVATE)

    fun guardar(datos: DatosDeEntrada) {
        prefs.edit()
            .putString(LLAVE, datos.llave)
            .putString(NOMBRE_PERSONA, datos.nombre)
            .putString(CORREO, datos.correo)
            .putString(ROL, datos.rol)
            .apply()
    }

    fun leer(): DatosDeEntrada? {
        val llave = prefs.getString(LLAVE, null) ?: return null
        if (llave.isBlank()) return null
        return DatosDeEntrada(
            llave = llave,
            nombre = prefs.getString(NOMBRE_PERSONA, "").orEmpty(),
            correo = prefs.getString(CORREO, "").orEmpty(),
            rol = prefs.getString(ROL, "usuario").orEmpty()
        )
    }

    /**
     * Borra todos los datos de la sesión. Usa commit() (y no apply()) para que el borrado quede
     * escrito en el disco antes de seguir, aunque el sistema cierre la app justo después.
     */
    fun borrar() {
        prefs.edit().clear().commit()
    }

    private companion object {
        const val NOMBRE = "vynk_sesion"
        const val LLAVE = "llave"
        const val NOMBRE_PERSONA = "nombre"
        const val CORREO = "correo"
        const val ROL = "rol"
    }
}