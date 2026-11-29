package com.tecsup.tcweek.ui.results

import com.tecsup.tcweek.data.remote.mensajeAmigable

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.tcweek.data.remote.Torneo
import com.tecsup.tcweek.data.remote.TorneosApi
import com.tecsup.tcweek.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lo que dibuja la T&C ARENA: los torneos publicados, cuál se está viendo y en qué vista. */
data class TorneosUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val torneos: List<Torneo> = emptyList(),
    val elegidoId: String? = null,
    val vistaCalendario: Boolean = false
)

/**
 * MVVM de la T&C ARENA: la pantalla solo observa [estado] y avisa lo que toca el estudiante; la carga vive aquí
 * (sobrevive al girar la pantalla y se cancela sola al salir). Los torneos los administra el panel: aquí solo se leen.
 */
class TorneosViewModel(app: Application) : AndroidViewModel(app) {
    private val sesion = AuthRepository(app)

    private val _estado = MutableStateFlow(TorneosUiState())
    val estado: StateFlow<TorneosUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    /** Vuelve a pedir los torneos al servidor (al abrir y con «Actualizar» o «Reintentar»). */
    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val token = sesion.currentSession()?.llave.orEmpty()
                val torneos = TorneosApi.consultar(token)
                _estado.update { it.copy(cargando = false, torneos = torneos) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, error = mensajeAmigable(e, "No se pudieron cargar los torneos.")) }
            }
        }
    }

    fun elegir(torneoId: String) = _estado.update { it.copy(elegidoId = torneoId) }

    fun verCalendario(calendario: Boolean) = _estado.update { it.copy(vistaCalendario = calendario) }
}
