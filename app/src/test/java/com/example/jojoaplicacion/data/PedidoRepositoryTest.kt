package com.example.jojoaplicacion.data

import androidx.room.withTransaction
import com.example.jojoaplicacion.data.local.AppDatabase
import com.example.jojoaplicacion.data.local.dao.ComandaDao
import com.example.jojoaplicacion.data.local.dao.MenuDao
import com.example.jojoaplicacion.data.local.dao.ProductoDao
import com.example.jojoaplicacion.data.local.entity.MenuEntity
import com.example.jojoaplicacion.data.local.entity.ProductoEntity
import com.example.jojoaplicacion.data.repository.PedidoRepositoryRoom
import com.example.jojoaplicacion.data.repository.SesionRepository
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.ItemComanda
import com.example.jojoaplicacion.model.MetodoPago
import com.example.jojoaplicacion.model.NuevaComanda
import com.example.jojoaplicacion.model.PedidoInvalidoException
import com.example.jojoaplicacion.model.ResultadoOperacion
import com.example.jojoaplicacion.network.CasaJojoApi
import com.example.jojoaplicacion.network.ComandaResponseDto
import com.example.jojoaplicacion.network.ItemPedidoDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.slot
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class PedidoRepositoryTest {

    private lateinit var api: CasaJojoApi
    private lateinit var db: AppDatabase
    private lateinit var comandaDao: ComandaDao
    private lateinit var productoDao: ProductoDao
    private lateinit var menuDao: MenuDao
    private lateinit var sesion: SesionRepository
    private lateinit var repository: PedidoRepositoryRoom

    @Before
    fun setup() {
        api = mockk()
        db = mockk(relaxed = true)
        comandaDao = mockk(relaxed = true)
        productoDao = mockk(relaxed = true)
        menuDao = mockk(relaxed = true)
        sesion = mockk(relaxed = true)

        every { db.comandaDao() } returns comandaDao
        every { db.productoDao() } returns productoDao
        every { db.menuDao() } returns menuDao

        mockkStatic("androidx.room.RoomDatabaseKt")
        val lambdaSlot = slot<suspend () -> Any?>()
        coEvery { db.withTransaction(capture(lambdaSlot)) } coAnswers {
            lambdaSlot.captured.invoke()
        }

        repository = PedidoRepositoryRoom(db = db, sesion = sesion, api = api)
    }

    @After
    fun tearDown() {
        unmockkStatic("androidx.room.RoomDatabaseKt")
    }

    @Test
    fun `crear valida catalogo, envia a API remota, guarda en Room y retorna ID`() = runTest {
        coEvery { productoDao.obtener(1L) } returns ProductoEntity(1L, "Cerdo mongoliano", CategoriaProducto.PROTEINA, 3000, true, 1L)
        coEvery { productoDao.obtener(2L) } returns ProductoEntity(2L, "Arroz", CategoriaProducto.AGREGADO, 1500, true, null)
        coEvery { productoDao.obtener(3L) } returns ProductoEntity(3L, "Mix", CategoriaProducto.ENSALADA, 1500, true, null)
        coEvery { menuDao.obtener(1L) } returns MenuEntity(1L, "Menú 1", 4600, true, 1, 2, true, false, false)
        coEvery { comandaDao.idPorToken("token-abc") } returns null

        val mockResponse = ComandaResponseDto(
            idComanda = 55L,
            nombreCliente = "Eduardo",
            telefonoCliente = "+56987654321",
            horaRetiro = "13:30",
            metodoPago = "EFECTIVO",
            estadoPedido = "RECIBIDO",
            estadoPago = "PENDIENTE",
            total = 4600,
            observaciones = "Sin sal",
            creadaEn = 1000L,
            actualizadaEn = 1000L,
            modificable = true,
            items = listOf(
                ItemPedidoDto("Cerdo mongoliano", "Arroz + Ensalada Mix", 1, 4600, listOf(1L, 2L, 3L), 1L)
            )
        )
        coEvery { api.crearComanda(any()) } returns mockResponse

        val nueva = NuevaComanda(
            nombreCliente = "Eduardo",
            telefonoCliente = "+56987654321",
            horaRetiro = "13:30",
            metodoPago = MetodoPago.EFECTIVO,
            observaciones = "Sin sal",
            items = listOf(
                ItemComanda("Cerdo mongoliano", "Arroz + Ensalada Mix", 1, 4600, listOf(1L, 2L, 3L), 1L)
            ),
            token = "token-abc"
        )

        val id = repository.crear(nueva)

        assertEquals(55L, id)
        coVerify(exactly = 1) { api.crearComanda(any()) }
        coVerify(exactly = 1) { comandaDao.crear(any(), any()) }
    }

    @Test(expected = PedidoInvalidoException::class)
    fun `crear lanza excepcion si un producto esta agotado`() = runTest {
        coEvery { productoDao.obtener(1L) } returns ProductoEntity(1L, "Carne mechada", CategoriaProducto.PROTEINA, 3000, false, 1L)

        val nueva = NuevaComanda(
            nombreCliente = "Eduardo",
            telefonoCliente = "+56987654321",
            horaRetiro = "13:30",
            metodoPago = MetodoPago.EFECTIVO,
            observaciones = null,
            items = listOf(ItemComanda("Carne mechada", null, 1, 3000, listOf(1L), null)),
            token = "token-agotado"
        )

        repository.crear(nueva)
    }

    @Test
    fun `avanzarEstado llama al backend y retorna Exito`() = runTest {
        every { sesion.exigirOperador() } just runs
        coEvery { api.actualizarEstadoComanda(55L, any()) } returns mockk(relaxed = true)

        val res = repository.avanzarEstado(55L, EstadoPedido.RECIBIDO)

        assertEquals(ResultadoOperacion.Exito, res)
        coVerify(exactly = 1) { api.actualizarEstadoComanda(55L, any()) }
    }

    @Test
    fun `cancelar elimina en backend y en Room`() = runTest {
        coEvery { comandaDao.obtenerToken(55L) } returns "token-abc"
        coEvery { api.cancelarPedido("token-abc") } returns Response.success(Unit)

        val res = repository.cancelar(55L)

        assertEquals(ResultadoOperacion.Exito, res)
        coVerify(exactly = 1) { comandaDao.cancelarSiRecibido(55L) }
    }
}