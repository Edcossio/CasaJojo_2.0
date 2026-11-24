package com.example.jojoaplicacion.data.repository

import androidx.room.withTransaction
import com.example.jojoaplicacion.data.local.AppDatabase
import com.example.jojoaplicacion.data.mapper.toDomain
import com.example.jojoaplicacion.data.mapper.toEntity
import com.example.jojoaplicacion.domain.validation.ArmadoValidator
import com.example.jojoaplicacion.model.*
import com.example.jojoaplicacion.network.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

interface PedidoRepository {
    suspend fun crear(nueva: NuevaComanda): Long
    fun observarComanda(id: Long): Flow<Comanda?>
    fun observarHistorial(): Flow<List<Comanda>>
    fun observarMonitor(filtro: FiltroComandas = FiltroComandas()): Flow<List<Comanda>>
    fun observarParaCocina(): Flow<List<ComandaCocina>>

    suspend fun avanzarEstado(id: Long, desde: EstadoPedido): ResultadoOperacion
    suspend fun marcarPagado(id: Long): ResultadoOperacion

<<<<<<< HEAD
    /** solo funcionan mientras la comanda esté RECIBIDO. */
=======
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
    suspend fun editar(id: Long, items: List<ItemComanda>, observaciones: String?): ResultadoOperacion
    suspend fun cancelar(id: Long): ResultadoOperacion

    /** Una pasada: refresca en Room el estado de los pedidos activos del cliente (RF-11). */
    suspend fun sincronizarActivos()
}

class PedidoRepositoryRoom(
    private val db: AppDatabase,
    private val sesion: SesionRepository,
    private val api: CasaJojoApi
) : PedidoRepository {

    private val dao = db.comandaDao()
    private val productos = db.productoDao()
    private val menus = db.menuDao()

    /** 409 = estado no permite la acción, 404 = no existe; null = error que se muestra con su mensaje. */
    private fun HttpException.aResultado(): ResultadoOperacion? = when (code()) {
        409 -> ResultadoOperacion.BloqueadaPorEstado
        404 -> ResultadoOperacion.NoExiste
        else -> null
    }

    override suspend fun crear(nueva: NuevaComanda): Long {
        validar(nueva)

        val request = ComandaRequestDto(
            token = nueva.token,
            nombreCliente = nueva.nombreCliente,
            telefonoCliente = nueva.telefonoCliente,
            horaRetiro = nueva.horaRetiro,
            metodoPago = nueva.metodoPago.name,
            observaciones = nueva.observaciones,
            items = nueva.items.map { item ->
                ItemPedidoDto(item.titulo, item.detalle, item.cantidad, item.precioUnitario, item.productoIds, item.menuId)
            }
        )

        // Solo la llamada HTTP se mapea a mensaje; si Room falla después, reintentar es seguro (token idempotente).
        val response = try {
            api.crearComanda(request)
        } catch (e: HttpException) {
            throw PedidoInvalidoException(e.mensajeApi())
        } catch (e: IOException) {
            throw PedidoInvalidoException("No hay conexión con el servidor. Revisa tu internet.")
        }

        return db.withTransaction {
            val idExistente = dao.idPorToken(nueva.token)
            if (idExistente != null) return@withTransaction idExistente
            dao.crear(
                com.example.jojoaplicacion.data.local.entity.ComandaEntity(
                    idComanda = response.idComanda, token = nueva.token, nombreCliente = response.nombreCliente,
                    telefonoCliente = response.telefonoCliente, horaRetiro = response.horaRetiro,
                    metodoPago = MetodoPago.valueOf(response.metodoPago), estadoPedido = EstadoPedido.valueOf(response.estadoPedido),
                    estadoPago = EstadoPago.valueOf(response.estadoPago), total = response.total,
                    observaciones = response.observaciones, creadaEn = response.creadaEn, actualizadaEn = response.actualizadaEn
                ),
                response.items.map { dto ->
                    com.example.jojoaplicacion.data.local.entity.ComandaItemEntity(
                        comandaId = response.idComanda, titulo = dto.titulo, detalle = dto.detalle,
                        cantidad = dto.cantidad, precioUnitario = dto.precioUnitario,
                        productoIds = dto.productoIds.joinToString(","), menuId = dto.menuId
                    )
                }
            )
            response.idComanda
        }
    }

<<<<<<< HEAD
    /**la UI ya valida, pero el stock y los precios pueden cambiar mientras el cliente arma el pedido. */

=======
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
    private suspend fun validar(nueva: NuevaComanda) {
        if (nueva.items.isEmpty()) throw PedidoInvalidoException("Tu pedido está vacío")
        for (item in nueva.items) {
            if (item.productoIds.isEmpty() || item.cantidad < 1) throw PedidoInvalidoException("Hay un producto inválido en tu pedido")
            val reales = item.productoIds.map { id -> productos.obtener(id) ?: throw PedidoInvalidoException("Un producto ya no existe") }
            reales.firstOrNull { !it.disponible }?.let { throw PedidoInvalidoException("${it.nombre} se agotó. Revisa tu pedido.") }
            val idMenu = item.menuId
            val esperado = if (idMenu == null) reales.sumOf { it.precio } else {
                val menu = menus.obtener(idMenu) ?: throw PedidoInvalidoException("El menú de ${item.titulo} ya no existe. Vuelve a armarlo.")
                val proteinas = reales.filter { it.categoria == CategoriaProducto.PROTEINA }
                if (proteinas.singleOrNull()?.menuId != menu.idMenu) throw PedidoInvalidoException("${item.titulo} ya no pertenece a ${menu.nombre}. Vuelve a armarlo.")
                if (!menu.disponible) throw PedidoInvalidoException("${menu.nombre} se agotó. Revisa tu pedido.")
                val valida = ArmadoValidator.esComposicionValida(menu.toDomain(), proteinas.size, reales.count { it.categoria == CategoriaProducto.AGREGADO }, reales.count { it.categoria == CategoriaProducto.ENSALADA }, reales.count { it.categoria == CategoriaProducto.POSTRE }, reales.count { it.categoria == CategoriaProducto.BEBIDA })
                if (!valida) throw PedidoInvalidoException("La combinación de ${item.titulo} no es válida")
                menu.precio
            }
            if (esperado != item.precioUnitario) throw PedidoInvalidoException("El precio de ${item.titulo} cambió. Vuelve a agregarlo.")
        }
    }

    override fun observarComanda(id: Long): Flow<Comanda?> = dao.observarPorId(id).map { it?.toDomain() }
    override fun observarHistorial(): Flow<List<Comanda>> = dao.observarHistorial().map { lista -> lista.map { it.toDomain() } }

    // --- OPERADOR (polling de la API) ---
    override fun observarMonitor(filtro: FiltroComandas): Flow<List<Comanda>> = flow {
        while (true) {
            try {
                val remotas = api.getMonitor(estado = filtro.estado?.name).map { it.toDomain() }
                val filtradas = remotas.filter {
                    (filtro.idComanda == null || it.idComanda == filtro.idComanda) &&
                            (filtro.totalMin == null || it.total >= filtro.totalMin) &&
                            (filtro.totalMax == null || it.total <= filtro.totalMax) &&
                            (filtro.desde == null || it.creadaEn >= filtro.desde) &&
                            (filtro.hasta == null || it.creadaEn < filtro.hasta)
                }.sortedWith(compareBy({ it.horaRetiro }, { it.idComanda }))
                emit(filtradas)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // sin red / 401: se mantiene la última lista; el 401 lo maneja el AuthInterceptor
            }
            delay(5000)
        }
    }

    override fun observarParaCocina(): Flow<List<ComandaCocina>> = flow {
        while (true) {
            try {
                val remotas = api.getComandasCocina().map { dto ->
                    ComandaCocina(
                        dto.idComanda, dto.nombreCliente, dto.horaRetiro,
                        EstadoPedido.valueOf(dto.estadoPedido), dto.indicaciones,
                        dto.items.map { ItemCocina(it.titulo, it.detalle, it.cantidad) }
                    )
                }
                emit(remotas)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
            }
            delay(5000)
        }
    }

    override suspend fun avanzarEstado(id: Long, desde: EstadoPedido): ResultadoOperacion {
        sesion.exigirOperador()
        return try {
            api.actualizarEstadoComanda(id, AvanzarEstadoRequestDto(desde.name))
            ResultadoOperacion.Exito
        } catch (e: HttpException) {
            e.aResultado() ?: throw PedidoInvalidoException(e.mensajeApi())
        } catch (e: IOException) {
            throw PedidoInvalidoException("No hay conexión con el servidor. Revisa tu internet.")
        }
    }

    override suspend fun marcarPagado(id: Long): ResultadoOperacion {
        sesion.exigirOperador()
        return try {
            api.actualizarEstadoPago(id)
            ResultadoOperacion.Exito
        } catch (e: HttpException) {
            e.aResultado() ?: throw PedidoInvalidoException(e.mensajeApi())
        } catch (e: IOException) {
            throw PedidoInvalidoException("No hay conexión con el servidor. Revisa tu internet.")
        }
    }

    // --- CLIENTE (mutaciones por token) ---
    override suspend fun editar(id: Long, items: List<ItemComanda>, observaciones: String?): ResultadoOperacion {
        val token = dao.obtenerToken(id) ?: return ResultadoOperacion.NoExiste
        return try {
            val remota = api.editarObservaciones(token, EditarObservacionesRequestDto(observaciones))
            dao.reemplazarSiRecibido(id, items.map { it.toEntity(id) }, remota.total, observaciones)
            ResultadoOperacion.Exito
        } catch (e: HttpException) {
            e.aResultado() ?: throw PedidoInvalidoException(e.mensajeApi())
        } catch (e: IOException) {
            throw PedidoInvalidoException("No hay conexión con el servidor. Revisa tu internet.")
        }
    }

    override suspend fun cancelar(id: Long): ResultadoOperacion {
        val token = dao.obtenerToken(id) ?: return ResultadoOperacion.NoExiste
        val resp = try {
            api.cancelarPedido(token)
        } catch (e: IOException) {
            throw PedidoInvalidoException("No hay conexión con el servidor. Revisa tu internet.")
        }
        return when {
            resp.isSuccessful -> {
                dao.cancelarSiRecibido(id)
                ResultadoOperacion.Exito
            }
            resp.code() == 409 -> ResultadoOperacion.BloqueadaPorEstado
            resp.code() == 404 -> ResultadoOperacion.NoExiste
            else -> throw PedidoInvalidoException(extraerMensajeApi(resp.errorBody(), resp.code()))
        }
    }

    override suspend fun sincronizarActivos() {
        for (local in dao.obtenerActivosList()) {
            try {
                val remota = api.obtenerComandaPorToken(local.token)
                if (local.estadoPedido.name != remota.estadoPedido ||
                    local.estadoPago.name != remota.estadoPago ||
                    local.actualizadaEn != remota.actualizadaEn
                ) {
                    dao.sincronizar(local.idComanda, remota.estadoPedido, remota.estadoPago, remota.actualizadaEn)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                if (e.code() == 404) dao.eliminar(local.idComanda) // borrado en el servidor: deja de pollear
            } catch (e: Exception) {
                // sin red: un pedido que falla no frena a los demás
            }
        }
    }
}