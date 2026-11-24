package com.example.jojoaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jojoaplicacion.data.repository.MenuRepository
import com.example.jojoaplicacion.data.repository.PedidoRepository
import com.example.jojoaplicacion.data.repository.SesionRepository
import com.example.jojoaplicacion.domain.validation.ProductoValidator
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.ComandaCocina
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.FiltroComandas
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.model.RangoFecha
import com.example.jojoaplicacion.model.ResultadoOperacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import com.example.jojoaplicacion.data.repository.TipoMenuRepository
import com.example.jojoaplicacion.domain.validation.MenuValidator
import com.example.jojoaplicacion.model.Menu
import kotlinx.coroutines.flow.map
import com.example.jojoaplicacion.data.repository.ResultadoLogin

data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val mostrarClave: Boolean = false,
    val errorUsuario: String? = null,
    val errorClave: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false
)

data class FiltrosUi(
    val id: String = "",
    val rangoFecha: RangoFecha = RangoFecha.HOY,
    val fechaMillisManual: Long? = null,
    val montoMin: String = "",
    val montoMax: String = ""
)

private fun FiltrosUi.aFiltro(): FiltroComandas {
    val ahora = Calendar.getInstance()
    val (desde, hasta) = when (rangoFecha) {
        RangoFecha.TODOS -> null to null
        RangoFecha.HOY -> {
            val inicio = (ahora.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
            val fin = (inicio.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            inicio.timeInMillis to fin.timeInMillis
        }
        RangoFecha.ULTIMA_SEMANA -> {
            val inicio = (ahora.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -7); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0) }
            inicio.timeInMillis to null
        }
        RangoFecha.ULTIMO_MES -> {
            val inicio = (ahora.clone() as Calendar).apply { add(Calendar.MONTH, -1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0) }
            inicio.timeInMillis to null
        }
        RangoFecha.PERSONALIZADO -> {
            val fin = fechaMillisManual?.let { Calendar.getInstance().apply { timeInMillis = it; add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis }
            fechaMillisManual to fin
        }
    }

    return FiltroComandas(
        idComanda = id.toLongOrNull(),
        desde = desde,
        hasta = hasta,
        totalMin = montoMin.toIntOrNull(),
        totalMax = montoMax.toIntOrNull()
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class OperadorViewModel(
    private val pedidos: PedidoRepository,
    private val menu: MenuRepository,
    private val tiposMenu: TipoMenuRepository,
    private val sesion: SesionRepository
) : ViewModel() {

    val sesionActiva: StateFlow<Boolean> = sesion.activa

    private val _login = MutableStateFlow(LoginUiState())
    val login: StateFlow<LoginUiState> = _login.asStateFlow()

    fun cambiarUsuario(v: String) = _login.update { it.copy(usuario = v.take(40), errorUsuario = null, errorGeneral = null) }
    fun cambiarClave(v: String) = _login.update { it.copy(clave = v.take(60), errorClave = null, errorGeneral = null) }
    fun alternarMostrarClave() = _login.update { it.copy(mostrarClave = !it.mostrarClave) }

    fun ingresar() {
        val s = _login.value
        if (s.cargando) return
        val eu = if (s.usuario.isBlank()) "Ingresa tu usuario" else null
        val ec = if (s.clave.isBlank()) "Ingresa tu clave" else null
        if (eu != null || ec != null) {
            _login.update { it.copy(errorUsuario = eu, errorClave = ec) }
            return
        }
        _login.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            val resultado = try {
                sesion.ingresar(s.usuario, s.clave)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ResultadoLogin.Error("No se pudo iniciar sesión. Intenta de nuevo.")
            }
            when (resultado) {
                ResultadoLogin.Exito -> _login.value = LoginUiState()
                ResultadoLogin.CredencialesInvalidas ->
                    _login.update { it.copy(cargando = false, errorGeneral = "Usuario o clave incorrectos") }
                ResultadoLogin.SinConexion ->
                    _login.update { it.copy(cargando = false, errorGeneral = "No hay conexión con el servidor. Revisa tu internet.") }
                is ResultadoLogin.Error ->
                    _login.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
            }
        }
    }

    fun salir() {
        viewModelScope.launch { sesion.cerrarDefinitivo() }
    }

    // ---------- Catálogo y Cocina (RF-09 / RF-10) ----------
    val catalogo: StateFlow<List<Producto>> = menu.observarCatalogo()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cocina: StateFlow<List<ComandaCocina>> = pedidos.observarParaCocina()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    // ---------- Monitor de pedidos ----------
    private val _tab = MutableStateFlow<EstadoPedido?>(EstadoPedido.RECIBIDO) // null = Todas
    val tab: StateFlow<EstadoPedido?> = _tab.asStateFlow()

    private val _filtros = MutableStateFlow(FiltrosUi())
    val filtros: StateFlow<FiltrosUi> = _filtros.asStateFlow()

    /** Comandas del alcance elegido (fecha + ID + monto) en TODOS los estados: de aquí salen la lista y los contadores, así siempre coinciden. */
    private val base: StateFlow<List<Comanda>> = _filtros
        .map { it.aFiltro() }
        .flatMapLatest { pedidos.observarMonitor(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monitor: StateFlow<List<Comanda>> = combine(base, _tab) { lista, t ->
        if (t == null) lista else lista.filter { it.estadoPedido == t }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val conteos: StateFlow<Map<EstadoPedido, Int>> = base
        .map { lista -> lista.groupingBy { it.estadoPedido }.eachCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val totalComandas: StateFlow<Int> = base
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
    // ---------- Acciones ----------
    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes = _mensajes.receiveAsFlow()

    private val _pagoPendiente = MutableStateFlow<Long?>(null)
    val pagoPendiente: StateFlow<Long?> = _pagoPendiente.asStateFlow()

    private fun ejecutar(bloque: suspend () -> String?) {
        viewModelScope.launch {
            val texto = try {
                bloque()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.message ?: "No se pudo completar la operación"
            }
            if (texto != null) _mensajes.send(texto)
        }
    }

    fun avanzar(id: Long, desde: EstadoPedido) = ejecutar {
        when (pedidos.avanzarEstado(id, desde)) {
            ResultadoOperacion.Exito -> "Pedido #$id actualizado"
            ResultadoOperacion.BloqueadaPorEstado -> "El pedido #$id ya cambió de estado. Revisa la lista."
            ResultadoOperacion.NoExiste -> "El pedido #$id ya no existe"
        }
    }

    fun solicitarPago(id: Long) { _pagoPendiente.value = id }
    fun cancelarPago() { _pagoPendiente.value = null }

    fun confirmarPago() {
        val id = _pagoPendiente.value ?: return
        _pagoPendiente.value = null
        ejecutar {
            when (pedidos.marcarPagado(id)) {
                ResultadoOperacion.Exito -> "Pago del pedido #$id registrado"
                else -> "No se pudo registrar el pago del pedido #$id"
            }
        }
    }

    fun cambiarDisponibilidad(producto: Producto, disponible: Boolean) = ejecutar {
        menu.actualizarDisponibilidad(producto.idProducto, disponible)
        "${producto.nombre} se marcó como ${if (disponible) "disponible" else "agotado"}."
    }

    // ---------- Gestión de Menú / Inventario ----------
    fun actualizarPrecio(producto: Producto, nuevoPrecio: Int) = ejecutar {
        ProductoValidator.validarPrecio(nuevoPrecio.toString())?.let { return@ejecutar it }
        menu.actualizarPrecio(producto.idProducto, nuevoPrecio)
        "Precio de '${producto.nombre}' actualizado a $$nuevoPrecio"
    }

    fun agregarNuevoProducto(nombre: String, categoria: CategoriaProducto, precio: Int) = ejecutar {
        ProductoValidator.validarNombre(nombre)?.let { return@ejecutar it }
        ProductoValidator.validarPrecio(precio.toString())?.let { return@ejecutar it }
        menu.agregarProducto(nombre.trim(), categoria, precio)
        "Producto '${nombre.trim()}' creado con éxito"
    }

    // ---------- Tipos de menú ----------
    val menus: StateFlow<List<Menu>> = tiposMenu.observarMenus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun guardarMenu(datos: Menu) = ejecutar {
        MenuValidator.validarNombre(datos.nombre)?.let { return@ejecutar it }
        MenuValidator.validarPrecio(datos.precio.toString())?.let { return@ejecutar it }
        MenuValidator.validarAgregados(datos.minAgregados, datos.maxAgregados)?.let { return@ejecutar it }
        val esNuevo = datos.idMenu == 0L
        if (esNuevo) tiposMenu.crear(datos) else tiposMenu.actualizar(datos)
        "Menú '${datos.nombre}' ${if (esNuevo) "creado" else "actualizado"}"
    }

    fun cambiarDisponibilidadMenu(m: Menu, disponible: Boolean) = ejecutar {
        tiposMenu.actualizarDisponibilidad(m.idMenu, disponible)
        "${m.nombre} se marcó como ${if (disponible) "disponible" else "agotado"}."
    }

    fun eliminarMenu(m: Menu) = ejecutar {
        tiposMenu.eliminar(m.idMenu)
        "Menú '${m.nombre}' eliminado. Sus platos quedaron sin menú."
    }

    fun asignarMenu(plato: Producto, idMenu: Long?) = ejecutar {
        menu.asignarMenu(plato.idProducto, idMenu)
        "Menú de '${plato.nombre}' actualizado"
    }

    fun cambiarRangoFecha(rango: RangoFecha) {
        _filtros.update {
            it.copy(
                rangoFecha = rango,
                fechaMillisManual = if (rango == RangoFecha.PERSONALIZADO) it.fechaMillisManual else null
            )
        }
    }

    fun cambiarTab(nuevoTab: EstadoPedido?) {
        _tab.value = nuevoTab
    }

    fun cambiarFechaManual(fechaMillis: Long) {
        _filtros.update {
            it.copy(fechaMillisManual = fechaMillis, rangoFecha = RangoFecha.PERSONALIZADO)
        }
    }

    fun cambiarFiltroId(valor: String) {
        _filtros.update { it.copy(id = valor.filter(Char::isDigit)) }
    }

    fun cambiarMontoMin(valor: String) {
        _filtros.update { it.copy(montoMin = valor.filter(Char::isDigit)) }
    }

    fun cambiarMontoMax(valor: String) {
        _filtros.update { it.copy(montoMax = valor.filter(Char::isDigit)) }
    }

    fun limpiarFiltros() {
        // Borra los textos pero mantiene el rango de fecha actual
        _filtros.update { it.copy(id = "", montoMin = "", montoMax = "") }
    }
}