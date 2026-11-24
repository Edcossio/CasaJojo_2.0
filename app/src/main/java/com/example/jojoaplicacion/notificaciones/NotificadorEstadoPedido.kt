package com.example.jojoaplicacion.notificaciones

import com.example.jojoaplicacion.data.repository.PedidoRepository
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Observa Room a nivel de proceso y avisa cuando un pedido cambia de estado, sin importar
 * qué pantalla lo provocó. La primera lectura solo fija la línea base (no avisa por pedidos ya existentes).
 */
class NotificadorEstadoPedido(
    private val helper: NotificationHelper,
    private val pedidos: PedidoRepository
) {
    private val ultimos = mutableMapOf<Long, EstadoPedido>()
    private var inicializado = false

    fun iniciar(scope: CoroutineScope) {
        scope.launch {
            pedidos.observarHistorial().collect { lista ->
                if (!inicializado) {
                    lista.forEach { ultimos[it.idComanda] = it.estadoPedido }
                    inicializado = true
                    return@collect
                }
                lista.forEach { c ->
                    val previo = ultimos[c.idComanda]
                    if (previo != null && previo != c.estadoPedido) {
                        if (c.estadoPedido == EstadoPedido.RETIRADO) helper.descartar(c.idComanda)
                        else helper.avisarCambioDeEstado(c)
                    }
                    ultimos[c.idComanda] = c.estadoPedido
                }
                ultimos.keys.retainAll(lista.map { it.idComanda }.toSet())
            }
        }
    }
}