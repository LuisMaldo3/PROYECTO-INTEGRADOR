package com.tecsup.tcweek.recordatorios

import android.content.Context
import com.tecsup.tcweek.data.remote.AvisoCampus
import com.tecsup.tcweek.domain.avisosNuevos

/**
 * Avisos del campus publicados por Tecsup: el teléfono recuerda cuáles ya vio y notifica solo los nuevos.
 * La primera vez solo los marca como vistos, para no llenar la barra de notificaciones con avisos viejos.
 */
object AvisosLocales {
    private const val PREFS = "vynk_avisos_locales"
    private const val CLAVE_VISTOS = "vistos"

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun notificarNuevos(context: Context, avisos: List<AvisoCampus>) {
        val p = prefs(context)
        val vistos = if (p.contains(CLAVE_VISTOS)) p.getStringSet(CLAVE_VISTOS, emptySet()).orEmpty() else null
        val nuevos = avisosNuevos(avisos.map { it.id }, vistos)
        nuevos.forEach { id -> avisos.firstOrNull { it.id == id }?.let { NotificadorAvisos.mostrarAvisoCampus(context, it) } }
        // Se guarda solo lo que sigue publicado: la lista no crece sin fin.
        p.edit().putStringSet(CLAVE_VISTOS, (vistos.orEmpty() + avisos.map { it.id }).filter { id -> avisos.any { it.id == id } }.toSet()).apply()
    }

    /** Un aviso que ya llegó por push: no se vuelve a notificar en la revisión periódica. */
    fun marcarVisto(context: Context, id: String) {
        val p = prefs(context)
        // Si aún no hay registro, la primera revisión marcará todo como visto sin notificar: no se crea aquí.
        if (!p.contains(CLAVE_VISTOS)) return
        val vistos = p.getStringSet(CLAVE_VISTOS, emptySet()).orEmpty()
        p.edit().putStringSet(CLAVE_VISTOS, vistos + id).apply()
    }

    fun olvidar(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
