package com.example.jojoaplicacion.data.repository

import com.example.jojoaplicacion.data.local.CatalogoSemilla
import com.example.jojoaplicacion.data.local.dao.ProductoDao
import com.example.jojoaplicacion.data.local.entity.ProductoEntity
import com.example.jojoaplicacion.data.mapper.toDomain
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Producto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.jojoaplicacion.data.local.dao.MenuDao

interface MenuRepository {
    fun observarCatalogo(): Flow<List<Producto>>
    suspend fun actualizarDisponibilidad(idProducto: Long, disponible: Boolean)
    suspend fun actualizarPrecio(idProducto: Long, nuevoPrecio: Int)
    suspend fun agregarProducto(nombre: String, categoria: CategoriaProducto, precio: Int): Long
    suspend fun asegurarCatalogoInicial()
}

class MenuRepositoryRoom(
    private val dao: ProductoDao,
    private val menuDao: MenuDao,
    private val sesion: SesionRepository
) : MenuRepository {

    override fun observarCatalogo(): Flow<List<Producto>> =
        dao.observarCatalogo().map { lista -> lista.map { it.toDomain() } }

    override suspend fun actualizarDisponibilidad(idProducto: Long, disponible: Boolean) {
        sesion.exigirOperador()
        check(dao.actualizarDisponibilidad(idProducto, disponible) == 1) { "El producto no existe" }
    }

    override suspend fun actualizarPrecio(idProducto: Long, nuevoPrecio: Int) {
        sesion.exigirOperador()
        check(dao.actualizarPrecio(idProducto, nuevoPrecio) == 1) { "El producto no existe" }
    }

    override suspend fun agregarProducto(nombre: String, categoria: CategoriaProducto, precio: Int): Long {
        sesion.exigirOperador()
        val nuevoId = System.currentTimeMillis()
        dao.insertarProducto(
            ProductoEntity(
                idProducto = nuevoId,
                nombre = nombre,
                categoria = categoria,
                precio = precio,
                disponible = true
            )
        )
        return nuevoId
    }

    override suspend fun asegurarCatalogoInicial() {
        if (dao.contar() == 0) {
            menuDao.insertarTodos(CatalogoSemilla.menus) // primero los menús: los productos los referencian
            dao.insertarTodos(CatalogoSemilla.productos)
        }
    }
}