package com.example.jojoaplicacion

import android.app.Application
import com.example.jojoaplicacion.di.AppContainer

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class JojoApplication : Application() {

    lateinit var container: AppContainer
        private set

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this, applicationScope)
        applicationScope.launch {
            container.sesion.restaurar()
            while (true) {                       // catálogo fresco para el cliente (stock/precios)
                container.menuRepository.sincronizar()
                delay(30_000)
            }
        }
        applicationScope.launch {
            while (true) {                       // estados de pedidos activos → notificaciones
                container.pedidoRepository.sincronizarActivos()
                delay(10_000)
            }
        }
        container.notificador.iniciar(applicationScope)
    }
}