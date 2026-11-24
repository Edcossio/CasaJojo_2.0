package com.example.jojoaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jojoaplicacion.data.repository.PedidoRepository
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.ResultadoOperacion
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.jojoaplicacion.model.EstadoPedido
import kotlinx.coroutines.CancellationException
sealed interface TicketUiState {
    object Cargando : TicketUiState
    object NoEncontrada : TicketUiState
    data class Datos(val comanda: Comanda) : TicketUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class TicketViewModel(private val repository: PedidoRepository) : ViewModel() {

    private val idActual = MutableStateFlow<Long?>(null)

    /** Se actualiza solo cuando el estado de la comanda cambia en Room. */
    val estado: StateFlow<TicketUiState> = idActual
        .flatMapLatest { id ->
            if (id == null) {
                flowOf<TicketUiState>(TicketUiState.Cargando)
            } else {
                repository.observarComanda(id).map<Comanda?, TicketUiState> { c ->
                    if (c == null) TicketUiState.NoEncontrada else TicketUiState.Datos(c)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TicketUiState.Cargando)

    val historial: StateFlow<List<Comanda>> = repository.observarHistorial()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Pedido en curso para el banner del Home (LISTO solo se muestra por 2 horas). */
    val pedidoActivo: StateFlow<Comanda?> = repository.observarHistorial()
        .map { lista ->
            lista.firstOrNull { it.enCurso }
                ?: lista.firstOrNull { it.estadoPedido == EstadoPedido.LISTO }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun cargar(id: Long) {
        idActual.value = id
    }

    fun consumirMensaje() {
        _mensaje.value = null
    }

    /** RF-12: el repositorio rechaza si la comanda ya no está en RECIBIDO. */
    fun cancelar(id: Long) {
        viewModelScope.launch {
            _mensaje.value = try {
                when (repository.cancelar(id)) {
                    ResultadoOperacion.Exito -> "Pedido cancelado"
                    ResultadoOperacion.BloqueadaPorEstado -> "Tu pedido ya está en preparación y no se puede cancelar"
                    ResultadoOperacion.NoExiste -> "El pedido ya no existe"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.message ?: "No se pudo cancelar el pedido"
            }
        }
    }

    fun editarIndicaciones(comanda: Comanda, texto: String) {
        viewModelScope.launch {
            val obs = texto.trim().ifBlank { null }
            _mensaje.value = try {
                when (repository.editar(comanda.idComanda, comanda.items, obs)) {
                    ResultadoOperacion.Exito -> "Indicaciones actualizadas"
                    ResultadoOperacion.BloqueadaPorEstado -> "Tu pedido ya está en preparación y no se puede modificar"
                    ResultadoOperacion.NoExiste -> "El pedido ya no existe"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.message ?: "No se pudo guardar el cambio"
            }
        }
    }
}