package com.example.jojoaplicacion.viewmodel

import com.example.jojoaplicacion.data.repository.*
import com.example.jojoaplicacion.model.*
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OperadorViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var pedidos: PedidoRepository
    private lateinit var menu: MenuRepository
    private lateinit var tiposMenu: TipoMenuRepository
    private lateinit var sesion: SesionRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        pedidos = mockk(relaxed = true)
        menu = mockk(relaxed = true)
        tiposMenu = mockk(relaxed = true)
        sesion = mockk(relaxed = true)

        every { sesion.activa } returns MutableStateFlow(true)
        every { menu.observarCatalogo() } returns flowOf(emptyList())
        every { tiposMenu.observarMenus() } returns flowOf(emptyList())
        every { pedidos.observarParaCocina() } returns flowOf(emptyList())
        every { pedidos.observarMonitor(any()) } returns flowOf(
            listOf(
                Comanda(1L, "Ana", "911111111", "13:00", MetodoPago.EFECTIVO, EstadoPedido.RECIBIDO, EstadoPago.PENDIENTE, 4600, null, 1000L, 1000L, emptyList()),
                Comanda(2L, "Luis", "922222222", "13:15", MetodoPago.TRANSFERENCIA, EstadoPedido.LISTO, EstadoPago.PAGADO, 9200, null, 2000L, 2000L, emptyList())
            )
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login valida campos y maneja resultados de sesion`() = runTest {
        val vm = OperadorViewModel(pedidos, menu, tiposMenu, sesion)

        // Campos vacíos
        vm.ingresar()
        assertNotNull(vm.login.value.errorUsuario)
        assertNotNull(vm.login.value.errorClave)

        vm.cambiarUsuario("demo")
        vm.cambiarClave("mal")
        vm.alternarMostrarClave()
        assertTrue(vm.login.value.mostrarClave)

        coEvery { sesion.ingresar("demo", "mal") } returns ResultadoLogin.CredencialesInvalidas
        vm.ingresar()
        advanceUntilIdle()
        assertEquals("Usuario o clave incorrectos", vm.login.value.errorGeneral)

        coEvery { sesion.ingresar("demo", "mal") } returns ResultadoLogin.SinConexion
        vm.ingresar()
        advanceUntilIdle()
        assertTrue(vm.login.value.errorGeneral!!.contains("No hay conexión"))

        coEvery { sesion.ingresar("demo", "mal") } returns ResultadoLogin.Error("Cuenta inactiva")
        vm.ingresar()
        advanceUntilIdle()
        assertEquals("Cuenta inactiva", vm.login.value.errorGeneral)

        coEvery { sesion.ingresar("demo", "jojo-demo") } returns ResultadoLogin.Exito
        vm.cambiarClave("jojo-demo")
        vm.ingresar()
        advanceUntilIdle()
        assertEquals("", vm.login.value.usuario)

        vm.salir()
        advanceUntilIdle()
        coVerify { sesion.cerrarDefinitivo() }
    }

    @Test
    fun `monitor filtra por tab rangos de fecha y campos numericos`() = runTest {
        val vm = OperadorViewModel(pedidos, menu, tiposMenu, sesion)
        val job1 = backgroundScope.launch { vm.monitor.collect {} }
        val job2 = backgroundScope.launch { vm.conteos.collect {} }
        val job3 = backgroundScope.launch { vm.totalComandas.collect {} }
        advanceUntilIdle()

        // Tab por defecto es RECIBIDO (1 comanda)
        assertEquals(1, vm.monitor.value.size)
        assertEquals(2, vm.totalComandas.value)
        assertEquals(1, vm.conteos.value[EstadoPedido.LISTO])

        vm.cambiarTab(null)
        advanceUntilIdle()
        assertEquals(2, vm.monitor.value.size)

        vm.cambiarRangoFecha(RangoFecha.ULTIMA_SEMANA)
        vm.cambiarRangoFecha(RangoFecha.ULTIMO_MES)
        vm.cambiarRangoFecha(RangoFecha.TODOS)
        vm.cambiarFechaManual(1_700_000_000_000L)
        assertEquals(RangoFecha.PERSONALIZADO, vm.filtros.value.rangoFecha)

        vm.cambiarFiltroId("12a")
        vm.cambiarMontoMin("4000")
        vm.cambiarMontoMax("10000")
        assertEquals("12", vm.filtros.value.id)

        vm.limpiarFiltros()
        assertEquals("", vm.filtros.value.id)
        assertEquals("", vm.filtros.value.montoMin)

        job1.cancel(); job2.cancel(); job3.cancel()
    }

    @Test
    fun `acciones de comandas y gestion de inventario emiten mensajes`() = runTest {
        val vm = OperadorViewModel(pedidos, menu, tiposMenu, sesion)
        val prod = Producto(5L, "Pollo", CategoriaProducto.PROTEINA, 3000, true)
        val m = Menu(0L, "Menú Ejecutivo", 4900)

        coEvery { pedidos.avanzarEstado(1L, EstadoPedido.RECIBIDO) } returns ResultadoOperacion.Exito
        vm.avanzar(1L, EstadoPedido.RECIBIDO)
        assertEquals("Pedido #1 actualizado", vm.mensajes.first())

        coEvery { pedidos.avanzarEstado(1L, EstadoPedido.RECIBIDO) } returns ResultadoOperacion.BloqueadaPorEstado
        vm.avanzar(1L, EstadoPedido.RECIBIDO)
        assertTrue(vm.mensajes.first().contains("ya cambió de estado"))

        vm.solicitarPago(1L)
        assertEquals(1L, vm.pagoPendiente.value)
        vm.cancelarPago()
        assertNull(vm.pagoPendiente.value)

        vm.solicitarPago(1L)
        coEvery { pedidos.marcarPagado(1L) } returns ResultadoOperacion.Exito
        vm.confirmarPago()
        assertEquals("Pago del pedido #1 registrado", vm.mensajes.first())

        vm.cambiarDisponibilidad(prod, false)
        assertEquals("Pollo se marcó como agotado.", vm.mensajes.first())

        vm.actualizarPrecio(prod, 3500)
        assertEquals("Precio de 'Pollo' actualizado a $3500", vm.mensajes.first())

        coEvery { menu.agregarProducto("Lomo", CategoriaProducto.PROTEINA, 3800) } returns 9L
        vm.agregarNuevoProducto("Lomo", CategoriaProducto.PROTEINA, 3800)
        assertEquals("Producto 'Lomo' creado con éxito", vm.mensajes.first())

        coEvery { tiposMenu.crear(any()) } returns 3L
        vm.guardarMenu(m)
        assertEquals("Menú 'Menú Ejecutivo' creado", vm.mensajes.first())

        vm.guardarMenu(m.copy(idMenu = 3L))
        assertEquals("Menú 'Menú Ejecutivo' actualizado", vm.mensajes.first())

        vm.cambiarDisponibilidadMenu(m.copy(idMenu = 3L), false)
        assertEquals("Menú Ejecutivo se marcó como agotado.", vm.mensajes.first())

        vm.asignarMenu(prod, 3L)
        assertEquals("Menú de 'Pollo' actualizado", vm.mensajes.first())

        vm.eliminarMenu(m.copy(idMenu = 3L))
        assertTrue(vm.mensajes.first().contains("eliminado"))
    }
}