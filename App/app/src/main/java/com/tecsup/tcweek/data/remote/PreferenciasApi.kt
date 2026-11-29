package com.tecsup.tcweek.data.remote

import com.tecsup.tcweek.domain.PreferenciasCuenta
import com.tecsup.tcweek.domain.TemaCuenta
import com.tecsup.tcweek.domain.cuerpoPreferencias
import com.tecsup.tcweek.domain.leerPreferenciasCuenta
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * US-84: preferencias de la cuenta (valen en todos sus celulares).
 *
 *  GET /api/preferencias                              -> { tema, ordenCatalogo, recomendaciones, actualizadoEn }
 *  PUT /api/preferencias  { tema?, ordenCatalogo? }   -> lo mismo, ya guardado
 */
object PreferenciasApi {
    suspend fun obtener(token: String): PreferenciasCuenta? = leerPreferenciasCuenta(pedir("GET", token, null))

    suspend fun guardar(token: String, tema: TemaCuenta?, porFecha: Boolean?): PreferenciasCuenta? =
        leerPreferenciasCuenta(pedir("PUT", token, cuerpoPreferencias(tema, porFecha)))

    private suspend fun pedir(metodo: String, token: String, cuerpo: JSONObject?): JSONObject = withContext(Dispatchers.IO) {
        val conn = URL(Servidor.DIRECCION.trimEnd('/') + "/api/preferencias").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = metodo
            conn.connectTimeout = 8000
            conn.readTimeout = 12000
            conn.setRequestProperty("Authorization", "Bearer $token")
            conn.setRequestProperty("Accept", "application/json")
            if (cuerpo != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.outputStream.use { it.write(cuerpo.toString().toByteArray(Charsets.UTF_8)) }
            }
            val codigo = conn.responseCode
            if (codigo !in 200..299) throw IllegalStateException(
                if (codigo == 401) "Tu sesión expiró. Vuelve a ingresar."
                else mensajeHttp("No se pudieron sincronizar tus preferencias", codigo)
            )
            JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } finally {
            conn.disconnect()
        }
    }
}
