package com.tecsup.tcweek.recordatorios

import com.tecsup.tcweek.domain.leerActividadNueva
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.tecsup.tcweek.domain.CambiosAgenda
import com.tecsup.tcweek.data.remote.PreferenciaRecomendaciones
import com.tecsup.tcweek.domain.leerAvisoActividad
import com.tecsup.tcweek.domain.leerAvisoCampus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Recibe lo que Firebase manda a este celular: recordatorios, cambios, cancelaciones, recomendaciones y cambios de token. */
class ServicioMensajes : FirebaseMessagingService() {
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Firebase cambió el token de este celular: se guarda y, si hay sesión, se avisa al backend. */
    override fun onNewToken(token: String) {
        RegistroDispositivo(this).guardarToken(token)
        alcance.launch { RegistroDispositivo(applicationContext).sincronizar() }
    }

    /** Llega con la app abierta, en segundo plano o cerrada, porque el backend envía solo «datos». */
    override fun onMessageReceived(message: RemoteMessage) {
        // Aviso publicado para todo el campus (no ligado a una actividad): se muestra al instante y se marca como
        // visto, para que la revisión periódica local no lo repita.
        leerAvisoCampus(message.data)?.let { campus ->
            NotificadorAvisos.mostrarAvisoCampus(applicationContext, campus)
            AvisosLocales.marcarVisto(applicationContext, campus.id)
            return
        }
        // Actividad recién publicada: «Nueva actividad» con su portada; tocarla abre el detalle.
        leerActividadNueva(message.data)?.let { nueva ->
            NotificadorAvisos.mostrarActividadNueva(applicationContext, nueva)
            return
        }
        val aviso = leerAvisoActividad(message.data) ?: return
        // Si apagó las recomendaciones, una que ya venía en camino tampoco se muestra.
        if (aviso.esRecomendacion && !PreferenciaRecomendaciones(applicationContext).activas()) return
        NotificadorAvisos.mostrar(applicationContext, aviso)
        // Si la app está abierta en la agenda, se vuelve a cargar (por ejemplo, para quitar la actividad cancelada).
        if (aviso.cambiaAgenda) CambiosAgenda.avisar()
    }

    override fun onDestroy() {
        alcance.cancel()
        super.onDestroy()
    }
}
