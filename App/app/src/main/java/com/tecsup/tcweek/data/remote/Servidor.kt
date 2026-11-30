package com.tecsup.tcweek.data.remote

import com.tecsup.tcweek.BuildConfig

object Servidor {
    // Se define en app/build.gradle.kts (propiedad backend.url de local.properties).
    // Por defecto: http://10.0.2.2:8081, la PC vista desde el emulador.
    val DIRECCION: String = BuildConfig.BACKEND_URL

    /**
     * true si el servidor está en la red de casa o de la universidad (tu PC o el emulador). Solo entonces hace falta
     * el permiso de «dispositivos de la red local»; con el servidor en internet (Render) no se pide.
     */
    val esLocal: Boolean get() = esDireccionLocal(DIRECCION)
}

/** http://10.0.2.2:8081, http://192.168.1.5:8081, localhost… → true; https://algo.onrender.com → false. */
fun esDireccionLocal(direccion: String): Boolean {
    val host = direccion.substringAfter("://").substringBefore("/").substringBefore(":").lowercase()
    if (host.isBlank() || host == "localhost" || host.endsWith(".local")) return true
    val partes = host.split(".").mapNotNull { it.toIntOrNull() }
    if (partes.size != 4) return false
    return partes[0] == 10 || partes[0] == 127 || (partes[0] == 192 && partes[1] == 168) ||
        (partes[0] == 172 && partes[1] in 16..31) || (partes[0] == 169 && partes[1] == 254)
}
