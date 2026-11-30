package com.tecsup.tcweek.recordatorios

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.tecsup.tcweek.MainActivity
import com.tecsup.tcweek.R
import com.tecsup.tcweek.domain.AvisoActividad
import com.tecsup.tcweek.domain.ActividadNuevaPush
import com.tecsup.tcweek.data.remote.AvisoCampus
import com.tecsup.tcweek.domain.idNotificacionAviso

/**
 * Muestra en la barra de notificaciones los recordatorios, cambios, cancelaciones y recomendaciones.
 * Al tocarlos abre la actividad; en una cancelación abre la agenda.
 */
object NotificadorAvisos {
    private const val CANAL = "recordatorios_actividad"
    private const val CANAL_HORARIO = "cambios_horario"
    private const val CANAL_UBICACION = "cambios_ubicacion"
    private const val CANAL_CANCELACION = "cancelaciones"
    private const val CANAL_RECOMENDACION = "recomendaciones"
    // «_v2»: la importancia de un canal no se puede subir después de creado; con un id nuevo, los avisos del campus
    // aparecen como ventana emergente (heads-up) también en celulares que ya tenían la app.
    private const val CANAL_AVISOS_CAMPUS = "avisos_campus_v2"
    private const val CANAL_AVISOS_CAMPUS_ANTERIOR = "avisos_campus"

    /** Datos que viajan en el Intent de la notificación hacia MainActivity. */
    const val EXTRA_ACTIVIDAD_ID = "com.tecsup.tcweek.ACTIVIDAD_ID"
    const val EXTRA_NOTA = "com.tecsup.tcweek.NOTA_AVISO"
    const val EXTRA_ABRIR_AGENDA = "com.tecsup.tcweek.ABRIR_AGENDA"
    const val EXTRA_AVISO_ID = "com.tecsup.tcweek.AVISO_CAMPUS_ID"
    const val EXTRA_AVISO_TITULO = "com.tecsup.tcweek.AVISO_CAMPUS_TITULO"
    const val EXTRA_AVISO_MENSAJE = "com.tecsup.tcweek.AVISO_CAMPUS_MENSAJE"
    const val EXTRA_AVISO_PORTADA = "com.tecsup.tcweek.AVISO_CAMPUS_PORTADA"

    /** Las notificaciones de Android 13+ necesitan el permiso POST_NOTIFICATIONS, que se pide en MainActivity. */
    fun puedeNotificar(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** Devuelve false si no se pudo mostrar (permiso negado o notificaciones apagadas). */
    fun mostrar(context: Context, aviso: AvisoActividad): Boolean {
        if (!puedeNotificar(context)) return false
        crearCanal(context)
        val numero = idNotificacionAviso(aviso.actividadId, aviso.tipo)
        val abrir = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTIVIDAD_ID, aviso.actividadId)
            if (aviso.nota.isNotEmpty()) putExtra(EXTRA_NOTA, aviso.nota)
            if (aviso.abreAgenda) putExtra(EXTRA_ABRIR_AGENDA, true)
        }
        // El código de la petición cambia por actividad: dos recordatorios no deben compartir el mismo Intent.
        val alTocar = PendingIntent.getActivity(
            context, numero, abrir, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Cambio de horario o de lugar: el valor anterior y el nuevo, cada uno en su línea.
        val estilo = if (aviso.esCambio) NotificationCompat.InboxStyle()
            .addLine("Antes: ${aviso.anterior}")
            .addLine("Ahora: ${aviso.nuevo}")
            .setBigContentTitle(aviso.titulo)
        else NotificationCompat.BigTextStyle().bigText(aviso.cuerpo)
        val canal = when {
            aviso.esCambioHorario -> CANAL_HORARIO
            aviso.esCambioUbicacion -> CANAL_UBICACION
            aviso.esCancelacion -> CANAL_CANCELACION
            aviso.esRecomendacion -> CANAL_RECOMENDACION
            else -> CANAL
        }
        val notificacion = NotificationCompat.Builder(context, canal)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(0xFF0B2A5B.toInt())
            .setContentTitle(aviso.titulo)
            .setContentText(if (aviso.esCambio) "Ahora: ${aviso.nuevo}" else aviso.cuerpo)
            .setStyle(estilo)
            .setCategory(when {
                aviso.esRecomendacion -> NotificationCompat.CATEGORY_RECOMMENDATION
                aviso.esCambio || aviso.esCancelacion -> NotificationCompat.CATEGORY_EVENT
                else -> NotificationCompat.CATEGORY_REMINDER
            })
            // Una recomendación no es urgente: no interrumpe como una cancelación o un cambio.
            .setPriority(if (aviso.esRecomendacion) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(alTocar)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(numero, notificacion)
            true
        } catch (e: SecurityException) {
            false // el permiso se retiró justo ahora
        }
    }

    /**
     * Aviso publicado por Tecsup (no ligado a una actividad). Se puede desplegar para leerlo completo y, al tocarlo
     * (o «Ver aviso»), la app se abre directamente en ese aviso.
     */
    fun mostrarAvisoCampus(context: Context, aviso: AvisoCampus): Boolean {
        if (!puedeNotificar(context)) return false
        crearCanal(context)
        val numero = ("campus-" + aviso.id).hashCode()
        val titulo = aviso.titulo.ifBlank { "Nuevo aviso de Tecsup" }
        val abrir = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_AVISO_ID, aviso.id)
            putExtra(EXTRA_AVISO_TITULO, titulo)
            putExtra(EXTRA_AVISO_MENSAJE, aviso.mensaje)
            putExtra(EXTRA_AVISO_PORTADA, aviso.portadaUrl)
        }
        val alTocar = PendingIntent.getActivity(context, numero, abrir, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        // Desplegada: con portada, la imagen grande; sin portada, el mensaje completo. Siempre con la firma.
        val foto = descargarImagen(aviso.portadaUrl)
        val estilo: NotificationCompat.Style = if (foto != null) NotificationCompat.BigPictureStyle()
            .bigPicture(foto).setBigContentTitle(titulo).setSummaryText(aviso.mensaje)
        else NotificationCompat.BigTextStyle().setBigContentTitle(titulo).bigText(aviso.mensaje).setSummaryText("T&C Week · Tecsup")
        val logo = logoApp(context)
        val notificacion = NotificationCompat.Builder(context, CANAL_AVISOS_CAMPUS)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(0xFF1557D0.toInt())
            .apply { if (logo != null) setLargeIcon(logo) }
            .setSubText("Aviso de Tecsup")
            .setContentTitle(titulo)
            .setContentText(aviso.mensaje)
            .setStyle(estilo)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setShowWhen(true)
            .setAutoCancel(true)
            .setContentIntent(alTocar)
            .addAction(0, "Ver aviso", alTocar)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(numero, notificacion)
            true
        } catch (e: SecurityException) {
            false
        }
    }

    /**
     * Actividad recién publicada por administración: «Nueva actividad · Categoría», el nombre, cuándo y dónde, y su
     * portada al desplegar. Tocarla (o «Ver e inscribirme») abre el detalle de la actividad.
     */
    fun mostrarActividadNueva(context: Context, act: ActividadNuevaPush): Boolean {
        if (!puedeNotificar(context)) return false
        crearCanal(context)
        val numero = ("nueva-" + act.id).hashCode()
        val abrir = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTIVIDAD_ID, act.id)
        }
        val alTocar = PendingIntent.getActivity(context, numero, abrir, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val foto = descargarImagen(act.imagenUrl)
        val estilo: NotificationCompat.Style = if (foto != null) NotificationCompat.BigPictureStyle()
            .bigPicture(foto).setBigContentTitle(act.titulo).setSummaryText(act.cuerpo)
        else NotificationCompat.BigTextStyle().setBigContentTitle(act.titulo).bigText(act.cuerpo)
        val notificacion = NotificationCompat.Builder(context, CANAL_AVISOS_CAMPUS)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(0xFF1557D0.toInt())
            .apply { logoApp(context)?.let { setLargeIcon(it) } }
            .setSubText(if (act.categoria.isBlank()) "Nueva actividad" else "Nueva actividad · ${act.categoria}")
            .setContentTitle(act.titulo)
            .setContentText(act.cuerpo)
            .setStyle(estilo)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setShowWhen(true)
            .setAutoCancel(true)
            .setContentIntent(alTocar)
            .addAction(0, "Ver e inscribirme", alTocar)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(numero, notificacion)
            true
        } catch (e: SecurityException) {
            false
        }
    }

    /** Logo de la app (ícono redondo) para el círculo de la notificación. */
    private fun logoApp(context: Context) =
        runCatching { BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher_round) }.getOrNull()

    /**
     * Descarga la portada para mostrarla en grande al desplegar. Se llama desde el servicio de Firebase (en segundo
     * plano), con tiempo límite corto: si tarda o falla, la notificación sale igual, solo con texto.
     */
    private fun descargarImagen(url: String): android.graphics.Bitmap? {
        if (!url.startsWith("http")) return null
        return runCatching {
            val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 4_000
            conn.readTimeout = 6_000
            try {
                val bytes = conn.inputStream.use { it.readBytes() }
                val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, limites)
                // Se reduce a ~1000 px de ancho para no gastar memoria.
                var escala = 1
                while (limites.outWidth / (escala * 2) >= 1000) escala *= 2
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = escala })
            } finally { conn.disconnect() }
        }.getOrNull()
    }

    /** Android 8+: toda notificación pertenece a un canal; el estudiante puede ajustarlo en Ajustes. */
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val canal = NotificationChannel(CANAL, "Recordatorios de actividades", NotificationManager.IMPORTANCE_HIGH)
        canal.description = "Te avisa antes de que empiece una actividad en la que te inscribiste."
        val horario = NotificationChannel(CANAL_HORARIO, "Cambios de horario", NotificationManager.IMPORTANCE_HIGH)
        horario.description = "Te avisa cuando cambia la fecha u hora de una actividad en la que te inscribiste."
        val ubicacion = NotificationChannel(CANAL_UBICACION, "Cambios de ubicación", NotificationManager.IMPORTANCE_HIGH)
        ubicacion.description = "Te avisa cuando cambia el lugar de una actividad en la que te inscribiste."
        val cancelacion = NotificationChannel(CANAL_CANCELACION, "Actividades canceladas", NotificationManager.IMPORTANCE_HIGH)
        cancelacion.description = "Te avisa cuando se cancela una actividad en la que te inscribiste."
        val recomendacion = NotificationChannel(CANAL_RECOMENDACION, "Recomendaciones", NotificationManager.IMPORTANCE_DEFAULT)
        recomendacion.description = "Actividades disponibles que te pueden interesar (como máximo una al día)."
        val campus = NotificationChannel(CANAL_AVISOS_CAMPUS, "Avisos de Tecsup", NotificationManager.IMPORTANCE_HIGH)
        campus.description = "Anuncios publicados para todo el campus: aparecen al instante en la pantalla."
        val gestor = context.getSystemService(NotificationManager::class.java)
        gestor.createNotificationChannels(listOf(canal, horario, ubicacion, cancelacion, recomendacion, campus))
        // El canal anterior (importancia normal) ya no se usa: se quita para que no quede repetido en Ajustes.
        gestor.deleteNotificationChannel(CANAL_AVISOS_CAMPUS_ANTERIOR)
    }
}
