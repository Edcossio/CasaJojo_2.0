package com.example.jojoaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jojoaplicacion.data.repository.DivisaRepository
import com.example.jojoaplicacion.data.repository.PedidoRepository
import com.example.jojoaplicacion.data.repository.PerfilRepository
import com.example.jojoaplicacion.domain.validation.CheckoutValidator
import com.example.jojoaplicacion.model.ItemComanda
import com.example.jojoaplicacion.model.MetodoPago
import com.example.jojoaplicacion.model.NuevaComanda
import com.example.jojoaplicacion.model.PerfilCliente
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlinx.coroutines.CancellationException
import com.example.jojoaplicacion.model.PedidoInvalidoException


enum class CampoCheckout { NOMBRE, TELEFONO, HORA }

data class CheckoutUiState(
    val nombre: String = "",
    val telefono: String = "",
    val horaRetiro: String = "",
    val metodoPago: MetodoPago = MetodoPago.EFECTIVO,
    val recordarDatos: Boolean = false,
    val datosPrecargados: Boolean = false,
    val errores: Map<CampoCheckout, String> = emptyMap(),
    val enviando: Boolean = false,
    val errorGeneral: String? = null,
    val comandaCreadaId: Long? = null,
    val tasaUsd: Double? = null
)

class CheckoutViewModel(
    private val perfilRepository: PerfilRepository,
    private val pedidoRepository: PedidoRepository,
    private val divisaRepository: DivisaRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(CheckoutUiState())
    val estado: StateFlow<CheckoutUiState> = _estado.asStateFlow()
    private var token = UUID.randomUUID().toString()

    init {
<<<<<<< HEAD
        //autocompletado desde Room.
=======
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
        viewModelScope.launch {
            perfilRepository.obtener()?.let { p ->
                _estado.update {
                    it.copy(nombre = p.nombre, telefono = p.telefono, recordarDatos = true, datosPrecargados = true)
                }
            }
        }
        viewModelScope.launch {
            val tasa = divisaRepository.obtenerTasaUsd()
            _estado.update { it.copy(tasaUsd = tasa) }
        }
    }

    private fun Map<CampoCheckout, String>.revalidar(campo: CampoCheckout, error: String?): Map<CampoCheckout, String> =
        if (campo !in this) this else if (error == null) this - campo else this + (campo to error)

    fun cambiarNombre(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.revalidar(CampoCheckout.NOMBRE, CheckoutValidator.validarNombre(valor))) }
    }

    fun cambiarTelefono(valor: String) {
        _estado.update { it.copy(telefono = valor, errores = it.errores.revalidar(CampoCheckout.TELEFONO, CheckoutValidator.validarTelefono(valor))) }
    }

    fun seleccionarHora(hora: String) {
        _estado.update { it.copy(horaRetiro = hora, errores = it.errores.revalidar(CampoCheckout.HORA, CheckoutValidator.validarHora(hora))) }
    }

    fun cambiarMetodoPago(metodo: MetodoPago) {
        _estado.update { it.copy(metodoPago = metodo) }
    }

    fun cambiarRecordar(valor: Boolean) {
        _estado.update { it.copy(recordarDatos = valor) }
    }

    fun usarOtrosDatos() {
        _estado.update { it.copy(nombre = "", telefono = "", recordarDatos = false, datosPrecargados = false, errores = emptyMap()) }
    }

    fun confirmar(items: List<ItemComanda>, observaciones: String?) {
        val s = _estado.value
        if (s.enviando) return
        if (items.isEmpty()) {
            _estado.update { it.copy(errorGeneral = "Tu pedido está vacío") }
            return
        }
        val errores = buildMap<CampoCheckout, String> {
            CheckoutValidator.validarNombre(s.nombre)?.let { put(CampoCheckout.NOMBRE, it) }
            CheckoutValidator.validarTelefono(s.telefono)?.let { put(CampoCheckout.TELEFONO, it) }
            CheckoutValidator.validarHora(s.horaRetiro)?.let { put(CampoCheckout.HORA, it) }
        }
        if (errores.isNotEmpty()) {
            _estado.update { it.copy(errores = errores, errorGeneral = null) }
            return
        }

        _estado.update { it.copy(enviando = true, errores = emptyMap(), errorGeneral = null) }
        viewModelScope.launch {
            try {
                if (s.recordarDatos) {
                    perfilRepository.guardar(PerfilCliente(s.nombre.trim(), s.telefono.trim()))
                } else {
                    perfilRepository.olvidar()
                }
                val id = pedidoRepository.crear(
                    NuevaComanda(
                        nombreCliente = s.nombre.trim(),
                        telefonoCliente = s.telefono.trim(),
                        horaRetiro = s.horaRetiro,
                        metodoPago = s.metodoPago,
                        observaciones = observaciones,
                        items = items,
                        token = token
                    )
                )
                _estado.update { it.copy(enviando = false, comandaCreadaId = id) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: PedidoInvalidoException) {
                _estado.update { it.copy(enviando = false, errorGeneral = e.message) }
            } catch (e: Exception) {
                _estado.update { it.copy(enviando = false, errorGeneral = "No se pudo guardar el pedido. Intenta de nuevo.") }
            }
        }
    }

    /** Se llama al navegar al ticket: limpia el formulario (y los datos si no pidió recordarlos). */
    fun pedidoNavegado() {
        token = UUID.randomUUID().toString()
        _estado.update { s ->
            CheckoutUiState(
                nombre = if (s.recordarDatos) s.nombre else "",
                telefono = if (s.recordarDatos) s.telefono else "",
                recordarDatos = s.recordarDatos,
                datosPrecargados = s.recordarDatos
            )
        }
    }
}