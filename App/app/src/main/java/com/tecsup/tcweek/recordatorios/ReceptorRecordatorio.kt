package com.tecsup.tcweek.recordatorios

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tecsup.tcweek.data.remote.AgendaApi
import com.tecsup.tcweek.data.remote.AvisosApi
import com.tecsup.tcweek.data.repository.SesionGuardada
import com.tecsup.tcweek.domain.AvisoActividad
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Recibe las alarmas locales:
 *  - ACCION_MOSTRAR: muestra el recordatorio de una actividad.
 *  - ACCION_REVISAR: revisión periódica de agenda y avisos del campus.
 *  - Reinicio del teléfono / actualización de la app / cambio de hora: Android borra las alarmas, se reprograman.
 */
class ReceptorRecordatorio : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            RecordatoriosLocales.ACCION_MOSTRAR -> {
                val id = intent.getStringExtra(RecordatoriosLocales.EXTRA_ID) ?: return
                NotificadorAvisos.mostrar(
                    context,
                    AvisoActividad(
                        actividadId = id,
                        titulo = intent.getStringExtra(RecordatoriosLocales.EXTRA_TITULO).orEmpty(),
                        cuerpo = intent.getStringExtra(RecordatoriosLocales.EXTRA_CUERPO).orEmpty()
                    )
                )
            }

            RecordatoriosLocales.ACCION_REVISAR -> revisar(context)

            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                if (SesionGuardada(context).leer() == null) return
                RecordatoriosLocales.reprogramar(context)
                RecordatoriosLocales.programarRevisionPeriodica(context)
            }
        }
    }

    /** Pide la agenda y los avisos en segundo plano. Android da ~10 s a un receptor: se corta a los 9. */
    private fun revisar(context: Context) {
        val token = SesionGuardada(context).leer()?.llave
        if (token.isNullOrBlank()) return
        val pendiente = goAsync()
        val app = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                withTimeoutOrNull(9_000) {
                    runCatching { AgendaApi.cargar(token) }.onSuccess { RecordatoriosLocales.sincronizarAgenda(app, it) }
                    runCatching { AvisosApi.recientes(token) }.onSuccess { AvisosLocales.notificarNuevos(app, it) }
                }
            } finally {
                pendiente.finish()
            }
        }
    }
}
