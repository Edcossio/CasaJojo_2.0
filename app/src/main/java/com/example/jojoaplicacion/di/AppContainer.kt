package com.example.jojoaplicacion.di

import android.content.Context
import com.example.jojoaplicacion.data.local.AppDatabase
import com.example.jojoaplicacion.data.repository.MenuRepository
import com.example.jojoaplicacion.data.repository.MenuRepositoryRoom
import com.example.jojoaplicacion.data.repository.PedidoRepository
import com.example.jojoaplicacion.data.repository.PedidoRepositoryRoom
import com.example.jojoaplicacion.data.repository.PerfilRepository
import com.example.jojoaplicacion.data.repository.PerfilRepositoryRoom
import com.example.jojoaplicacion.data.repository.SesionRepository
import com.example.jojoaplicacion.data.repository.TipoMenuRepository
import com.example.jojoaplicacion.data.repository.TipoMenuRepositoryRoom
import com.example.jojoaplicacion.notificaciones.NotificadorEstadoPedido
import com.example.jojoaplicacion.utils.NotificationHelper

class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val database = AppDatabase.crear(appContext)

    val sesion = SesionRepository()
    val menuRepository: MenuRepository =
        MenuRepositoryRoom(database.productoDao(), database.menuDao(), sesion)

    val tipoMenuRepository: TipoMenuRepository =
        TipoMenuRepositoryRoom(database.menuDao(), database.productoDao(), sesion)
    val perfilRepository: PerfilRepository = PerfilRepositoryRoom(database.perfilDao())
    val pedidoRepository: PedidoRepository = PedidoRepositoryRoom(database, sesion)
    val notificador = NotificadorEstadoPedido(NotificationHelper(appContext), pedidoRepository)
}