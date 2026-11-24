package com.example.jojoaplicacion.di

import android.content.Context
import com.example.jojoaplicacion.data.UserPreferencesRepository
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
import com.example.jojoaplicacion.network.CasaJojoApi
import com.example.jojoaplicacion.network.RetrofitClient
import com.example.jojoaplicacion.notificaciones.NotificadorEstadoPedido
import com.example.jojoaplicacion.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import com.example.jojoaplicacion.data.repository.DivisaRepository
import com.example.jojoaplicacion.data.repository.DivisaRepositoryRetrofit
import com.example.jojoaplicacion.network.ExternalApiService
import com.example.jojoaplicacion.network.ExternalRetrofitClient

class AppContainer(context: Context, scope: CoroutineScope) {

    private val externalApi: ExternalApiService = ExternalRetrofitClient.crear()
    val divisaRepository: DivisaRepository = DivisaRepositoryRetrofit(externalApi)
    private val appContext = context.applicationContext
    private val database = AppDatabase.crear(appContext)
    private val prefs = UserPreferencesRepository(appContext)

    private val api: CasaJojoApi = RetrofitClient.crear(
        token = { sesion.token },
        onNoAutorizado = { sesion.expirar() }
    )

    val sesion: SesionRepository by lazy { SesionRepository(api, prefs, scope) }

    val menuRepository: MenuRepository = MenuRepositoryRoom(database, api, sesion)
    val tipoMenuRepository: TipoMenuRepository =
        TipoMenuRepositoryRoom(database.menuDao(), database.productoDao(), sesion, api)
    val perfilRepository: PerfilRepository = PerfilRepositoryRoom(database.perfilDao())
    val pedidoRepository: PedidoRepository = PedidoRepositoryRoom(database, sesion, api)

    val notificador = NotificadorEstadoPedido(NotificationHelper(appContext), pedidoRepository)
}