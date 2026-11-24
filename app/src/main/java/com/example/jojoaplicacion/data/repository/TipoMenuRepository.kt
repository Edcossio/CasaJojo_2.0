package com.example.jojoaplicacion.data.repository

import com.example.jojoaplicacion.data.local.dao.MenuDao
import com.example.jojoaplicacion.data.local.dao.ProductoDao
import com.example.jojoaplicacion.data.mapper.toDomain
import com.example.jojoaplicacion.data.mapper.toEntity
import com.example.jojoaplicacion.model.Menu
import com.example.jojoaplicacion.network.CasaJojoApi
import com.example.jojoaplicacion.network.DisponibilidadRequestDto
import com.example.jojoaplicacion.network.MenuRequestDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface TipoMenuRepository {
    fun observarMenus(): Flow<List<Menu>>
    suspend fun crear(menu: Menu): Long
    suspend fun actualizar(menu: Menu)
    suspend fun actualizarDisponibilidad(idMenu: Long, disponible: Boolean)
    suspend fun eliminar(idMenu: Long)
}

class TipoMenuRepositoryRoom(
    private val menuDao: MenuDao,
    private val productoDao: ProductoDao,
    private val sesion: SesionRepository,
    private val api: CasaJojoApi
) : TipoMenuRepository {

    override fun observarMenus(): Flow<List<Menu>> = menuDao.observarMenus().map { lista -> lista.map { it.toDomain() } }

    override suspend fun crear(menu: Menu): Long {
        sesion.exigirOperador()
        val req = MenuRequestDto(menu.nombre, menu.precio, menu.minAgregados, menu.maxAgregados, menu.incluyeEnsalada, menu.incluyePostre, menu.incluyeBebida)
        val res = api.crearMenu(req)
        menuDao.insertar(res.toEntity())
        return res.idMenu
    }

    override suspend fun actualizar(menu: Menu) {
        sesion.exigirOperador()
        val req = MenuRequestDto(menu.nombre, menu.precio, menu.minAgregados, menu.maxAgregados, menu.incluyeEnsalada, menu.incluyePostre, menu.incluyeBebida)
        val res = api.actualizarMenu(menu.idMenu, req)
        menuDao.actualizar(res.toEntity())
    }

    override suspend fun actualizarDisponibilidad(idMenu: Long, disponible: Boolean) {
        sesion.exigirOperador()
        api.cambiarDisponibilidadMenu(idMenu, DisponibilidadRequestDto(disponible))
        menuDao.actualizarDisponibilidad(idMenu, disponible)
    }

    override suspend fun eliminar(idMenu: Long) {
        sesion.exigirOperador()
        val resp = api.eliminarMenu(idMenu)
        if (!resp.isSuccessful) {
            // 409: el menú tiene pedidos asociados (ReglaNegocioException del backend)
            error(if (resp.code() == 409) "Este menú tiene pedidos asociados. Márcalo como agotado."
            else "No se pudo eliminar el menú (${resp.code()})")
        }
        menuDao.eliminar(idMenu)
    }
}