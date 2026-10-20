package com.example.jojoaplicacion.data.repository

import androidx.room.withTransaction
import com.example.jojoaplicacion.data.local.AppDatabase
import com.example.jojoaplicacion.data.local.entity.ComandaEntity
import com.example.jojoaplicacion.data.mapper.toDomain
import com.example.jojoaplicacion.data.mapper.toEntity
import com.example.jojoaplicacion.domain.validation.ArmadoValidator
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.ComandaCocina
import com.example.jojoaplicacion.model.EstadoPago
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.FiltroComandas
import com.example.jojoaplicacion.model.ItemComanda
import com.example.jojoaplicacion.model.NuevaComanda
import com.example.jojoaplicacion.model.PedidoInvalidoException
import com.example.jojoaplicacion.model.ResultadoOperacion
import com.example.jojoaplicacion.model.paraCocina
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface PedidoRepository {
    suspend fun crear(nueva: NuevaComanda): Long
    fun observarComanda(id: Long): Flow<Comanda?>
    fun observarHistorial(): Flow<List<Comanda>>
    fun observarMonitor(filtro: FiltroComandas = FiltroComandas()): Flow<List<Comanda>>
    fun observarParaCocina(): Flow<List<ComandaCocina>>
    fun observarConteos(): Flow<Map<EstadoPedido, Int>>

    /** Solo operador. RECIBIDO -> EN_PREPARACION -> LISTO. */
    suspend fun avanzarEstado(id: Long, desde: EstadoPedido): ResultadoOperacion
    suspend fun marcarPagado(id: Long): ResultadoOperacion

    /** RF-12: solo funcionan mientras la comanda esté RECIBIDO. */
    suspend fun editar(id: Long, items: List<ItemComanda>, observaciones: String?): ResultadoOperacion
    suspend fun cancelar(id: Long): ResultadoOperacion
}

class PedidoRepositoryRoom(
    private val db: AppDatabase,
    private val sesion: SesionRepository
) : PedidoRepository {

    private val dao = db.comandaDao()
    private val productos = db.productoDao()
    private val menus = db.menuDao()

    override suspend fun crear(nueva: NuevaComanda): Long = db.withTransaction {
        // Idempotencia: mismo token = mismo pedido (doble toque, reintento, rotación).
        dao.idPorToken(nueva.token)?.let { return@withTransaction it }
        validar(nueva)
        dao.crear(
            ComandaEntity(
                token = nueva.token,
                nombreCliente = nueva.nombreCliente,
                telefonoCliente = nueva.telefonoCliente,
                horaRetiro = nueva.horaRetiro,
                metodoPago = nueva.metodoPago,
                total = nueva.total,
                observaciones = nueva.observaciones
            ),
            nueva.items.map { it.toEntity() }
        )
    }

    /** Defensa en profundidad: la UI ya valida, pero el stock y los precios pueden cambiar mientras el cliente arma el pedido. */
    /** Defensa en profundidad: la UI ya valida, pero stock, precios y composición del menú pueden cambiar mientras el cliente arma el pedido. */
    private suspend fun validar(nueva: NuevaComanda) {
        if (nueva.items.isEmpty()) throw PedidoInvalidoException("Tu pedido está vacío")
        for (item in nueva.items) {
            if (item.productoIds.isEmpty() || item.cantidad < 1) {
                throw PedidoInvalidoException("Hay un producto inválido en tu pedido")
            }
            val reales = item.productoIds.map { id ->
                productos.obtener(id) ?: throw PedidoInvalidoException("Un producto ya no existe")
            }
            reales.firstOrNull { !it.disponible }?.let {
                throw PedidoInvalidoException("${it.nombre} se agotó. Revisa tu pedido.")
            }

            val idMenu = item.menuId
            val esperado = if (idMenu == null) {
                // A la carta: cada producto a su precio individual.
                reales.sumOf { it.precio }
            } else {
                val menu = menus.obtener(idMenu)
                    ?: throw PedidoInvalidoException("El menú de ${item.titulo} ya no existe. Vuelve a armarlo.")
                val proteinas = reales.filter { it.categoria == CategoriaProducto.PROTEINA }
                if (proteinas.singleOrNull()?.menuId != menu.idMenu) {
                    throw PedidoInvalidoException("${item.titulo} ya no pertenece a ${menu.nombre}. Vuelve a armarlo.")
                }
                if (!menu.disponible) throw PedidoInvalidoException("${menu.nombre} se agotó. Revisa tu pedido.")
                val valida = ArmadoValidator.esComposicionValida(
                    menu = menu.toDomain(),
                    proteinas = proteinas.size,
                    agregados = reales.count { it.categoria == CategoriaProducto.AGREGADO },
                    ensaladas = reales.count { it.categoria == CategoriaProducto.ENSALADA },
                    postres = reales.count { it.categoria == CategoriaProducto.POSTRE },
                    bebidas = reales.count { it.categoria == CategoriaProducto.BEBIDA }
                )
                if (!valida) throw PedidoInvalidoException("La combinación de ${item.titulo} no es válida")
                menu.precio
            }
            if (esperado != item.precioUnitario) {
                throw PedidoInvalidoException("El precio de ${item.titulo} cambió. Vuelve a agregarlo.")
            }
        }
    }
    override fun observarComanda(id: Long): Flow<Comanda?> =
        dao.observarPorId(id).map { it?.toDomain() }

    override fun observarHistorial(): Flow<List<Comanda>> =
        dao.observarHistorial().map { lista -> lista.map { it.toDomain() } }

    override fun observarMonitor(filtro: FiltroComandas): Flow<List<Comanda>> =
        dao.observarMonitor(
            estado = filtro.estado?.name,
            idComanda = filtro.idComanda,
            desde = filtro.desde,
            hasta = filtro.hasta,
            totalMin = filtro.totalMin,
            totalMax = filtro.totalMax
        ).map { lista -> lista.map { it.toDomain() } }

    override fun observarParaCocina(): Flow<List<ComandaCocina>> =
        dao.observarPorEstados(listOf(EstadoPedido.RECIBIDO.name, EstadoPedido.EN_PREPARACION.name))
            .map { lista -> lista.map { it.toDomain().paraCocina() } }

    override fun observarConteos(): Flow<Map<EstadoPedido, Int>> =
        dao.observarConteos().map { filas -> filas.associate { EstadoPedido.valueOf(it.estado) to it.cantidad } }

    override suspend fun avanzarEstado(id: Long, desde: EstadoPedido): ResultadoOperacion {
        sesion.exigirOperador()
        val siguiente = when (desde) {
            EstadoPedido.RECIBIDO -> EstadoPedido.EN_PREPARACION
            EstadoPedido.EN_PREPARACION -> EstadoPedido.LISTO
            EstadoPedido.LISTO -> return ResultadoOperacion.BloqueadaPorEstado
        }
        // El WHERE exige que siga en `desde`: un doble toque no puede saltarse un estado.
        if (dao.avanzarEstado(id, desde.name, siguiente.name) > 0) return ResultadoOperacion.Exito
        return motivoDeRechazo(id)
    }

    override suspend fun marcarPagado(id: Long): ResultadoOperacion {
        sesion.exigirOperador()
        return if (dao.actualizarEstadoPago(id, EstadoPago.PAGADO.name) > 0) {
            ResultadoOperacion.Exito
        } else {
            ResultadoOperacion.NoExiste
        }
    }

    override suspend fun editar(
        id: Long,
        items: List<ItemComanda>,
        observaciones: String?
    ): ResultadoOperacion {
        val total = items.sumOf { it.subtotal }
        if (dao.reemplazarSiRecibido(id, items.map { it.toEntity(id) }, total, observaciones)) {
            return ResultadoOperacion.Exito
        }
        return motivoDeRechazo(id)
    }

    override suspend fun cancelar(id: Long): ResultadoOperacion {
        if (dao.cancelarSiRecibido(id) > 0) return ResultadoOperacion.Exito
        return motivoDeRechazo(id)
    }

    private suspend fun motivoDeRechazo(id: Long): ResultadoOperacion =
        if (dao.obtenerEstado(id) == null) ResultadoOperacion.NoExiste else ResultadoOperacion.BloqueadaPorEstado
}