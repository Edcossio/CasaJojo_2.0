package com.example.jojoaplicacion.data.repository

import com.example.jojoaplicacion.data.local.dao.PerfilDao
import com.example.jojoaplicacion.data.local.entity.ClientePerfilEntity
import com.example.jojoaplicacion.data.mapper.toDomain
import com.example.jojoaplicacion.model.PerfilCliente

interface PerfilRepository {
    suspend fun obtener(): PerfilCliente?
    suspend fun guardar(perfil: PerfilCliente)
    suspend fun olvidar()
}

class PerfilRepositoryRoom(private val dao: PerfilDao) : PerfilRepository {

    override suspend fun obtener(): PerfilCliente? = dao.obtener()?.toDomain()

    override suspend fun guardar(perfil: PerfilCliente) =
        dao.guardar(ClientePerfilEntity(nombre = perfil.nombre, telefono = perfil.telefono))

    override suspend fun olvidar() = dao.borrar()
}
