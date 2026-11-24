package com.example.jojoaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jojoaplicacion.data.repository.MenuRepository
import com.example.jojoaplicacion.data.repository.TipoMenuRepository
import com.example.jojoaplicacion.domain.validation.ArmadoValidator
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.ItemComanda
import com.example.jojoaplicacion.model.Menu
import com.example.jojoaplicacion.model.Producto
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class ArmaMenuUiState(
    val proteina: Producto? = null,
    val menu: Menu? = null,
    val agregados: List<Producto> = emptyList(),
    val ensaladas: List<Producto> = emptyList(),
    val postres: List<Producto> = emptyList(),
    val bebidas: List<Producto> = emptyList(),
    val agregadosSeleccionados: Set<Long> = emptySet(),
    val ensaladaSeleccionada: Long? = null,
    val postreSeleccionado: Long? = null,
    val bebidaSeleccionada: Long? = null,
    val observaciones: String = "",
    val intentoEnvio: Boolean = false
) {
    val maxAgregados: Int get() = menu?.maxAgregados ?: 0
    val puedeAgregarMas: Boolean get() = agregadosSeleccionados.size < maxAgregados

    private val msgAgregados: String?
        get() = menu?.let { ArmadoValidator.validarAgregados(agregadosSeleccionados.size, it.minAgregados, it.maxAgregados) }
    private val msgEnsalada: String?
        get() = if (menu?.incluyeEnsalada == true) ArmadoValidator.validarEnsalada(ensaladaSeleccionada) else null
    private val msgPostre: String?
        get() = if (menu?.incluyePostre == true) ArmadoValidator.validarPostre(postreSeleccionado) else null
    private val msgBebida: String?
        get() = if (menu?.incluyeBebida == true) ArmadoValidator.validarBebida(bebidaSeleccionada) else null

    val esValido: Boolean
        get() = menu != null && msgAgregados == null && msgEnsalada == null && msgPostre == null && msgBebida == null

    val errorAgregados: String? get() = if (intentoEnvio) msgAgregados else null
    val errorEnsalada: String? get() = if (intentoEnvio) msgEnsalada else null
    val errorPostre: String? get() = if (intentoEnvio) msgPostre else null
    val errorBebida: String? get() = if (intentoEnvio) msgBebida else null
}

class ArmaMenuViewModel(
    private val menuRepository: MenuRepository,
    private val tipoMenuRepository: TipoMenuRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(ArmaMenuUiState())
    val estado: StateFlow<ArmaMenuUiState> = _estado.asStateFlow()

    private var jobCatalogo: Job? = null

    /** Reinicia el armado para la proteína elegida y se mantiene sincronizado con stock y configuración del menú. */
    fun iniciar(idProteina: Long) {
        jobCatalogo?.cancel()
        _estado.value = ArmaMenuUiState()
        jobCatalogo = viewModelScope.launch {
            combine(menuRepository.observarCatalogo(), tipoMenuRepository.observarMenus()) { catalogo, menus ->
                catalogo to menus
            }.collect { (catalogo, menus) ->
                _estado.update { actual ->
                    fun disponible(id: Long) = catalogo.any { it.idProducto == id && it.disponible }
                    val proteina = catalogo.firstOrNull { it.idProducto == idProteina }
                    val menu = menus.firstOrNull { it.idMenu == proteina?.menuId }
                    actual.copy(
                        proteina = proteina,
                        menu = menu,
                        agregados = catalogo.filter { it.categoria == CategoriaProducto.AGREGADO },
                        ensaladas = catalogo.filter { it.categoria == CategoriaProducto.ENSALADA },
                        postres = catalogo.filter { it.categoria == CategoriaProducto.POSTRE },
                        bebidas = catalogo.filter { it.categoria == CategoriaProducto.BEBIDA },
                        // Si el operador agota algo (o baja el máximo) mientras el cliente arma, se ajusta la selección.
                        agregadosSeleccionados = actual.agregadosSeleccionados
                            .filter { disponible(it) }
                            .take(menu?.maxAgregados ?: 0)
                            .toSet(),
                        ensaladaSeleccionada = actual.ensaladaSeleccionada?.takeIf { disponible(it) },
                        postreSeleccionado = actual.postreSeleccionado?.takeIf { disponible(it) },
                        bebidaSeleccionada = actual.bebidaSeleccionada?.takeIf { disponible(it) }
                    )
                }
            }
        }
    }

    fun alternarAgregado(id: Long) {
        _estado.update { s ->
            val sel = s.agregadosSeleccionados
            when {
                id in sel -> s.copy(agregadosSeleccionados = sel - id)
                sel.size < s.maxAgregados -> s.copy(agregadosSeleccionados = sel + id)
                else -> s
            }
        }
    }

    fun seleccionarEnsalada(id: Long) { _estado.update { it.copy(ensaladaSeleccionada = id) } }
    fun seleccionarPostre(id: Long) { _estado.update { it.copy(postreSeleccionado = id) } }
    fun seleccionarBebida(id: Long) { _estado.update { it.copy(bebidaSeleccionada = id) } }

    fun cambiarObservaciones(texto: String) {
        _estado.update { it.copy(observaciones = texto.take(ArmadoValidator.MAX_OBSERVACIONES)) }
    }

    /** null = inválido (los errores quedan visibles en el estado). */
    fun construirLinea(): LineaCarrito? {
        val s = _estado.value
        val proteina = s.proteina
        val menu = s.menu
        if (proteina == null || menu == null || !proteina.disponible || !menu.disponible || !s.esValido) {
            _estado.update { it.copy(intentoEnvio = true) }
            return null
        }
        val agregados = s.agregados.filter { it.idProducto in s.agregadosSeleccionados }.map { it.nombre }
        val ensalada = s.ensaladas.firstOrNull { it.idProducto == s.ensaladaSeleccionada }?.nombre
        val postre = s.postres.firstOrNull { it.idProducto == s.postreSeleccionado }?.nombre
        val bebida = s.bebidas.firstOrNull { it.idProducto == s.bebidaSeleccionada }?.nombre
        val detalle = (agregados + listOfNotNull(
            ensalada?.let { "Ensalada $it" },
            postre?.let { "Postre $it" },
            bebida?.let { "Bebida $it" }
        )).joinToString(" + ")
        val ids = listOf(proteina.idProducto) + s.agregadosSeleccionados.toList() +
                listOfNotNull(s.ensaladaSeleccionada, s.postreSeleccionado, s.bebidaSeleccionada)
        return LineaCarrito(
            item = ItemComanda(
                titulo = proteina.nombre,
                detalle = detalle.ifBlank { null },
                precioUnitario = menu.precio, // el precio del combo sale del menú, no de la proteína
                productoIds = ids,
                menuId = menu.idMenu
            ),
            observaciones = s.observaciones.trim()
        )
    }
}