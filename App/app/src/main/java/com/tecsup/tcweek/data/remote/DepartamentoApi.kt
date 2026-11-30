package com.tecsup.tcweek.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Uno de los cinco departamentos de Tecsup (mismos ids que los escudos y los torneos). */
data class Departamento(val id: String, val nombre: String, val area: String)

/** Lo que responde /api/mi-departamento. [requerido] = es estudiante y aún no lo eligió. */
data class EstadoDepartamento(val requerido: Boolean, val departamento: Departamento?, val opciones: List<Departamento>)

class ErrorDepartamento(val estado: Int, mensaje: String) : Exception(mensaje)

/** Lógica pura (probada): lee la respuesta del servidor. */
fun leerEstadoDepartamento(json: JSONObject): EstadoDepartamento {
    fun dep(o: JSONObject?) = o?.let { Departamento(it.optString("id"), it.optString("nombre"), it.optString("area")) }
        ?.takeIf { it.id.isNotBlank() }
    val lista = json.optJSONArray("opciones")
    val opciones = (0 until (lista?.length() ?: 0)).mapNotNull { dep(lista!!.optJSONObject(it)) }
    return EstadoDepartamento(json.optBoolean("requerido", false), dep(json.optJSONObject("departamento")), opciones)
}

/**
 * GET /api/mi-departamento  → si debe elegirlo y cuál tiene
 * PUT /api/mi-departamento  → lo elige (solo la primera vez): { "departamento": "mecanica" }
 */
object DepartamentoApi {
    suspend fun estado(token: String): EstadoDepartamento = leerEstadoDepartamento(pedir("GET", token, null))

    suspend fun elegir(token: String, id: String): EstadoDepartamento =
        leerEstadoDepartamento(pedir("PUT", token, JSONObject().put("departamento", id).toString()))

    private suspend fun pedir(metodo: String, token: String, cuerpo: String?): JSONObject = withContext(Dispatchers.IO) {
        val conn = try {
            URL(Servidor.DIRECCION.trimEnd('/') + "/api/mi-departamento").openConnection() as HttpURLConnection
        } catch (e: Exception) {
            throw ErrorDepartamento(0, SIN_CONEXION)
        }
        try {
            conn.requestMethod = metodo
            conn.connectTimeout = 8000
            conn.readTimeout = 15000
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $token")
            if (cuerpo != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.use { it.write(cuerpo.toByteArray(Charsets.UTF_8)) }
            }
            val codigo = try { conn.responseCode } catch (e: java.io.IOException) { throw ErrorDepartamento(0, mensajeAmigable(e)) }
            val texto = (if (codigo in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = runCatching { JSONObject(texto) }.getOrNull()
            if (codigo !in 200..299) {
                val propio = json?.optString("mensaje").orEmpty()
                throw ErrorDepartamento(codigo, propio.ifBlank { motivoHttp(codigo) })
            }
            json ?: JSONObject()
        } finally {
            conn.disconnect()
        }
    }
}
