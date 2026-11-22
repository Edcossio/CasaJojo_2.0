package com.example.jojoaplicacion.notificaciones

import com.example.jojoaplicacion.data.repository.PedidoRepository
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.EstadoPago
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.MetodoPago
import com.example.jojoaplicacion.utils.NotificationHelper
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificadorTest {

    @Test
    fun `notificador avisa cambios de estado y descarta al retirar`() = runTest(UnconfinedTestDispatcher()) {
        val base = Comanda(
            1L, "Ana", "911111111", "13:30", MetodoPago.EFECTIVO,
            EstadoPedido.RECIBIDO, EstadoPago.PENDIENTE, 4600, null, 1L, 1L, emptyList()
        )
        val historial = MutableStateFlow(listOf(base))
        val pedidos = mockk<PedidoRepository>()
        val helper = mockk<NotificationHelper>(relaxed = true)
        every { pedidos.observarHistorial() } returns historial

        val notificador = NotificadorEstadoPedido(helper, pedidos)
        notificador.iniciar(backgroundScope)

        // Primera emisión es línea base: no notifica
        verify(exactly = 0) { helper.avisarCambioDeEstado(any()) }

        // Pasa a EN_PREPARACION -> notifica
        val enPrep = base.copy(estadoPedido = EstadoPedido.EN_PREPARACION)
        historial.value = listOf(enPrep)
        verify(exactly = 1) { helper.avisarCambioDeEstado(enPrep) }

        // Pasa a RETIRADO -> descarta notificación
        historial.value = listOf(base.copy(estadoPedido = EstadoPedido.RETIRADO))
        verify(exactly = 1) { helper.descartar(1L) }
    }
}