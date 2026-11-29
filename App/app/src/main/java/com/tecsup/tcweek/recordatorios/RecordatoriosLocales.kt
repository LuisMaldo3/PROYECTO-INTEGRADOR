package com.tecsup.tcweek.recordatorios

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.tecsup.tcweek.data.remote.ActividadAgenda
import com.tecsup.tcweek.domain.ActividadParaRecordar
import com.tecsup.tcweek.domain.RecordatorioPlaneado
import com.tecsup.tcweek.domain.planificarRecordatorios
import java.time.LocalDateTime
import java.time.ZoneId
import org.json.JSONArray
import org.json.JSONObject

/**
 * Recordatorios que el propio teléfono programa con AlarmManager: funcionan sin internet y aunque el servidor no
 * envíe nada. Se reprograman cada vez que se carga la agenda, al reiniciar el teléfono y en la revisión periódica.
 *
 * Se usan alarmas inexactas (setAndAllowWhileIdle): no piden el permiso especial de alarmas exactas y Android
 * las entrega con unos minutos de margen, suficiente para «empieza en 30 min».
 */
object RecordatoriosLocales {
    private const val PREFS = "vynk_recordatorios_locales"
    private const val CLAVE_PLAN = "plan"
    private const val CLAVE_ACTIVAS = "activas"
    private const val CLAVE_MINUTOS = "minutos_antes"
    private const val CLAVE_VISPERA = "vispera"
    private const val CLAVE_AGENDA = "agenda"

    const val ACCION_MOSTRAR = "com.tecsup.tcweek.RECORDATORIO_LOCAL"
    const val ACCION_REVISAR = "com.tecsup.tcweek.REVISAR_AVISOS"
    const val EXTRA_ID = "actividad_id"
    const val EXTRA_TITULO = "titulo"
    const val EXTRA_CUERPO = "cuerpo"

    /** Opciones de anticipación que ofrece el perfil. */
    val OPCIONES_MINUTOS = listOf(15, 30, 60)

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun activos(context: Context): Boolean = prefs(context).getBoolean(CLAVE_ACTIVAS, true)
    fun minutosAntes(context: Context): Int = prefs(context).getInt(CLAVE_MINUTOS, 30)
    fun conVispera(context: Context): Boolean = prefs(context).getBoolean(CLAVE_VISPERA, true)

    /** Cambia los ajustes y vuelve a programar con la última agenda conocida. */
    fun ajustar(context: Context, activos: Boolean = activos(context), minutos: Int = minutosAntes(context),
                vispera: Boolean = conVispera(context)) {
        prefs(context).edit().putBoolean(CLAVE_ACTIVAS, activos).putInt(CLAVE_MINUTOS, minutos)
            .putBoolean(CLAVE_VISPERA, vispera).apply()
        reprogramar(context)
    }

    /** Se llama con la agenda recién cargada del servidor: guarda una copia y programa los recordatorios. */
    fun sincronizarAgenda(context: Context, agenda: List<ActividadAgenda>) {
        val json = JSONArray()
        agenda.forEach { a ->
            json.put(JSONObject().put("id", a.id).put("nombre", a.nombre).put("fecha", a.fecha)
                .put("inicio", a.inicio).put("ubicacion", a.ubicacion))
        }
        prefs(context).edit().putString(CLAVE_AGENDA, json.toString()).apply()
        reprogramar(context)
    }

    /** Vuelve a programar todo desde la última agenda guardada (tras reiniciar el teléfono o cambiar ajustes). */
    fun reprogramar(context: Context) {
        cancelarProgramados(context)
        if (!activos(context)) return
        val agenda = leerAgenda(context)
        val plan = planificarRecordatorios(agenda, LocalDateTime.now(), minutosAntes(context), conVispera(context))
        val alarmas = context.getSystemService(AlarmManager::class.java) ?: return
        val zona = ZoneId.systemDefault()
        val guardado = JSONArray()
        plan.forEach { r ->
            val momento = r.disparo.atZone(zona).toInstant().toEpochMilli()
            alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, momento, intentMostrar(context, r))
            guardado.put(r.clave)
        }
        prefs(context).edit().putString(CLAVE_PLAN, guardado.toString()).apply()
    }

    /** Al cerrar sesión: nada de recordatorios de la cuenta anterior. */
    fun cancelarTodo(context: Context) {
        cancelarProgramados(context)
        prefs(context).edit().remove(CLAVE_AGENDA).remove(CLAVE_PLAN).apply()
        context.getSystemService(AlarmManager::class.java)?.cancel(intentRevisar(context))
        AvisosLocales.olvidar(context)
    }

    /**
     * Revisión cada ~1 hora (inexacta, ahorra batería): vuelve a leer la agenda y los avisos del campus para
     * notificar los nuevos aunque la app esté cerrada. Es el respaldo del push: si el servidor tiene Firebase, los
     * avisos llegan al instante y esta revisión no los repite.
     */
    fun programarRevisionPeriodica(context: Context) {
        val alarmas = context.getSystemService(AlarmManager::class.java) ?: return
        alarmas.setInexactRepeating(
            AlarmManager.RTC, System.currentTimeMillis() + AlarmManager.INTERVAL_HALF_HOUR,
            AlarmManager.INTERVAL_HOUR, intentRevisar(context)
        )
    }

    private fun cancelarProgramados(context: Context) {
        val alarmas = context.getSystemService(AlarmManager::class.java) ?: return
        val claves = try { JSONArray(prefs(context).getString(CLAVE_PLAN, "[]")) } catch (_: Exception) { JSONArray() }
        for (i in 0 until claves.length()) {
            val clave = claves.optString(i)
            val pendiente = PendingIntent.getBroadcast(
                context, clave.hashCode(), intentBase(context, clave),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendiente != null) { alarmas.cancel(pendiente); pendiente.cancel() }
        }
    }

    private fun leerAgenda(context: Context): List<ActividadParaRecordar> = try {
        val json = JSONArray(prefs(context).getString(CLAVE_AGENDA, "[]"))
        (0 until json.length()).map { i ->
            val o = json.getJSONObject(i)
            ActividadParaRecordar(o.optString("id"), o.optString("nombre"), o.optString("fecha"),
                o.optString("inicio"), o.optString("ubicacion"))
        }
    } catch (_: Exception) { emptyList() }

    // El Uri distingue cada recordatorio (Android compara acción + datos, no los extras).
    private fun intentBase(context: Context, clave: String) = Intent(context, ReceptorRecordatorio::class.java)
        .setAction(ACCION_MOSTRAR).setData(Uri.parse("vynk://recordatorio/" + Uri.encode(clave)))

    private fun intentMostrar(context: Context, r: RecordatorioPlaneado): PendingIntent = PendingIntent.getBroadcast(
        context, r.clave.hashCode(),
        intentBase(context, r.clave).putExtra(EXTRA_ID, r.actividadId).putExtra(EXTRA_TITULO, r.titulo)
            .putExtra(EXTRA_CUERPO, r.cuerpo),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun intentRevisar(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 7301, Intent(context, ReceptorRecordatorio::class.java).setAction(ACCION_REVISAR),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
