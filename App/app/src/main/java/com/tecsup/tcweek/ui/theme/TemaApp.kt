package com.tecsup.tcweek.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tecsup.tcweek.data.repository.ModoTema
import com.tecsup.tcweek.data.repository.PreferenciasApp
import com.tecsup.tcweek.data.repository.PreferenciasLocales

/**
 * Estado global del tema. Es estado de Compose (snapshot): leerlo dentro de una pantalla la suscribe, así que al
 * cambiar de modo todo se redibuja sin reiniciar la app. Se inicia en MainActivity antes de dibujar nada, para que
 * el primer cuadro ya salga con el tema correcto (sin parpadeo).
 */
object TemaApp {
    var modo by mutableStateOf(ModoTema.CLARO)
        private set

    /** Si el teléfono está en modo oscuro. Lo actualiza MainActivity (al crear y al cambiar la configuración). */
    var sistemaOscuro by mutableStateOf(false)
        private set

    val oscuro: Boolean
        get() = when (modo) {
            ModoTema.SISTEMA -> sistemaOscuro
            ModoTema.CLARO -> false
            ModoTema.OSCURO -> true
        }

    val paleta: PaletaVynk get() = if (oscuro) PaletaOscura else PaletaClara

    /** Pinta con la copia del celular; las preferencias de la cuenta llegan después (US-84, PreferenciasApp). */
    fun iniciar(context: Context) {
        modo = PreferenciasLocales(context).tema()
        actualizarSistema(context.resources.configuration)
    }

    fun actualizarSistema(configuracion: Configuration) {
        sistemaOscuro = (configuracion.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }

    /** El estudiante eligió un modo: se ve al instante, se guarda en el celular y se sube a su cuenta. */
    fun cambiar(nuevo: ModoTema) {
        modo = nuevo
        PreferenciasApp.temaElegido(nuevo)
    }

    /** US-84: modo que viene de la cuenta (ya guardado por PreferenciasApp). No se vuelve a subir. */
    fun aplicarDeCuenta(nuevo: ModoTema) {
        modo = nuevo
    }

    /** Alterna rápido entre claro y oscuro (botón del menú lateral). */
    fun alternar() = cambiar(if (oscuro) ModoTema.CLARO else ModoTema.OSCURO)
}
