package com.example.jojoaplicacion.data

import androidx.room.withTransaction
import com.example.jojoaplicacion.data.local.AppDatabase
import com.example.jojoaplicacion.data.local.dao.*
import com.example.jojoaplicacion.data.local.entity.*
import com.example.jojoaplicacion.data.mapper.*
import com.example.jojoaplicacion.data.repository.*
import com.example.jojoaplicacion.model.*
import com.example.jojoaplicacion.network.*
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoriesAndMappersTest {

    @Before
    fun setUp() {
        mockkStatic("androidx.room.RoomDatabaseKt")
    }

    @After
    fun tearDown() {
        unmockkStatic("androidx.room.RoomDatabaseKt")
    }

    @Test
    fun `mappers convierten entre entidades DTOs y dominio`() {
        val prodEntity = ProductoEntity(1L, "Pollo", CategoriaProducto.PROTEINA, 3000, true, 2L)
        assertEquals("Pollo", prodEntity.toDomain().nombre)

        val menuDomain = Menu(2L, "Clásico", 4600)
        assertEquals(4600, menuDomain.toEntity().toDomain().precio)

        val perfilEntity = ClientePerfilEntity(1, "Eduardo", "+56912345678")
        assertEquals("Eduardo", perfilEntity.toDomain().nombre)

        val itemDomain = ItemComanda("Menú", "Arroz", 1, 4600, listOf(1L, 2L), 2L)
        val itemEntity = itemDomain.toEntity(10L)
        assertEquals(listOf(1L, 2L), itemEntity.toDomain().productoIds)

        val comandaConItems = ComandaConItems(
            ComandaEntity(10L, "tok", "Ana", "911111111", "13:30", MetodoPago.EFECTIVO, total = 4600),
            listOf(itemEntity)
        )
        assertEquals(1, comandaConItems.toDomain().items.size)

        val comandaDto = ComandaResponseDto(
            10L, "Ana", "911111111", "13:30", "EFECTIVO", "RECIBIDO", "PENDIENTE",
            4600, null, 1L, 1L, true, listOf(ItemPedidoDto("Menú", null, 1, 4600, listOf(1L), 2L))
        )
        assertEquals(EstadoPedido.RECIBIDO, comandaDto.toDomain().estadoPedido)
        assertEquals("Pollo", ProductoResponseDto(1L, "Pollo", "PROTEINA", 3000, true, 2L).toEntity().nombre)
        assertEquals("Clásico", MenuResponseDto(2L, "Clásico", 4600, true, 1, 2, true, false, false).toEntity().nombre)
    }

    @Test
    fun `perfilRepository guarda obtiene y olvida`() = runTest {
        val dao = mockk<PerfilDao>(relaxed = true)
        val repo = PerfilRepositoryRoom(dao)

        coEvery { dao.obtener() } returns ClientePerfilEntity(1, "Eduardo", "+56912345678")
        assertEquals("Eduardo", repo.obtener()?.nombre)

        repo.guardar(PerfilCliente("Eduardo", "+56912345678"))
        repo.olvidar()
        coVerify { dao.guardar(any()) }
        coVerify { dao.borrar() }
    }

    @Test
    fun `sesionRepository gestiona login restaurar y expirar`() = runTest {
        val api = mockk<CasaJojoApi>()
        val prefs = mockk<UserPreferencesRepository>(relaxed = true)
        every { prefs.tokenFlow } returns flowOf("jwt-123")
        every { prefs.rolFlow } returns flowOf("OPERADOR")
        every { prefs.modoFlow } returns flowOf(ModoApp.OPERADOR)

        val repo = SesionRepository(api, prefs, backgroundScope)
        assertThrows(IllegalStateException::class.java) { repo.exigirOperador() }

        repo.restaurar()
        assertTrue(repo.activa.value)
        assertEquals("jwt-123", repo.token)
        repo.exigirOperador()

        repo.cerrarDefinitivo()
        assertFalse(repo.activa.value)
        assertNull(repo.token)

        coEvery { api.login(any()) } returns Response.error(401, "".toResponseBody())
        assertEquals(ResultadoLogin.CredencialesInvalidas, repo.ingresar("demo", "bad"))

        coEvery { api.login(any()) } throws IOException()
        assertEquals(ResultadoLogin.SinConexion, repo.ingresar("demo", "bad"))

        coEvery { api.login(any()) } returns Response.success(
            LoginResponseDto("tok-ok", OperadorDto(1L, "demo", "OPERADOR", true))
        )
        assertEquals(ResultadoLogin.Exito, repo.ingresar("demo", "jojo-demo"))
        assertEquals(ModoApp.OPERADOR, repo.modo())
    }

    @Test
    fun `menuRepository y tipoMenuRepository sincronizan y operan CRUD`() = runTest {
        val db = mockk<AppDatabase>(relaxed = true)
        val prodDao = mockk<ProductoDao>(relaxed = true)
        val menuDao = mockk<MenuDao>(relaxed = true)
        val api = mockk<CasaJojoApi>()
        val sesion = mockk<SesionRepository>(relaxed = true)

        every { db.productoDao() } returns prodDao
        every { db.menuDao() } returns menuDao
        every { prodDao.observarCatalogo() } returns flowOf(emptyList())
        every { menuDao.observarMenus() } returns flowOf(emptyList())

        val slot = slot<suspend () -> Any?>()
        coEvery { db.withTransaction(capture(slot)) } coAnswers { slot.captured.invoke() }

        val menuRepo = MenuRepositoryRoom(db, api, sesion)
        val tipoRepo = TipoMenuRepositoryRoom(menuDao, prodDao, sesion, api)

        coEvery { api.getMenus() } returns listOf(MenuResponseDto(1L, "Clásico", 4600, true, 1, 2, true, false, false))
        coEvery { api.getProductos() } returns listOf(ProductoResponseDto(1L, "Pollo", "PROTEINA", 3000, true, 1L))
        assertTrue(menuRepo.sincronizar())

        coEvery { api.getMenus() } throws IOException()
        assertFalse(menuRepo.sincronizar())

        val prodDto = ProductoResponseDto(1L, "Pollo", "PROTEINA", 3500, false, 1L)
        coEvery { api.cambiarDisponibilidadProducto(1L, any()) } returns prodDto
        coEvery { api.cambiarPrecioProducto(1L, any()) } returns prodDto
        coEvery { api.crearProducto(any()) } returns prodDto
        coEvery { api.asignarMenuProducto(1L, any()) } returns prodDto

        menuRepo.actualizarDisponibilidad(1L, false)
        menuRepo.actualizarPrecio(1L, 3500)
        assertEquals(1L, menuRepo.agregarProducto("Pollo", CategoriaProducto.PROTEINA, 3500))
        menuRepo.asignarMenu(1L, 1L)

        val menuDto = MenuResponseDto(2L, "Nuevo", 5000, true, 1, 2, true, false, false)
        coEvery { api.crearMenu(any()) } returns menuDto
        coEvery { api.actualizarMenu(2L, any()) } returns menuDto
        coEvery { api.cambiarDisponibilidadMenu(2L, any()) } returns menuDto
        coEvery { api.eliminarMenu(2L) } returns Response.success(Unit)

        assertEquals(2L, tipoRepo.crear(Menu(0L, "Nuevo", 5000)))
        tipoRepo.actualizar(Menu(2L, "Nuevo", 5000))
        tipoRepo.actualizarDisponibilidad(2L, false)
        tipoRepo.eliminar(2L)
    }

    @Test
    fun `pedidoRepository valida crea edita cancela y sincroniza`() = runTest {
        val db = mockk<AppDatabase>(relaxed = true)
        val comandaDao = mockk<ComandaDao>(relaxed = true)
        val prodDao = mockk<ProductoDao>(relaxed = true)
        val menuDao = mockk<MenuDao>(relaxed = true)
        val api = mockk<CasaJojoApi>()
        val sesion = mockk<SesionRepository>(relaxed = true)

        every { db.comandaDao() } returns comandaDao
        every { db.productoDao() } returns prodDao
        every { db.menuDao() } returns menuDao

        val slot = slot<suspend () -> Any?>()
        coEvery { db.withTransaction(capture(slot)) } coAnswers { slot.captured.invoke() }

        val repo = PedidoRepositoryRoom(db, sesion, api)

        // Validación de pedido vacío
        val vacia = NuevaComanda("Ana", "+56911111111", "13:30", MetodoPago.EFECTIVO, null, emptyList(), "tok-1")
        assertThrows(PedidoInvalidoException::class.java) {
            kotlinx.coroutines.runBlocking { repo.crear(vacia) }
        }

        // Creación exitosa
        coEvery { prodDao.obtener(10L) } returns ProductoEntity(10L, "Flan", CategoriaProducto.POSTRE, 1500, true)
        coEvery { comandaDao.idPorToken("tok-1") } returns null
        val respDto = ComandaResponseDto(
            50L, "Ana", "+56911111111", "13:30", "EFECTIVO", "RECIBIDO", "PENDIENTE",
            1500, null, 100L, 100L, true, listOf(ItemPedidoDto("Flan", null, 1, 1500, listOf(10L), null))
        )
        coEvery { api.crearComanda(any()) } returns respDto

        val valida = vacia.copy(items = listOf(ItemComanda("Flan", null, 1, 1500, listOf(10L))))
        assertEquals(50L, repo.crear(valida))

        // Avanzar estado y pagar
        coEvery { api.actualizarEstadoComanda(50L, any()) } returns respDto
        coEvery { api.actualizarEstadoPago(50L) } returns respDto
        assertEquals(ResultadoOperacion.Exito, repo.avanzarEstado(50L, EstadoPedido.RECIBIDO))
        assertEquals(ResultadoOperacion.Exito, repo.marcarPagado(50L))

        // Editar y cancelar
        coEvery { comandaDao.obtenerToken(50L) } returns "tok-1"
        coEvery { api.editarObservaciones("tok-1", any()) } returns respDto
        assertEquals(ResultadoOperacion.Exito, repo.editar(50L, valida.items, "Nota"))

        coEvery { api.cancelarPedido("tok-1") } returns Response.success(Unit)
        assertEquals(ResultadoOperacion.Exito, repo.cancelar(50L))

        // Sincronizar activos (actualización y 404)
        coEvery { comandaDao.obtenerActivosList() } returns listOf(
            ComandaEntity(50L, "tok-1", "Ana", "911111111", "13:30", MetodoPago.EFECTIVO, total = 1500),
            ComandaEntity(51L, "tok-404", "Luis", "922222222", "13:45", MetodoPago.EFECTIVO, total = 1500)
        )
        coEvery { api.obtenerComandaPorToken("tok-1") } returns respDto.copy(estadoPedido = "LISTO")
        coEvery { api.obtenerComandaPorToken("tok-404") } throws HttpException(Response.error<Any>(404, "".toResponseBody()))

        repo.sincronizarActivos()
        coVerify { comandaDao.sincronizar(50L, "LISTO", any(), any()) }
        coVerify { comandaDao.eliminar(51L) }
    }

    @Test
    fun `apiErrores y authInterceptor manejan codigos HTTP y token Bearer`() {
        val jsonBody = """{"message":"Stock agotado"}""".toResponseBody("application/json".toMediaType())
        assertEquals("Stock agotado", extraerMensajeApi(jsonBody, 409))
        assertEquals("Tu sesión expiró. Vuelve a ingresar.", extraerMensajeApi(null, 401))
        assertEquals("No se encontró lo que buscabas.", extraerMensajeApi(null, 404))
        assertEquals("No hay conexión con el servidor. Revisa tu internet.", IOException().extraerMensajeApi())

        var expirada = false
        val interceptor = AuthInterceptor(token = { "mi-jwt" }, onNoAutorizado = { expirada = true })
        val chain = mockk<Interceptor.Chain>()
        val reqOriginal = Request.Builder().url("http://localhost/api/comandas").build()
        every { chain.request() } returns reqOriginal
        every { chain.proceed(any()) } answers {
            val req = firstArg<Request>()
            assertEquals("Bearer mi-jwt", req.header("Authorization"))
            okhttp3.Response.Builder()
                .request(req)
                .protocol(Protocol.HTTP_1_1)
                .code(401)
                .message("Unauthorized")
                .build()
        }

        interceptor.intercept(chain)
        assertTrue(expirada)
    }
}