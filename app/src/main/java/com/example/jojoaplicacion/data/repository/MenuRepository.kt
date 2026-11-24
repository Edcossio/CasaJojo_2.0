package com.example.jojoaplicacion.data.repository

import androidx.room.withTransaction
import com.example.jojoaplicacion.data.local.AppDatabase
import com.example.jojoaplicacion.data.mapper.toDomain
import com.example.jojoaplicacion.data.mapper.toEntity
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.network.AsignarMenuRequestDto
import com.example.jojoaplicacion.network.CasaJojoApi
import com.example.jojoaplicacion.network.DisponibilidadRequestDto
import com.example.jojoaplicacion.network.PrecioRequestDto
import com.example.jojoaplicacion.network.ProductoRequestDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface MenuRepository {
    fun observarCatalogo(): Flow<List<Producto>>
    suspend fun actualizarDisponibilidad(idProducto: Long, disponible: Boolean)
    suspend fun actualizarPrecio(idProducto: Long, nuevoPrecio: Int)
    suspend fun agregarProducto(nombre: String, categoria: CategoriaProducto, precio: Int): Long
    suspend fun asignarMenu(idProducto: Long, idMenu: Long?)

    /** Trae menús y productos del backend y los vuelca a Room. true = OK. */
    suspend fun sincronizar(): Boolean
}

class MenuRepositoryRoom(
    private val db: AppDatabase,
    private val api: CasaJojoApi,
    private val sesion: SesionRepository
) : MenuRepository {

    private val dao = db.productoDao()
    private val menuDao = db.menuDao()

    override fun observarCatalogo(): Flow<List<Producto>> =
        dao.observarCatalogo().map { lista -> lista.map { it.toDomain() } }

    override suspend fun sincronizar(): Boolean = try {
        val menus = api.getMenus()
        val productos = api.getProductos()
        db.withTransaction {
            menuDao.insertarTodos(menus.map { it.toEntity() })
            menuDao.borrarFueraDe(menus.map { it.idMenu })
            dao.insertarTodos(productos.map { it.toEntity() })
            dao.borrarFueraDe(productos.map { it.idProducto })
        }
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false // sin red o backend caído: la app sigue con lo último que cacheó Room
    }

    // --- Operador: API primero, Room después con la versión oficial del servidor ---
    override suspend fun actualizarDisponibilidad(idProducto: Long, disponible: Boolean) {
        sesion.exigirOperador()
        val res = api.cambiarDisponibilidadProducto(idProducto, DisponibilidadRequestDto(disponible))
        dao.insertarProducto(res.toEntity())
    }

    override suspend fun actualizarPrecio(idProducto: Long, nuevoPrecio: Int) {
        sesion.exigirOperador()
        val res = api.cambiarPrecioProducto(idProducto, PrecioRequestDto(nuevoPrecio))
        dao.insertarProducto(res.toEntity())
    }

    override suspend fun agregarProducto(nombre: String, categoria: CategoriaProducto, precio: Int): Long {
        sesion.exigirOperador()
        val res = api.crearProducto(ProductoRequestDto(nombre, categoria.name, precio))
        dao.insertarProducto(res.toEntity())
        return res.idProducto
    }

    override suspend fun asignarMenu(idProducto: Long, idMenu: Long?) {
        sesion.exigirOperador()
        val res = api.asignarMenuProducto(idProducto, AsignarMenuRequestDto(idMenu))
        dao.insertarProducto(res.toEntity())
    }
}