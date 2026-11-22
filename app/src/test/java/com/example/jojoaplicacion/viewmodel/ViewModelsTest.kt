package com.example.jojoaplicacion.viewmodel

import com.example.jojoaplicacion.data.ModoApp
import com.example.jojoaplicacion.data.repository.MenuRepository
import com.example.jojoaplicacion.data.repository.PedidoRepository
import com.example.jojoaplicacion.data.repository.PerfilRepository
import com.example.jojoaplicacion.data.repository.SesionRepository
import com.example.jojoaplicacion.data.repository.TipoMenuRepository
import com.example.jojoaplicacion.model.*
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import com.example.jojoaplicacion.data.repository.DivisaRepository

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- 1. CartViewModel ---
    @Test
    fun `cartViewModel agrega quita vacia y combina observaciones`() = runTest {
        val cartVm = CartViewModel()
        val flan = Producto(10L, "Flan casero", CategoriaProducto.POSTRE, 1500, true)
        val bebida = Producto(11L, "Bebida", CategoriaProducto.BEBIDA, 1000, true)

        assertNull(cartVm.observacionesCombinadas())

        cartVm.agregar(LineaCarrito(ItemComanda("Menú 1", null, 1, 4600), "Sin cebolla"))
        assertEquals("Sin cebolla", cartVm.observacionesCombinadas())

        cartVm.agregarIndividual(flan)
        cartVm.agregar(LineaCarrito(ItemComanda("Bebida", null, 1, 1000), "Sin hielo"))
        assertEquals(3, cartVm.lineas.value.size)
        assertEquals(7100, cartVm.total.value)
        assertEquals("Menú 1: Sin cebolla; Bebida: Sin hielo", cartVm.observacionesCombinadas())

        cartVm.quitar(1)
        assertEquals(2, cartVm.lineas.value.size)
        assertEquals(5600, cartVm.total.value)
        assertEquals(2, cartVm.items().size)

        cartVm.vaciar()
        assertTrue(cartVm.lineas.value.isEmpty())
        assertEquals(0, cartVm.total.value)
    }

    // --- 2. CheckoutViewModel ---
    @Test
    fun `checkoutViewModel precarga perfil y valida campos`() = runTest {
        val perfilRepo = mockk<PerfilRepository>(relaxed = true)
        val pedidoRepo = mockk<PedidoRepository>(relaxed = true)
        val divisaRepo = mockk<DivisaRepository>(relaxed = true)
        coEvery { perfilRepo.obtener() } returns PerfilCliente("Eduardo Cossio", "+56 9 1234 5678")

        val vm = CheckoutViewModel(perfilRepo, pedidoRepo, divisaRepo)
        advanceUntilIdle()

        assertTrue(vm.estado.value.datosPrecargados)
        assertEquals("Eduardo Cossio", vm.estado.value.nombre)

        vm.usarOtrosDatos()
        assertFalse(vm.estado.value.datosPrecargados)

        // Carrito vacío
        vm.confirmar(emptyList(), null)
        assertEquals("Tu pedido está vacío", vm.estado.value.errorGeneral)

        // Campos inválidos y revalidación
        val items = listOf(ItemComanda("Flan", null, 1, 1500, listOf(10L)))
        vm.confirmar(items, null)
        assertEquals(3, vm.estado.value.errores.size)

        vm.cambiarNombre("Eduardo")
        vm.cambiarTelefono("+56 9 8765 4321")
        vm.seleccionarHora("13:30")
        vm.cambiarMetodoPago(MetodoPago.TRANSFERENCIA)
        vm.cambiarRecordar(true)
        assertTrue(vm.estado.value.errores.isEmpty())
    }

    @Test
    fun `checkoutViewModel confirma pedido y maneja errores`() = runTest {
        val perfilRepo = mockk<PerfilRepository>(relaxed = true)
        val pedidoRepo = mockk<PedidoRepository>()
        val divisaRepo = mockk<DivisaRepository>(relaxed = true)
        coEvery { perfilRepo.obtener() } returns null
        coEvery { pedidoRepo.crear(any()) } returns 99L

        val vm = CheckoutViewModel(perfilRepo, pedidoRepo, divisaRepo)
        advanceUntilIdle()

        vm.cambiarNombre("Eduardo Cossio")
        vm.cambiarTelefono("+56 9 1234 5678")
        vm.seleccionarHora("14:00")

        val items = listOf(ItemComanda("Flan", null, 1, 1500, listOf(10L)))
        vm.confirmar(items, "Sin azúcar")
        advanceUntilIdle()

        assertEquals(99L, vm.estado.value.comandaCreadaId)
        coVerify { perfilRepo.olvidar() }

        vm.pedidoNavegado()
        assertNull(vm.estado.value.comandaCreadaId)

        // Error de dominio y error genérico
        coEvery { pedidoRepo.crear(any()) } throws PedidoInvalidoException("Producto agotado")
        vm.cambiarNombre("Eduardo Cossio")
        vm.cambiarTelefono("+56 9 1234 5678")
        vm.seleccionarHora("14:15")
        vm.confirmar(items, null)
        advanceUntilIdle()
        assertEquals("Producto agotado", vm.estado.value.errorGeneral)

        coEvery { pedidoRepo.crear(any()) } throws RuntimeException("Fallo inesperado")
        vm.confirmar(items, null)
        advanceUntilIdle()
        assertEquals("No se pudo guardar el pedido. Intenta de nuevo.", vm.estado.value.errorGeneral)
    }

    // --- 3. MenuViewModel ---
    @Test
    fun `menuViewModel emite Success y Error`() = runTest {
        val menuRepo = mockk<MenuRepository>()
        val tipoMenuRepo = mockk<TipoMenuRepository>()
        every { menuRepo.observarCatalogo() } returns flowOf(
            listOf(Producto(1L, "Cerdo", CategoriaProducto.PROTEINA, 3000, true, 1L))
        )
        every { tipoMenuRepo.observarMenus() } returns flowOf(
            listOf(Menu(1L, "Menú 1", 4600))
        )

        val vmOk = MenuViewModel(menuRepo, tipoMenuRepo)
        val job1 = backgroundScope.launch { vmOk.uiState.collect {} }
        advanceUntilIdle()
        assertTrue(vmOk.uiState.value is MenuUiState.Success)
        job1.cancel()

        every { menuRepo.observarCatalogo() } returns flow { throw RuntimeException("Error BD") }
        val vmErr = MenuViewModel(menuRepo, tipoMenuRepo)
        val job2 = backgroundScope.launch { vmErr.uiState.collect {} }
        advanceUntilIdle()
        assertTrue(vmErr.uiState.value is MenuUiState.Error)
        job2.cancel()
    }

    // --- 4. ArmaMenuViewModel ---
    @Test
    fun `armaMenuViewModel arma combo completo y valida selecciones`() = runTest {
        val menuRepo = mockk<MenuRepository>()
        val tipoMenuRepo = mockk<TipoMenuRepository>()
        val menu = Menu(
            idMenu = 1L, nombre = "Menú Full", precio = 5500, disponible = true,
            minAgregados = 1, maxAgregados = 2,
            incluyeEnsalada = true, incluyePostre = true, incluyeBebida = true
        )
        val catalogo = listOf(
            Producto(1L, "Pollo asado", CategoriaProducto.PROTEINA, 3000, true, 1L),
            Producto(2L, "Arroz", CategoriaProducto.AGREGADO, 1500, true),
            Producto(3L, "Papas", CategoriaProducto.AGREGADO, 1500, true),
            Producto(4L, "Puré", CategoriaProducto.AGREGADO, 1500, true),
            Producto(5L, "Chilena", CategoriaProducto.ENSALADA, 1500, true),
            Producto(6L, "Flan", CategoriaProducto.POSTRE, 1000, true),
            Producto(7L, "Jugo", CategoriaProducto.BEBIDA, 1000, true)
        )
        every { menuRepo.observarCatalogo() } returns flowOf(catalogo)
        every { tipoMenuRepo.observarMenus() } returns flowOf(listOf(menu))

        val vm = ArmaMenuViewModel(menuRepo, tipoMenuRepo)
        vm.iniciar(1L)
        advanceUntilIdle()

        // Inválido al inicio
        assertNull(vm.construirLinea())
        assertTrue(vm.estado.value.intentoEnvio)
        assertNotNull(vm.estado.value.errorAgregados)

        // Seleccionar agregados (respeta límite 2 y permite desmarcar)
        vm.alternarAgregado(2L)
        vm.alternarAgregado(3L)
        vm.alternarAgregado(4L) // excede maxAgregados = 2
        assertEquals(setOf(2L, 3L), vm.estado.value.agregadosSeleccionados)
        vm.alternarAgregado(3L) // desmarca
        assertEquals(setOf(2L), vm.estado.value.agregadosSeleccionados)

        vm.seleccionarEnsalada(5L)
        vm.seleccionarPostre(6L)
        vm.seleccionarBebida(7L)
        vm.cambiarObservaciones("  Poca sal  ")

        val linea = vm.construirLinea()
        assertNotNull(linea)
        assertEquals("Pollo asado", linea!!.item.titulo)
        assertEquals(5500, linea.item.precioUnitario)
        assertEquals("Arroz + Ensalada Chilena + Postre Flan + Bebida Jugo", linea.item.detalle)
        assertEquals("Poca sal", linea.observaciones)
    }

    // --- 5. TicketViewModel ---
    @Test
    fun `ticketViewModel observa comanda y ejecuta cancelar y editar`() = runTest {
        val repo = mockk<PedidoRepository>()
        val comanda = Comanda(
            idComanda = 15L, nombreCliente = "Eduardo", telefonoCliente = "+56912345678",
            horaRetiro = "13:30", metodoPago = MetodoPago.EFECTIVO,
            estadoPedido = EstadoPedido.RECIBIDO, estadoPago = EstadoPago.PENDIENTE,
            total = 4600, observaciones = null, creadaEn = 1000L, actualizadaEn = 1000L,
            items = emptyList()
        )
        every { repo.observarComanda(15L) } returns flowOf(comanda)
        every { repo.observarComanda(99L) } returns flowOf(null)
        every { repo.observarHistorial() } returns flowOf(listOf(comanda))

        val vm = TicketViewModel(repo)
        val job1 = backgroundScope.launch { vm.estado.collect {} }
        val job2 = backgroundScope.launch { vm.pedidoActivo.collect {} }

        vm.cargar(99L)
        advanceUntilIdle()
        assertTrue(vm.estado.value is TicketUiState.NoEncontrada)

        vm.cargar(15L)
        advanceUntilIdle()
        assertTrue(vm.estado.value is TicketUiState.Datos)
        assertEquals(15L, vm.pedidoActivo.value?.idComanda)

        coEvery { repo.editar(15L, any(), "Sin cilantro") } returns ResultadoOperacion.Exito
        vm.editarIndicaciones(comanda, "  Sin cilantro  ")
        advanceUntilIdle()
        assertEquals("Indicaciones actualizadas", vm.mensaje.value)
        vm.consumirMensaje()
        assertNull(vm.mensaje.value)

        coEvery { repo.cancelar(15L) } returns ResultadoOperacion.BloqueadaPorEstado
        vm.cancelar(15L)
        advanceUntilIdle()
        assertEquals("Tu pedido ya está en preparación y no se puede cancelar", vm.mensaje.value)

        coEvery { repo.cancelar(15L) } returns ResultadoOperacion.Exito
        vm.cancelar(15L)
        advanceUntilIdle()
        assertEquals("Pedido cancelado", vm.mensaje.value)

        job1.cancel()
        job2.cancel()
    }

    // --- 6. InicioViewModel ---
    @Test
    fun `inicioViewModel resuelve destinos iniciales segun modo y sesion`() = runTest {
        val sesion = mockk<SesionRepository>(relaxed = true)
        val activaFlow = MutableStateFlow(false)
        every { sesion.activa } returns activaFlow

        coEvery { sesion.modo() } returns null
        val vmWelcome = InicioViewModel(sesion)
        advanceUntilIdle()
        assertEquals(DestinoInicial.WELCOME, vmWelcome.destino.value)

        coEvery { sesion.modo() } returns ModoApp.CLIENTE
        val vmCliente = InicioViewModel(sesion)
        advanceUntilIdle()
        assertEquals(DestinoInicial.CLIENTE, vmCliente.destino.value)
        vmCliente.elegirCliente()
        vmCliente.olvidarModo()
        coVerify { sesion.elegirCliente() }
        coVerify { sesion.olvidarModo() }

        coEvery { sesion.modo() } returns ModoApp.OPERADOR
        val vmOpLogin = InicioViewModel(sesion)
        advanceUntilIdle()
        assertEquals(DestinoInicial.OPERADOR_LOGIN, vmOpLogin.destino.value)

        activaFlow.value = true
        val vmOpPedidos = InicioViewModel(sesion)
        advanceUntilIdle()
        assertEquals(DestinoInicial.OPERADOR_PEDIDOS, vmOpPedidos.destino.value)
    }
}