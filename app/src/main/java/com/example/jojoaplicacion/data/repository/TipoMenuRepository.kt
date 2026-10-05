package com.example.jojoaplicacion.data.repository

import com.example.jojoaplicacion.data.local.dao.MenuDao
import com.example.jojoaplicacion.data.local.dao.ProductoDao
import com.example.jojoaplicacion.data.mapper.toDomain
import com.example.jojoaplicacion.data.mapper.toEntity
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Menu
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface TipoMenuRepository {
    fun observarMenus(): Flow<List<Menu>>
    suspend fun crear(menu: Menu): Long
    suspend fun actualizar(menu: Menu)
    suspend fun actualizarDisponibilidad(idMenu: Long, disponible: Boolean)
    suspend fun asignarProteina(idProducto: Long, idMenu: Long?)
    suspend fun eliminar(idMenu: Long)
}

class TipoMenuRepositoryRoom(
    private val menuDao: MenuDao,
    private val productoDao: ProductoDao,
    private val sesion: SesionRepository
) : TipoMenuRepository {

    override fun observarMenus(): Flow<List<Menu>> =
        menuDao.observarMenus().map { lista -> lista.map { it.toDomain() } }

    override suspend fun crear(menu: Menu): Long {
        sesion.exigirOperador()
        return menuDao.insertar(menu.copy(idMenu = 0).toEntity())
    }

    override suspend fun actualizar(menu: Menu) {
        sesion.exigirOperador()
        check(menuDao.actualizar(menu.toEntity()) == 1) { "El menú no existe" }
    }

    override suspend fun actualizarDisponibilidad(idMenu: Long, disponible: Boolean) {
        sesion.exigirOperador()
        check(menuDao.actualizarDisponibilidad(idMenu, disponible) == 1) { "El menú no existe" }
    }

    override suspend fun asignarProteina(idProducto: Long, idMenu: Long?) {
        sesion.exigirOperador()
        val producto = productoDao.obtener(idProducto) ?: error("El producto no existe")
        check(producto.categoria == CategoriaProducto.PROTEINA) { "Solo los platos principales se asocian a un menú" }
        if (idMenu != null) check(menuDao.obtener(idMenu) != null) { "El menú no existe" }
        productoDao.asignarMenu(idProducto, idMenu)
    }

    override suspend fun eliminar(idMenu: Long) {
        sesion.exigirOperador()
        check(menuDao.eliminar(idMenu)) { "El menú no existe" }
    }
}