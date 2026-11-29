package com.tecsup.tcweek.data.repository

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tecsup.tcweek.data.remote.PreferenciaRecomendaciones
import com.tecsup.tcweek.data.remote.PreferenciasApi
import com.tecsup.tcweek.domain.PreferenciasCuenta
import com.tecsup.tcweek.domain.reconciliar
import com.tecsup.tcweek.ui.theme.TemaApp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * US-84 T04: aplica las preferencias de la cuenta al abrir la app y al iniciar sesión, y sube los cambios.
 *
 * Flujo:
 *  1. MainActivity llama a [iniciar] antes del primer cuadro: se pinta con la copia local (sin red, sin parpadeo).
 *  2. Al iniciar sesión llegan las preferencias del servidor ([alIniciarSesion]); al abrir con sesión guardada se
 *     piden ([sincronizar]). En los dos casos se reconcilia con la copia local (ver reglas en PreferenciasCuenta.kt).
 *  3. Cuando el estudiante cambia algo, se guarda al instante en el celular como pendiente y se sube en segundo
 *     plano. Si no hay conexión, queda pendiente y se sube en la siguiente sincronización.
 */
object PreferenciasApp {
    /** Orden del catálogo: true = por fecha. Es estado de Compose: el catálogo se redibuja si cambia. */
    var porFecha by mutableStateOf(false)
        private set

    private const val ETIQUETA = "PreferenciasApp"
    private const val MINIMO_ENTRE_SINCRONIZACIONES_MS = 30_000L

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val turno = Mutex()
    private var contexto: Context? = null
    @Volatile private var ultimaSincronizacion = 0L

    fun iniciar(context: Context) {
        contexto = context.applicationContext
        porFecha = PreferenciasLocales(context).copia().porFecha
    }

    /** El estudiante eligió un tema (lo llama TemaApp). */
    fun temaElegido(modo: ModoTema) {
        val ctx = contexto ?: return
        PreferenciasLocales(ctx).guardarTema(modo, pendiente = true)
        subirPendientes()
    }

    /** El estudiante cambió el orden del catálogo. */
    fun cambiarOrden(valor: Boolean) {
        porFecha = valor
        val ctx = contexto ?: return
        PreferenciasLocales(ctx).guardarOrden(valor, pendiente = true)
        subirPendientes()
    }

    /** T02/T04: preferencias que llegaron con el inicio de sesión. */
    fun alIniciarSesion(servidor: PreferenciasCuenta?) {
        // Ya llegaron con el inicio de sesión: no hace falta pedirlas otra vez al entrar al Inicio.
        if (servidor != null) ultimaSincronizacion = System.currentTimeMillis()
        alcance.launch { turno.withLock { aplicarYSubir(servidor) } }
    }

    /** T04: al entrar con una sesión guardada se piden al servidor (como mucho cada 30 s). */
    fun sincronizar() {
        val ahora = System.currentTimeMillis()
        if (ahora - ultimaSincronizacion < MINIMO_ENTRE_SINCRONIZACIONES_MS) return
        ultimaSincronizacion = ahora
        alcance.launch {
            val token = token() ?: return@launch
            val servidor = try {
                PreferenciasApi.obtener(token)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.i(ETIQUETA, "Sin conexión para leer preferencias; se usa la copia local: ${e.message}")
                null
            }
            turno.withLock { aplicarYSubir(servidor) }
        }
    }

    /** Al cerrar sesión. El tema y el orden se quedan en el celular; solo se olvida lo que faltaba subir. */
    fun alCerrarSesion(context: Context) {
        PreferenciasLocales(context).olvidarPendientes()
        ultimaSincronizacion = 0L
    }

    private fun subirPendientes() {
        alcance.launch { turno.withLock { aplicarYSubir(null) } }
    }

    private suspend fun aplicarYSubir(servidor: PreferenciasCuenta?) {
        val ctx = contexto ?: return
        val locales = PreferenciasLocales(ctx)
        val plan = reconciliar(locales.copia(), servidor)

        if (servidor != null) {
            // El servidor manda: se guarda como confirmado (no pendiente) salvo lo que aún hay que subir.
            locales.guardarTema(ModoTema.de(plan.tema), pendiente = plan.subirTema)
            locales.guardarOrden(plan.porFecha, pendiente = plan.subirOrden)
            PreferenciaRecomendaciones(ctx).guardar(servidor.recomendaciones)
        }
        withContext(Dispatchers.Main) {
            TemaApp.aplicarDeCuenta(ModoTema.de(plan.tema))
            porFecha = plan.porFecha
        }
        if (!plan.hayQueSubir) return

        val token = token() ?: return
        val tema = plan.tema.takeIf { plan.subirTema }
        val orden = plan.porFecha.takeIf { plan.subirOrden }
        try {
            PreferenciasApi.guardar(token, tema, orden)
            locales.confirmarSubida(tema, orden)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Queda pendiente: se reintenta al volver a abrir la app o al cambiar otra preferencia.
            Log.i(ETIQUETA, "No se pudieron subir las preferencias; quedan pendientes: ${e.message}")
        }
    }

    private fun token(): String? = contexto?.let { AuthRepository(it).currentSession()?.llave }
}
